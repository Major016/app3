package cn.fintecher.fplms.service.service;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.CasePage;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.QueueResponse;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;


/**
 * @program: fplms-server
 * @description: 电催待分配管理
 * @author: fan.cheng
 * @create: 2019/8/13 17:27
 */
@Service("telCaseManageService")
public class TelCaseManageService {

    private static final Logger logger = LoggerFactory.getLogger(TelCaseManageService.class);
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RuleCodeRepository ruleCodeRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private TelCaseTransferService telCaseTransferService;
    @Autowired
    private Configs configs;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    /**
     * 停催案件池查询列表
     *
     * @param pageable
     * @param telAllCasePoolRequest
     * @param userModel
     * @return
     */
    public Page<TelAllCasePoolResponse> stopCasePool(Pageable pageable, TelStopCasePoolRequestBaseBase telAllCasePoolRequest, UserModel userModel) {
        //分案时间倒序展示
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "stopOverDate"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        // 处理多法人
        BooleanBuilder queryBuilder = telAllCasePoolRequest.generateCaseSearchQueryBuilder();
        Page<CaseInfo> search = caseInfoRepository.findAll(queryBuilder, pageable);
//        补充代理人显示的案件
        logger.info("合并代理人案件集:{}", search.getContent());
        Type type = new TypeToken<List<TelAllCasePoolResponse>>() {
        }.getType();
        List<TelAllCasePoolResponse> telAllCasePoolResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(telAllCasePoolResponses, search.getPageable(), search.getTotalElements());
    }



    /**
     * 查询客户信息
     *
     * @param telPersonalCasePoolRequest
     * @param userModel
     * @return
     */
    public Map<String, Object> queryCaseNumber(TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest, UserModel userModel) {
        Map<String, Object> result = Maps.newHashMap();
        CaseInfo caseInfo = null;
        //根据uid查询客户信息
        caseInfo = caseInfoRepository.findByUid(telPersonalCasePoolRequest.getUid());
        if (Objects.isNull(caseInfo)) {
            //根据caseNumber查询客户信息
            caseInfo = caseInfoRepository.findByCaseNumber(telPersonalCasePoolRequest.getCaseNumber());
            if (Objects.isNull(caseInfo)) {//查不到
                result.put("result", "202");
                result.put("description", "该案件已不在查询结果内！");
                return result;
            }
        }
        result.put("result", "200");
        result.put("description", "查询成功！");
        result.put("collectionStatus", caseInfo.getCollectionStatus());
        result.put("name", caseInfo.getCustomerName());
        result.put("uid", caseInfo.getUid());
        result.put("caseNumber", caseInfo.getCaseNumber());
        result.putAll(getContactInfo(telPersonalCasePoolRequest.getFromRouteNo(), caseInfo.getCaseNumber(), telPersonalCasePoolRequest.getFakeMobile()));
        return result;
    }

    /**
     * 获取用户联系人信息
     *
     * @param fromRouteNo
     * @param caseNumber
     * @param fakeMobile
     * @return
     */
    private Map<String, Object> getContactInfo(String fromRouteNo, String caseNumber, String fakeMobile) {
        Map<String, Object> result = Maps.newHashMap();
        if(!StringUtils.isAnyBlank(caseNumber, fakeMobile)){
            // 调用虚拟号系统获取真实手机号
            String realMobile = infoconverterFeignClient.getRealMobile(fakeMobile);
            if (!StringUtils.isAnyBlank(caseNumber, realMobile)) {
                // 根据uid和手机号查询联系人表
                List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumberAndContValue(caseNumber, realMobile);
                result.put("contId", CollectionUtils.isNotEmpty(personalContacts) ? personalContacts.get(0).getId() : null);
            }
        }


        // 客服转接查询用户联系人信息
        if (!Arrays.asList(configs.getCcRouteNo().split(",")).contains(fromRouteNo)) {
            return result;
        }
        result.put("isCustomerSystemIn", true);
        return result;
    }



    /**
     * 查询客户信息
     *
     * @param telPersonalCasePoolRequest
     * @param userModel
     * @return
     */
    public Map<String, Object> queryCaseNumberStatus(TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest, UserModel userModel) {
        // 查询客户信息
        Map<String, Object> result = Maps.newHashMap();
        if (null == telPersonalCasePoolRequest.getCaseNumber()) {
            result.put("result", "202");
            result.put("description", "客户号必传！");
            return result;
        }
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(telPersonalCasePoolRequest.getCaseNumber());
        if (caseInfo == null) {
            result.put("result", "202");
            result.put("description", "该案件已不在查询结果内！");
            return result;
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId())
                .or(QCaseInfoRecord.caseInfoRecord.assistCollectorId.eq(userModel.getUserId())));
        boolean personExists = caseInfoRecordRepository.exists(booleanBuilder);
        BooleanBuilder queryBuilder = telPersonalCasePoolRequest.generateCaseSearchQueryBuilder();
        boolean telExists = caseInfoRecordRepository.exists(queryBuilder);

        BooleanBuilder queryBuilderOut = new BooleanBuilder();
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        queryBuilderOut.and(caseInfoRecord.ruleCategory.eq(RuleCategory.OUTER));
        queryBuilderOut.and(caseInfoRecord.caseInfo.caseNumber.eq(telPersonalCasePoolRequest.getCaseNumber()));
        boolean outerExists = caseInfoRecordRepository.exists(queryBuilderOut);

