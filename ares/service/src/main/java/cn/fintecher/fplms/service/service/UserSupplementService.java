package cn.fintecher.fplms.service.service;

import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.feignclient.CustomerSupplementFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerSupplementFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.bo.SupplementInfoBo;
import cn.caijiajia.personas.common.req.UserSupplementInfoReq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.common.bo.SupplementMsg;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ImageStatusEnum;
import cn.fintecher.fplms.common.enums.SupplementSource;
import cn.fintecher.fplms.common.enums.SupplementStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.GeneralQueryImgInfo;
import cn.fintecher.fplms.common.model.request.UpdateImgStatusReq;
import cn.fintecher.fplms.common.model.response.QueryImageInfoResp;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.common.vo.SupplementInfoVo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.ImagedataFeignClient;
import cn.fintecher.fplms.service.model.request.UpdateImgStatusRequest;
import cn.fintecher.fplms.service.model.request.UpdateSupplementRequest;
import cn.fintecher.fplms.service.model.request.UserSupplementRequest;
import cn.fintecher.fplms.service.model.response.ImageResponse;
import cn.fintecher.fplms.service.model.response.QuerySupplementInfoReponse;
import cn.fintecher.fplms.service.model.response.UserSupplementResponse;
import cn.fintecher.fplms.service.producer.CjjRabbitConstants;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.UserSupplementRepository;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.querydsl.core.types.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;


@Service
@Slf4j
public class UserSupplementService {

    @Autowired
    private UserSupplementRepository userSupplementRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private ImagedataFeignClient imagedataFeignClient;

    @Resource
    private CustomerSupplementFeignClientProxy customerSupplementFeignClientProxy;
    @Resource
    private CustomerSupplementFeignClient customerSupplementFeignClient;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private Configs configs;

    public ResultResponse send(UserSupplementRequest request, UserModel userModel) {
        Iterable<PersonalContact> all = personalContactRepository.findAll(QPersonalContact.personalContact.id.in(request.getContId())
                .and(QPersonalContact.personalContact.caseNumber.eq(request.getCaseNumber())));
        if (IterableUtils.isEmpty(all)) {
            throw new CjjClientException(1001, "联系人不存在");
        }
        ConstantConfig constantConfig = constantConfigRepository.findByParamCodeAndParamStatus(request.getParamCode(), 1);
        if (Objects.isNull(constantConfig)) {
            throw new CjjClientException(1001, "材料凭证代码未配置");
        }
        StringJoiner joiner = new StringJoiner(",");
        long sendCount = configs.getAresUserSupplementSendCount();
        all.forEach(personalContact -> {
            QPlcUserSupplement userSupplement = QPlcUserSupplement.plcUserSupplement;
            long count = userSupplementRepository.count(userSupplement.caseNumber.eq(request.getCaseNumber())
                    .and(userSupplement.mobile.eq(personalContact.getContValue()))
                    .and(userSupplement.createdAt.after(DateUtils.currentDay())));
            if (count < sendCount){
                Date now = new Date();
                PlcUserSupplement plcUserSupplement = PlcUserSupplement.builder()
                        .caseNumber(request.getCaseNumber())
                        .matter(constantConfig.getParamName())
                        .bizSerial(UUID.randomUUID().toString())
                        .mobile(personalContact.getContValue())
                        .contactRelation("本人".equals(personalContact.getSocialRelation()) ? personalContact.getSocialRelation() : "三方")
                        .status(SupplementStatus.SEND)
                        .sendUserId(userModel.getUserId())
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                PlcUserSupplement save = userSupplementRepository.save(plcUserSupplement);
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(request.getCaseNumber());
                SupplementMsg supplementMsg = SupplementMsg.builder()
                        .uid(caseInfo.getUid())
                        .bizNo(save.getBizSerial())
                        .mobile(save.getMobile())
                        .source(SupplementSource.COLLECTION.name())
                        .trigger(constantConfig.getParamValue())
                        .build();
                rabbitTemplate.convertAndSend(CjjRabbitConstants.ARES_EXCHANGE_SUPPLEMENT_SEND, null, supplementMsg);
            }else {
                joiner.add(PrivacyUtil.encryptMobile(personalContact.getContValue()));
            }
        });
        if (joiner.length() > 0) {
            return ResultResponse.builder().code(201).data(joiner.toString() + "超过每日发送次数，无法发送！").build();
        }else {
            return ResultResponse.builder().code(200).data("发送成功").build();
        }
    }


