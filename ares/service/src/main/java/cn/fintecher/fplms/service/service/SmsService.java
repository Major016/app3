package cn.fintecher.fplms.service.service;

import cn.caijiajia.messageengine.common.response.MessageRecordResp;
import cn.caijiajia.messageengine.common.response.PageResp;
import cn.caijiajia.messageengine.common.response.sms.SmsInboundResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.Result;
import cn.fintecher.fplms.common.enums.SendChannel;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.feign.MessageengineClient;
import cn.fintecher.fplms.service.job.sendmessage.TemplateCodeSendCount;
import cn.fintecher.fplms.service.model.request.SmsReplyRecordMedFindColRequest;
import cn.fintecher.fplms.service.model.request.SmsReplyRecordRequest;
import cn.fintecher.fplms.service.model.request.SmsSendQueryLogRequest;
import cn.fintecher.fplms.service.model.request.SmsSendRecordRequest;
import cn.fintecher.fplms.service.model.response.SmsReplyRecordResponse;
import cn.fintecher.fplms.service.model.response.SmsSendQueryLogResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by wugq on 2021/1/29 17:27
 */
@Service("smsService")
public class SmsService {
    private static final Logger log = LoggerFactory.getLogger(SmsService.class);
    @Autowired
    private SmsRecordRepository smsRecordRepository;
    @Autowired
    private PersonalRepository personalRepository;
    @Autowired
    private MessageengineClient messageengineFeignClient;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseInfoExtRepository caseInfoExtRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    /**
     * 查询短信发送记录
     *
     * @param smsSendRecordRequest 短信发送记录请求类
     * @param pageable             分页类
     * @return 短信发送记录分页类
     */
    public Page<SmsRecord> querySmsRecord(SmsSendRecordRequest smsSendRecordRequest, Pageable pageable) {
        log.info("smsService.querySmsRecord:smsSendRecordRequest{},pageable:{}",smsSendRecordRequest,pageable);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSmsRecord.smsRecord.caseNumber.eq(smsSendRecordRequest.getCaseNumber()));
        //发送时间
        if (Objects.nonNull(smsSendRecordRequest.getStartTime()) && Objects.nonNull(smsSendRecordRequest.getEndTime())) {
            booleanBuilder.and(QSmsRecord.smsRecord.createdAt.between(smsSendRecordRequest.getStartTime(), smsSendRecordRequest.getEndTime()));
        }
        //发送状态
        if (smsSendRecordRequest.getSmsStatus() != null) {
            booleanBuilder.and(QSmsRecord.smsRecord.smsStatus.eq(smsSendRecordRequest.getSmsStatus()));
        }
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(booleanBuilder, pageable);
        log.info("smsService.querySmsRecord.smsRecords:{}",smsRecords);
        List<SmsRecord> aList = smsRecords.getContent();
        Page<SmsRecord> result = new PageImpl<>(aList, smsRecords.getPageable(), smsRecords.getTotalElements());
        log.info("smsService.querySmsRecord.result:{}",result);
        return result;
    }

    /**
     * 短信发送日志记录动态查询
     *
     * @param smsSendQueryLogRequest 短信发送一直
     * @param pageable               分页类
     * @param userModel              登录用户类
     * @return 短信发送记录日志分页类
     */
    public Page<SmsSendQueryLogResponse> smsSendQueryLog(SmsSendQueryLogRequest smsSendQueryLogRequest,
                                                         UserModel userModel,
                                                         Pageable pageable) {
        Long personalId = null;
        if (StringUtils.isNotBlank(smsSendQueryLogRequest.getPersonalId())) {
            Personal personal = personalRepository.findByPersonalNo(smsSendQueryLogRequest.getPersonalId());
            if (null != personal){
                personalId = personal.getId();
            }
        }
        List<Object[]> objects = smsRecordRepository.smsSendQueryLog(
                smsSendQueryLogRequest.getCaseNumber(),
                personalId,
                smsSendQueryLogRequest.getPersonalName(),
                smsSendQueryLogRequest.getIdCard(),
                smsSendQueryLogRequest.getMobileNo(),
                smsSendQueryLogRequest.getOperatorId(),
                smsSendQueryLogRequest.getOperatorRealName(),
                smsSendQueryLogRequest.getCreateTime(),
                smsSendQueryLogRequest.getSmsStatus(),
                smsSendQueryLogRequest.getQueueName(),
                smsSendQueryLogRequest.getApplyCategory(),
                smsSendQueryLogRequest.getDepartmentCode()
        );

        List<SmsSendQueryLogResponse> smsSendQueryLogResponses = this.objectCastEntity(objects);
        return new PageImpl<>(smsSendQueryLogResponses, pageable, smsSendQueryLogResponses.size());
    }

    /**
     * 查询结果数组转对象集合
     *
     * @param objects 结果数组
     * @return 对象集合
     */
    public List<SmsSendQueryLogResponse> objectCastEntity(List<Object[]> objects) {
        List<SmsSendQueryLogResponse> tList = new ArrayList<>(50);
        for (Object object : objects) {
            SmsSendQueryLogResponse smsSendQueryLogResponse = new SmsSendQueryLogResponse();
            Object[] obj = (Object[]) object;
            smsSendQueryLogResponse.setCaseNumber((String) obj[0]);
            smsSendQueryLogResponse.setPersonalId((BigInteger) obj[1]);
            smsSendQueryLogResponse.setCustomerRelationship((String) obj[2]);
            smsSendQueryLogResponse.setPersonalName((String) obj[3]);
            smsSendQueryLogResponse.setIdCard((String) obj[4]);
            smsSendQueryLogResponse.setMobileNo((String) obj[5]);
            smsSendQueryLogResponse.setQueueName((String) obj[6]);
            smsSendQueryLogResponse.setTemplateName((String) obj[7]);
            smsSendQueryLogResponse.setSmsContent((String) obj[8]);
            smsSendQueryLogResponse.setDepartmentCode((String) obj[9]);
            smsSendQueryLogResponse.setHandlerCode((String) obj[10]);
            if (null != obj[11]) {
                smsSendQueryLogResponse.setOperatorId(obj[11].toString());
            }
            smsSendQueryLogResponse.setOperatorRealName((String) obj[12]);
            smsSendQueryLogResponse.setCreateTime((Date) obj[13]);
            smsSendQueryLogResponse.setSmsStatus((Integer) obj[14]);
            tList.add(smsSendQueryLogResponse);
        }
        return tList;
    }

    /**
     * 回复记录
     *
     * @param req                   回复记录
     * @param userModel             登录用户
     * @return 回复记录
     */
    public SmsReplyRecordResponse smsReplyRecord(SmsReplyRecordRequest req, UserModel userModel) {
        log.info("smsService.smsReplyRecord:req:{},u_id:{}", req, userModel.getUserId());
        List<Long> ids = req.getIds();
        if (CollectionUtils.isEmpty(ids)) {
            SmsReplyRecordResponse resp = new SmsReplyRecordResponse();
            resp.setTotalElements(0L);
            resp.setContent(Lists.newArrayList());
            return resp;
        }
        //用smsReplyRecordRequest的数据构建通知中心接口的入参
        List<String> contValues = personalContactRepository.findPersonalByIdsAndCaseNumber(ids, req.getCaseNumber());
        return getSmsReplyRecordResponse(req, userModel, contValues);
    }

    /**
     * 获取回复记录返回值
     *
     * @param req                   回复记录
     * @param userModel             登录用户
     * @param contValues            个人联系方式集合
     * @return 回复记录
     */
    private SmsReplyRecordResponse getSmsReplyRecordResponse(SmsReplyRecordRequest req, UserModel userModel, List<String> contValues) {
        log.info("smsService.smsReplyRecord:contValues:{},u_id:{}", contValues, userModel.getUserId());
        SmsReplyRecordResponse smsReplyRecordResponse = new SmsReplyRecordResponse();
        if(CollectionUtils.isEmpty(contValues)){
            smsReplyRecordResponse.setTotalElements(0L);
            smsReplyRecordResponse.setContent(Lists.newArrayList());
            return smsReplyRecordResponse;
        }
        String mobiles = String.join(",", contValues);
        //调用通知中心接口
        log.info("messageengineFeignClient.queryMessageChannelTasksByPage:mobiles:{},u_id:{}", mobiles, userModel.getUserId());
        PageResp<SmsInboundResp> pageResp = messageengineFeignClient.querySmsInbounds(mobiles, req.getTimeStart(), req.getTimeEnd(), req.getPage(), req.getSize());
        log.info("messageengineFeignClient.queryMessageChannelTasksByPage:pageResp:{},u_id:{}", pageResp, userModel.getUserId());
        if(pageResp == null || CollectionUtils.isEmpty(pageResp.getList())){
            smsReplyRecordResponse.setTotalElements(0L);
            smsReplyRecordResponse.setContent(Lists.newArrayList());
            return smsReplyRecordResponse;
        }
        //把通知中心接口返回的数据转换成SmsReplyRecordResponse
        smsReplyRecordResponse.setTotalElements(pageResp.getTotal());
        ArrayList<SmsReplyRecordResponse.Info> infos = new ArrayList<>();
        pageResp.getList().forEach(messageRecordResp -> {
            SmsReplyRecordResponse.Info info = new SmsReplyRecordResponse.Info();
            info.setId(messageRecordResp.getMsgId());
            info.setMobile(PrivacyUtil.encryptMobile(messageRecordResp.getMobile()));
            // 脱敏号码
            String content = cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(messageRecordResp.getContent());
            // 脱敏短链
            content = cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(content);
            info.setContent(content);
            info.setTime(messageRecordResp.getCreatedAt());
            infos.add(info);
        });
        smsReplyRecordResponse.setContent(infos);
        return smsReplyRecordResponse;
    }

    /**
     * 根据uid和手机号，统计当日短信模板发送成功次数
     *
     * @param uid   客户Uid
     * @param phone 手机号
     * @return Map<String, Long>
     */
    public List<TemplateCodeSendCount> countSmsSendSucByUid(String uid, String phone) {
        // uid、phone校验
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(phone)) {
            return Collections.emptyList();
        }
        // req
        Date now = new Date();
        // 当天
        String startDate = DateUtils.convert2Str(DateUtils.getTimeAtStartOfDay(now), DateUtils.YM_DH_MS);
        String endDate = DateUtils.convert2Str(DateUtils.getTimeAtEndOfDay(now), DateUtils.YM_DH_MS);
        // 最多只能查100条
        Integer pageNum = 1;
        Integer pageSize = 100;
        // 查询
        PageResp<MessageRecordResp> pageResp = null;
        try {
            pageResp = messageengineFeignClient.queryMessageChannelTasksByPage(uid, phone, SendChannel.SMS.name(), Result.SUCCESS.name(),
                    startDate, endDate, pageNum, pageSize);
        } catch (Exception e) {
            log.error("query sms error,uid:{}", uid, e);
        }
        if (pageResp == null) {
            return null;
        }
        List<MessageRecordResp> respList = pageResp.getList();
        if (CollectionUtils.isEmpty(respList)) {
            return null;
        }
        // 分组统计
        Map<String, Long> templateCodeAndSendCountMap = respList.stream()
                .filter(messageRecordResp -> StringUtils.isNotBlank(messageRecordResp.getTemplateCode()))
                .collect(Collectors.groupingBy(MessageRecordResp::getTemplateCode, Collectors.counting()));
        // 遍历转换
        List<TemplateCodeSendCount> templateCodeSendCountList = new ArrayList<>(templateCodeAndSendCountMap.size());
        templateCodeAndSendCountMap.forEach((templateCode, sendCount) -> {
            TemplateCodeSendCount templateCodeSendCount = new TemplateCodeSendCount();
            templateCodeSendCount.setSmsCode(templateCode);
            templateCodeSendCount.setCnt(sendCount);
            templateCodeSendCountList.add(templateCodeSendCount);
        });
        return templateCodeSendCountList;
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录)
     *
     * @param request   请求参数
     * @param userModel 登录用户
     * @return 回复记录
     */
    public SmsReplyRecordResponse replyRecordMedFindCol(SmsReplyRecordMedFindColRequest request, UserModel userModel) {
        //此时的caseNumber是调解的caseNumber，要转换为催收的caseNumber
        String medCaseNumber = request.getCaseNumber();
        //  根据调解的caseNumber查询出对应的channelcustNo(就是催收案件的uid)
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(medCaseNumber);
        if(StringUtils.isEmpty(channelCustNo)){
            log.warn("【queryCaseFollowupRecordMedAndCol】channelCustNo为空,caseNumber: {}",medCaseNumber);
            throw new CjjClientException(402, "客户不存在");
        }
        //再根据channelCustNo查询出对应催收的的caseNumber
        String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(channelCustNo, cn.caijiajia.collectionbase.enums.Tenant.SHUHE.getCode());
        if(StringUtils.isEmpty(caseNumber)){
            log.warn("【queryCaseFollowupRecordMedAndCol】催收caseNumbr为空,调解channelCustNo: {}", channelCustNo);
            throw new CjjClientException(402, "客户不存在");
        }
        request.setCaseNumber(caseNumber);
        //因为是调解转催收，所以要查询催收的短信记录
        List<String> phoneByCaseNumber = personalContactRepository.findPhoneByCaseNumber(caseNumber);
        SmsReplyRecordRequest req = new SmsReplyRecordRequest();
        MyBeanUtils.copyProperties(request, req);
        return this.getSmsReplyRecordResponse(req, userModel, phoneByCaseNumber);
    }
}