        result.put("result", "200");
        result.put("description", "查询成功！");
        result.put("isPerson", personExists);
        result.put("isTel", telExists);
        result.put("isOuter", outerExists);
        result.put("caseNumber", telPersonalCasePoolRequest.getCaseNumber());
        return result;
    }



    /**
     * 结清案件池查询列表
     *
     * @param pageable
     * @param telSettleCasePoolRequest
     * @param userModel
     * @return
     */
    public Page<TelSettleCasePoolResponse> settleCasePool(Pageable pageable, TelSettleCasePoolRequestBaseBase telSettleCasePoolRequest, UserModel userModel) {
        //按照停催到期时间倒序排序
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.ASC, "overdueDays"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "totalUnpaidAmount"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "id"));
//        orders.add(new Sort.Order(Sort.Direction.ASC, "caseNumber"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        // 处理多法人
        BooleanBuilder queryBuilder = telSettleCasePoolRequest.generateCaseSearchQueryBuilder();
        // toB改造后,案件池默认加上tenant_code查询
        queryBuilder.and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        // 数据权限
        // 数据权限(部门管理员可以看到本部门及以下部门的所有案件，非部门管理员只能看到自己的案件)
//        if (Objects.nonNull(userModel.getIsAdmin()) && userModel.getIsAdmin().equals(1)) {//管理员
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()));
//        } else {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
//        }
        Page<CaseInfo> search = caseInfoRepository.findAll(queryBuilder, pageable);
        Type type = new TypeToken<List<TelSettleCasePoolResponse>>() {
        }.getType();
        List<TelSettleCasePoolResponse> telSettleCasePoolResponses = modelMapper.map(search.getContent(), type);
//        telSettleCasePoolResponses.forEach(e -> {
//            CaseFollowupRecord entity = caseFollowupRecordRepository.findFirstByCaseNumberOrderByCreatedAtDesc(e.getCaseNumber());
//            if(entity !=null){
////                PhoneCode firstByTelephoneCode = phoneCodeRepository.findFirstByTelephoneCode(entity.getPhoneCode());
////                e.setDnis(firstByTelephoneCode==null?"":firstByTelephoneCode.getPhoneCodeParaphrase());
//                e.setDnis(entity.getPhoneCode());
//                e.setStartTime(entity.getCreatedAt());
//            }
//        });
        Page<TelSettleCasePoolResponse> result = new PageImpl<>(telSettleCasePoolResponses, search.getPageable(), search.getTotalElements());
        return result;
    }

    /**
     * 根据队列类型获取生效队列
     *
     * @return
     */
    public List<QueueResponse> findQueuesByQueueType(List<RuleCategory> categoryList) {
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.in(categoryList)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED));
        Iterable<RuleCode> all = ruleCodeRepository.findAll(queueBuilder);
        Type listType = new TypeToken<List<QueueResponse>>() {
        }.getType();
        List<QueueResponse> queueResponse = modelMapper.map(all, listType);
        return queueResponse;
    }

    /**
     * 通过队列id查询队列信息
     *
     * @param queueId
     * @return
     */
    public RuleCode getQueueInfo(Long queueId) {
        RuleCode ruleCode =
                ruleCodeRepository.findById(queueId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则码不存在"));
        return ruleCode;
    }

    /**
     * 电催转派下一步
     *
     * @param request
     * @param userModel
     * @return
     */
    public List<CaseTransferModel> telTransferCaseNext(TransferCaseRequest request, UserModel userModel) {
        if (request.getIsFullData() && Objects.nonNull(request.getTelTeamCasePoolRequest())) {//全选转派按照搜索条件转派
            BooleanBuilder queryBuilder = request.getTelTeamCasePoolRequest().generateCaseSearchQueryBuilder();
            // 数据权限(部门管理员可以看到本部门及以下部门的所有案件，非部门管理员只能看到自己的案件)
            if (Objects.nonNull(userModel.getIsAdmin()) && userModel.getIsAdmin().equals(1)) {//管理员
                queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()));
            } else {
                queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
            }
            Iterable<CaseInfoRecord> all = caseInfoRecordRepository.findAll(queryBuilder);
            List<Long> caseIds = IterableUtils.toList(all).stream().map(caseInfoRecord -> caseInfoRecord.getCaseInfo().getId()).collect(Collectors.toList());
            request.setCaseIds(caseIds);
        }
        if (!request.getCaseIds().isEmpty()) {
            List<CaseTransferModel> distribute = telCaseTransferService.distribute(request, userModel, true, true);
            return distribute;
        }
        return null;
    }

    /**
     * 电催转派确定
     *
     * @param request
     * @param userModel
     * @return
     */
    public List<CaseTransferModel> telTransferCaseConfirm(TransferCaseRequest request, UserModel userModel) {
        if (request.getIsFullData() && Objects.nonNull(request.getTelTeamCasePoolRequest())) {//全选转派按照搜索条件转派
            BooleanBuilder queryBuilder = request.getTelTeamCasePoolRequest().generateCaseSearchQueryBuilder();
            // 数据权限(部门管理员可以看到本部门及以下部门的所有案件，非部门管理员只能看到自己的案件)
            if (Objects.nonNull(userModel.getIsAdmin()) && userModel.getIsAdmin().equals(1)) {//管理员
                queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()));
            } else {
                queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
            }
            Iterable<CaseInfoRecord> all = caseInfoRecordRepository.findAll(queryBuilder);
            List<Long> caseIds = IterableUtils.toList(all).stream().map(caseInfoRecord -> caseInfoRecord.getCaseInfo().getId()).collect(Collectors.toList());
            request.setCaseIds(caseIds);
        }
        if (!request.getCaseIds().isEmpty()) {
            List<CaseTransferModel> distribute = telCaseTransferService.distribute(request, userModel, false, true);
            return distribute;
        }
        return null;
    }
}