    /**
     * 分页查询用户补充信息。
     *
     * 本方法旨在提供一种根据案件编号、分页参数和查询类型来分页查询用户补充信息的途径。
     * 它支持对用户补充信息进行条件查询，以满足特定的业务需求。
     *
     * @param caseNumber 案件编号，用于查询特定案件下的用户补充信息。
     * @param pageable 分页参数，包括页码和每页大小，用于控制查询结果的分页。
     * @param queryType 查询类型，用于指定查询的具体条件，可以是案件类型等。
     * @return 返回一个Page对象，其中包含了查询结果的用户补充信息，以及分页信息。
     */
    public Page<UserSupplementResponse> list(String caseNumber, Pageable pageable,String queryType) {
        List<UserSupplementResponse> res = Lists.newArrayList();
        pageable = PageRequest.of(pageable.getPageNumber() - 1, pageable.getPageSize(), Sort.by(new Sort.Order(Sort.Direction.DESC, "submitTime")));
        Predicate predicate = QPlcUserSupplement.plcUserSupplement.caseNumber.eq(caseNumber)
                .and(QPlcUserSupplement.plcUserSupplement.status.eq(SupplementStatus.SUBMIT));
        if (!"ALL".equals(queryType)) {
            predicate = QPlcUserSupplement.plcUserSupplement.caseNumber.eq(caseNumber)
                    .and(QPlcUserSupplement.plcUserSupplement.status.eq(SupplementStatus.SUBMIT))
                    .and(QPlcUserSupplement.plcUserSupplement.createdAt.after(DateUtils.addDays(DateUtils.currentDay(),-30)));
        }
        Page<PlcUserSupplement> all = userSupplementRepository.findAll(predicate, pageable);
        all.getContent().forEach(v -> {
            UserSupplementResponse userSupplementResponse = new UserSupplementResponse();
            BeanUtils.copyProperties(v, userSupplementResponse);
            userSupplementResponse.setMobile(PrivacyUtil.encryptMobile(userSupplementResponse.getMobile()));
            res.add(userSupplementResponse);
        });
        return new PageImpl<>(res, all.getPageable(), all.getTotalElements());
    }

    public QuerySupplementInfoReponse querySupplementInfo(String bizSerial, String uid) {
        QuerySupplementInfoReponse querySupplementInfo = new QuerySupplementInfoReponse();
        ArrayList<SupplementInfoVo> supplementInfoVos = new ArrayList<>();
        // 请求参数
        UserSupplementInfoReq userSupplementInfoReq = new UserSupplementInfoReq();
        userSupplementInfoReq.setBizSerial(bizSerial);
        userSupplementInfoReq.setUid(uid);
        List<SupplementInfoBo> supplementInfoBos = customerSupplementFeignClientProxy.querySupplementInfoV2(userSupplementInfoReq);

        if (!CollectionUtils.isEmpty(supplementInfoBos)) {
            String supplementInfo = supplementInfoBos.get(0).getSupplementInfo();
            JSONObject jsonObject = JSONObject.parseObject(supplementInfo);
            String remark = jsonObject.getString("remark");
            querySupplementInfo.setSupplementInfo(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(remark));
            GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
            generalQueryImgInfo.setUid(uid);
            generalQueryImgInfo.setBizSerial(bizSerial);
            generalQueryImgInfo.setBizImgType("supplement");
            generalQueryImgInfo.setQueryLatestPhoto(false);
            List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
            queryImageInfoResps.forEach(v -> {
                SupplementInfoVo supplementInfoVo = new SupplementInfoVo();
                supplementInfoVo.setImageTypeName(v.getImgTypeName());
                supplementInfoVo.setImageType(v.getImgType());
                supplementInfoVo.setImageId(v.getImgId());
                supplementInfoVos.add(supplementInfoVo);
            });
            querySupplementInfo.setImages(supplementInfoVos);
        }
        return querySupplementInfo;
    }

    /**
     * 更新用户通知记录
     *
     * @param request
     */
    public void updateSupplementData(UpdateSupplementRequest request) {
        // 业务流水号
        String bizSerial = request.getBizSerial();
        // 查询记录
        PlcUserSupplement plcUserSupplement = userSupplementRepository.findByBizSerial(bizSerial);
        if (plcUserSupplement == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该影像材料不存在，请检查后重试！");
        }
        String caseNumber = plcUserSupplement.getCaseNumber();
        // 查询Uid
        String uid = caseInfoRepository.findUidByCaseNumber(caseNumber);
        // 请求参数
        UserSupplementInfoReq userSupplementInfoReq = new UserSupplementInfoReq();
        userSupplementInfoReq.setBizSerial(bizSerial);
        userSupplementInfoReq.setUid(uid);
        List<SupplementInfoBo> supplementInfoBos = customerSupplementFeignClientProxy.querySupplementInfoV2(userSupplementInfoReq);
        if (CollectionUtils.isEmpty(supplementInfoBos)) {
            return;
        }
        // 更新补充信息
        supplementInfoBos.forEach(supplementInfoBo -> {
            CustomerSupplementDto customerSupplementDto = this.assembleCustomerSupplement(supplementInfoBo, request.getSupplementInfo());
            customerSupplementFeignClient.updateSupplementData(customerSupplementDto);
        });
    }

    /**
     * 更新文本
     *
     * @param supplementInfoBo supplementInfoBo
     * @param remark           备注
     * @return CustomerSupplementDto
     */
    private CustomerSupplementDto assembleCustomerSupplement(SupplementInfoBo supplementInfoBo, String remark) {
        CustomerSupplementDto customerSupplementDto = new CustomerSupplementDto();
        customerSupplementDto.setId(supplementInfoBo.getId());
        customerSupplementDto.setUid(supplementInfoBo.getUid());
        customerSupplementDto.setChannel(supplementInfoBo.getChannel());
        customerSupplementDto.setBizSerial(supplementInfoBo.getBizSerial());
        customerSupplementDto.setType(supplementInfoBo.getType());
        // 更新补充信息
        String supplementInfo = supplementInfoBo.getSupplementInfo();
        JSONObject jsonObject = JSONObject.parseObject(supplementInfo);
        jsonObject = jsonObject == null ? new JSONObject() : jsonObject;
        jsonObject.put("remark", remark);
        supplementInfo = jsonObject.toJSONString();
        customerSupplementDto.setSupplementInfo(supplementInfo);
        return customerSupplementDto;
    }

    public void updateImgStatus(UpdateImgStatusRequest request) {
        UpdateImgStatusReq updateImgStatusReq = new UpdateImgStatusReq();
        updateImgStatusReq.setImgId(request.getImgId());
        updateImgStatusReq.setStatus(ImageStatusEnum.FAIL);
        imagedataFeignClient.updateImgStatus(updateImgStatusReq);
    }

    public ImageResponse queryImgBase64ByImgId(String imgId, String imageType) {
        ImageResponse imageResponse = new ImageResponse();
        imageResponse.setImg(this.getImgBase64ByImgId(imgId, imageType));
        return imageResponse;
    }

    /**
     * 影像材料查看
     *
     * @param imgId     imgId
     * @param imageType imageType
     * @return String
     */
    public String getImgBase64ByImgId(String imgId, String imageType) {
        GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
        generalQueryImgInfo.setImgId(imgId);
        generalQueryImgInfo.setBizImgType(imageType);
        generalQueryImgInfo.setQueryBase64(true);
        List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
        if (!CollectionUtils.isEmpty(queryImageInfoResps)) {
            QueryImageInfoResp queryImageInfoResp = queryImageInfoResps.get(0);
            return queryImageInfoResp.getImgBase64();
        }
        return null;
    }

}
