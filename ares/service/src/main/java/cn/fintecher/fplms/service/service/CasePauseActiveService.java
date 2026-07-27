package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.FileUnionReq;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.CaseStopFeignRequest;
import cn.fintecher.fplms.common.model.response.CaseStopFeignResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.bo.stop.StopCollectionBO;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.event.AutoApproveEvent;
import cn.fintecher.fplms.service.model.event.CaseStopPhoneEvent;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.CasePauseActiveResponse;
import cn.fintecher.fplms.service.model.response.PersonalContactStopCheckResp;
import cn.fintecher.fplms.service.model.response.StopUpdateResponse;
import cn.fintecher.fplms.service.producer.CaseStopProducer;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.fintecher.fplms.service.utils.StopUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.eventbus.AsyncEventBus;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
@Service("casePauseAndStartService")
@Transactional(rollbackFor = Exception.class)
public class CasePauseActiveService {
    private static final Logger logger = LoggerFactory.getLogger(CasePauseActiveService.class);
    @Autowired
    private CaseApplyRecordService caseApplyRecordService;
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private CaseStopService caseStopService;

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private StopCollectionRepository stopCollectionRepository;

    @Autowired
    private StopCollectionRecordRepository stopCollectionRecordRepository;

    @Autowired
    private CaseInfoService caseInfoService;
    @Autowired
    private CaseStopProducer caseStopProducer;

    @Autowired
    private PlcCollectionLockRepository plcCollectionLockRepository;
    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private ConstantConfigService constantConfigService;

    /**
     * 停催三方联系人
     *
     * @param req       req
     * @param userModel userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void caseStopThird(PersonalContactStopThirdReq req, UserModel userModel) {
        // 获取本人类号码类型常量配置
        String caseNumber = req.getCaseNumber();
        List<String> selfContactRelationList = constantConfigRepository.findParamName(ConstantsConfig.IS_SELF_NUMBER_TYPE);
        if (CollectionUtils.isEmpty(selfContactRelationList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "本人类号码类型常量配置缺失，请联系管理员！");
        }
        // req
        CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setCaseNumber(caseNumber);
        casePauseActiveRequest.setStopCollectionDays(req.getStopCollectionDays());
        casePauseActiveRequest.setApplyReason(req.getApplyReason());
        casePauseActiveRequest.setRemark(req.getRemark());
        casePauseActiveRequest.setForever(req.getForever());
        List<String> applyCategories = req.getApplyCategories();
        // 是否停催成功任何联系人
        AtomicBoolean isStopAnyContract = new AtomicBoolean(false);
        // 根据停催类型，操作联系人停催
        applyCategories.forEach(applyCategory -> {
            StopApplyCategory stopApplyCategory = StopApplyCategory.findByCode(applyCategory);
            if (stopApplyCategory == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
            }
            // 加锁
            String key = DistributedLockConstant.ARES_CASE_STOP_LOCK + caseNumber + stopApplyCategory.getStopType();
            boolean isLock = distributedLock.tryLock(key);
            if (!isLock) {
                log.warn("try lock fail,caseNumber:{}", caseNumber);
                // 租户
                String tenantCode = userModel.getSelectTenantCode();
                // 提示语
                String msg = "当前案件正在" + StopUtil.getStopOrMediateMsg(tenantCode) + "中，请稍后重试！";
                throw new CjjClientException(ErrorResponseConstant.CASE_STOP_ERROR_CODE, msg);
            }
            try {
                List<PersonalContact> thirdPeraonlContactList;
                switch (stopApplyCategory) {
                    case STOP_PHONE:
                        // 查询可停催电话的三方联系人
                        thirdPeraonlContactList = personalContactRepository.selectStopPhoneIdByCaseNumberAndContactRelation(caseNumber, selfContactRelationList);
                        if (CollectionUtils.isEmpty(thirdPeraonlContactList)) {
                            return;
                        }
                        this.phoneStopByContacts(thirdPeraonlContactList, casePauseActiveRequest, userModel);
                        break;
                    case STOP_SMS:
                        // 查询可停催短信的三方联系人
                        thirdPeraonlContactList = personalContactRepository.selectStopSmsIdByCaseNumberAndContactRelation(caseNumber, selfContactRelationList);
                        if (CollectionUtils.isEmpty(thirdPeraonlContactList)) {
                            return;
                        }
                        this.smsStopByContacts(thirdPeraonlContactList, casePauseActiveRequest, userModel);
                        break;
                    default:
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
                }
                // 存在可停催号码｜短信的联系人
                isStopAnyContract.set(true);
            } finally {
                distributedLock.unlock(key);
            }
        });
        // 是否联系人停催电话/短信完成
        if (!isStopAnyContract.get()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前无可停催的联系人！");
        }
    }

    /**
     * 案件停催
     *
     * @param casePauseActiveRequest 案件停催激活请求类
     * @param userModel              当前登录用户类
     * @return 处理标志
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> casePauseActive(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        Map<String, Object> resultMap = new HashMap<>();
//            停催电话：STOP_PHONE
//            解除停催电话：RELEASE_PHONE
//            停催短信：STOP_SMS
//            解除停催短信：RELEASE_SMS
//            停催客户：STOP_CASE
//            解除停催客户：RELEASE_CASE
        if (!StringUtils.isEmpty(casePauseActiveRequest.getApplyCategory())) {
            switch (casePauseActiveRequest.getApplyCategory()) {
                case "STOP_PHONE":
                    casePauseActiveRequest.setActionType(ActionType.PHONE_STOP);
                    resultMap = phoneStop(casePauseActiveRequest, userModel);
                    break;
                case "RELEASE_PHONE":
                    casePauseActiveRequest.setActionType(ActionType.PHONE_STOP_REMOVE);
                    resultMap = phoneRemove(casePauseActiveRequest, userModel);
                    break;
                case "STOP_SMS":
                    casePauseActiveRequest.setActionType(ActionType.SMS_STOP);
                    resultMap = smsStop(casePauseActiveRequest, userModel);
                    break;
                case "RELEASE_SMS":
                    casePauseActiveRequest.setActionType(ActionType.SMS_STOP_REMOVE);
                    resultMap = smsRemove(casePauseActiveRequest, userModel);
                    break;
                case "STOP_CASE":
                    casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
                    resultMap = caseStopOrRemove(casePauseActiveRequest, userModel);
                    break;
                case "RELEASE_CASE":
                    casePauseActiveRequest.setActionType(ActionType.CASE_STOP_REMOVE);
                    resultMap = caseStopOrRemove(casePauseActiveRequest, userModel);
                    break;
                default:
                    break;
            }
        }
        return resultMap;
    }

    public Map<String, Object> caseStopOrRemove(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        PauseCaseRequest pauseCaseRequest = new PauseCaseRequest();
        Map<String, Object> resultMap = new HashMap<>();
        //检验客户是否已经是停催
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(casePauseActiveRequest.getCaseNumber());
        if (null == caseInfo) {
            resultMap.put("result", "202");
            resultMap.put("description", "客户号不存在！");
            return resultMap;
        }
        boolean isStopCase = "STOP_CASE".equals(casePauseActiveRequest.getApplyCategory());
        if (caseInfo.getStopCollectionStatus().equals("YES") && isStopCase) {
            resultMap.put("result", "202");
            resultMap.put("description", "客户号已经是" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "状态！");
            return resultMap;
        }
        // 是否停催案件
        if (isStopCase) {
            // 校验停催天数是否错误
            Boolean forever = casePauseActiveRequest.getForever();
            String applyReason = casePauseActiveRequest.getApplyReason();
            Integer stopCollectionDays = casePauseActiveRequest.getStopCollectionDays();
            boolean isStopDaysError = this.isStopDaysError(forever, applyReason, stopCollectionDays);
            if (isStopDaysError) {
                resultMap.put("result", "201");
                resultMap.put("description", "停催天数修改内容不合规，请重新调整！");
                return resultMap;
            }
        }
        PlcCollectionLock plcCollectionLock = plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(casePauseActiveRequest.getCaseNumber(), CollectionLockStatus.LOCK.getCode());
        Date now = new Date();
        if(Objects.nonNull(plcCollectionLock)
                && Objects.nonNull(plcCollectionLock.getExpireDate())
                && now.before(plcCollectionLock.getExpireDate())){
            resultMap.put("result", "202");
            resultMap.put("description", "客户号已经是" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "状态！");
            return resultMap;
        }
        // 若解除停催需要校验是否客户处于停催状态
        if (Objects.equals("RELEASE_CASE", casePauseActiveRequest.getApplyCategory())) {
            if (!Objects.equals(caseInfo.getStopCollectionStatus(), "YES")) {
                resultMap.put("result", "202");
                resultMap.put("description", "解除" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "必须在客户已处于" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "状态中操作");
                return resultMap;
            }
        }
        // 租户Code
        String tenantCode = userModel.getSelectTenantCode();
        ApplyCategory stopCase = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.CASE_MEDIATE : ApplyCategory.CASE_STOP;
        ApplyCategory stopRemoveCase = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.CASE_MEDIATE_REMOVE : ApplyCategory.CASE_STOP_REMOVE;
        //1有无相同申请记录
        boolean exists = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(casePauseActiveRequest.getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.eq(isStopCase ? stopCase : stopRemoveCase)));
        if (exists) {
            resultMap.put("result", "201");
            resultMap.put("description", "已存在客户" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "申请，不能重复申请！");
            return resultMap;
        }
        // 有无停催修改申请
        boolean exists2 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(casePauseActiveRequest.getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_MODIFY, ApplyCategory.CASE_MEDIATE_MODIFY)));
        if (exists2) {
            resultMap.put("result", "201");
            resultMap.put("description", "已存在客户" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "修改申请，不能重复申请！");
            return resultMap;
        }
        //案件编号
        pauseCaseRequest.setCaseNumber(casePauseActiveRequest.getCaseNumber());
        // 案件类型
        pauseCaseRequest.setApplyCategory(isStopCase ? stopCase : stopRemoveCase);
        //申请原因
        pauseCaseRequest.setApplyDescription(casePauseActiveRequest.getApplyReason());
        pauseCaseRequest.setRemark(casePauseActiveRequest.getRemark());
        // 停催（调）扩展参数
        if (isStopCase) {
            Map<String, String> jsonMap = new HashMap<>();
            jsonMap.put("stopReason", casePauseActiveRequest.getApplyReason());
            jsonMap.put("forever", casePauseActiveRequest.getForever() ? "Y" : "N");
            jsonMap.put("stopCollectionDays", Objects.isNull(casePauseActiveRequest.getStopCollectionDays()) ? null : casePauseActiveRequest.getStopCollectionDays().toString());
            jsonMap.put("remark", casePauseActiveRequest.getRemark());
            pauseCaseRequest.setData(JSONObject.toJSONString(jsonMap));
        }
        ApplyResponse applyResponse = caseApplyRecordService.createApproval(pauseCaseRequest, userModel);
        String applyNo = applyResponse.getApplyNo();
        //3. 更新业务表
        StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setCaseInfo(caseInfo);
        stopCollectionBO.setUserId(userModel.getUserId());
        stopCollectionBO.setUserName(userModel.getUserName());
        stopCollectionBO.setRealName(userModel.getRealName());
        stopCollectionBO.setApplyNo(applyNo);
        if (isStopCase) {
            stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
            this.saveStopCollectionForCase(casePauseActiveRequest,stopCollectionBO);
        } else if ("RELEASE_CASE".equals(casePauseActiveRequest.getApplyCategory())) {
            stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE);
            stopCollectionBO.setNeedApprove(true);
            this.saveStopCollectionForCaseRemove(stopCollectionBO);
        }
        //号码停催
        FileUnionReq req = new FileUnionReq();
        try {
            req.setFileIdEn(casePauseActiveRequest.getFileIdEn());
            req.setUnionType("APPLY_PAUSE_CASE");
            CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
            if(caseApplyRecord.getId() != null){
                log.info("关联文件 applyNo：{}， applyId：{}", applyNo, caseApplyRecord.getId());
                req.setUnionId(caseApplyRecord.getId());
                systemBasisFeignClient.commonFileUnionFileCategory(req);
            }
        } catch (Exception e) {
            log.warn("文件关联异常 req：{}", req, e);
        }

        // 发布自动审批事件，事务提交后执行
        applicationEventPublisher.publishEvent(new AutoApproveEvent(this, applyNo, pauseCaseRequest.getApplyCategory(), userModel));
        resultMap.put("result", "200");
        resultMap.put("description", "申请成功！");
        resultMap.put("applyNo", applyResponse.getApplyNo());
        return resultMap;
    }

    public Map<String, Object> smsStop(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        Map<String, Object> resultMap = new HashMap<>();
        String[] split = casePauseActiveRequest.getContactId().split(",");
        List<Long> contIds = Arrays.stream(split).map(Long::parseLong).collect(Collectors.toList());
        // 获取相同号码的联系人，同时停催
        // 取所有号码
        Set<String> phoneList = personalContactRepository.selectContValuesById(contIds);
        if (CollectionUtils.isEmpty(phoneList)) {
            return null;
        }
        phoneList.removeIf(StringUtils::isEmpty);
        if (CollectionUtils.isEmpty(phoneList)) {
            return null;
        }
        String caseNumber = casePauseActiveRequest.getCaseNumber();
        // 根据号码查询
        List<PersonalContact> samePhoneList = personalContactRepository.selectByContValueCaseNumber(phoneList, caseNumber);
        if (CollectionUtils.isEmpty(samePhoneList)) {
            return null;
        }
        // 所有联系人Id
        List<Long> allContIds = samePhoneList.stream().map(PersonalContact::getId).collect(Collectors.toList());
        Map<Long, PersonalContact> idAndPersonalContactMap = samePhoneList.stream()
                .collect(Collectors.toMap(PersonalContact::getId, item -> item, (k1, k2) -> k2));
        CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(caseNumber);
        for (Long contId : allContIds) {
            //3. 更新业务表
            PersonalContact personalContact = idAndPersonalContactMap.get(contId);
            if (personalContact != null) {
                personalContact.setPauseSms(CommonFlag.YES);
                personalContact.setPauseSmsDate(new Date());
                    if (Objects.equals(casePauseActiveRequest.getForever(), Boolean.TRUE)) {
                        personalContact.setPauseSmsDueDate(DateUtils.parseDateTime("2999-12-31 23:59:59", DateUtils.YMDHMS2));
                    }else {
                        DateTime dateTime = DateUtil.offsetDay(new Date(), casePauseActiveRequest.getStopCollectionDays() - 1);
                        personalContact.setPauseSmsDueDate(LocalDateUtils.getEndTime(dateTime));
                    }
                logger.info("入库前，联系人信息：{}，当前时间：{}",personalContact,new Date());
                personalContactRepository.updateWhenPauseSms(personalContact.getId(), personalContact.getPauseSms().name(),
                        personalContact.getPauseSmsDate(), personalContact.getPauseSmsDueDate());
                logger.info("入库后，联系人信息：{}，当前时间：{}",personalContact,new Date());
                casePauseActiveRequest.setPhone(personalContact.getContValue());
                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                stopCollectionBO.setStopTypeEnum(StopTypeEnum.SMS);
                stopCollectionBO.setPersonalContact(personalContact);
                stopCollectionBO.setCaseInfo(byCaseNumber);
                stopCollectionBO.setUserId(userModel.getUserId());
                stopCollectionBO.setUserName(userModel.getUserName());
                stopCollectionBO.setRealName(userModel.getRealName());
                stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
                this.saveStopCollectionForContactStop(casePauseActiveRequest, stopCollectionBO);
            }else{
                resultMap.put("result","201");
                resultMap.put("description","没有联系人！");
                return resultMap;
            }
        }
        resultMap.put("result","200");
        resultMap.put("description","申请成功！");
        return resultMap;
    }

    /**
     * 联系人短信停催
     *
     * @param personalContactList 联系人列表
     * @param req                 req
     * @param userModel           当前用户
     */
    public void smsStopByContacts(List<PersonalContact> personalContactList, CasePauseActiveRequest req, UserModel userModel) {
        // 查询案件
        String caseNumber = req.getCaseNumber();
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        // 遍历停催
        for (PersonalContact personalContact : personalContactList) {
            // 停催联系人号码
            Long contId = personalContact.getId();
            personalContact.setPauseSms(CommonFlag.YES);
            personalContact.setPauseSmsDate(new Date());
            personalContact.setPauseSmsDueDate(this.setStopEndDate(req));
            personalContactRepository.updateWhenPauseSms(contId, personalContact.getPauseSms().name(),
                    personalContact.getPauseSmsDate(), personalContact.getPauseSmsDueDate());
            logger.info("stop sms,personalContact:{}", personalContact);
            // 停催流水
            StopCollectionBO stopCollectionBO = new StopCollectionBO();
            stopCollectionBO.setStopTypeEnum(StopTypeEnum.SMS);
            stopCollectionBO.setPersonalContact(personalContact);
            stopCollectionBO.setCaseInfo(caseInfo);
            stopCollectionBO.setUserId(userModel.getUserId());
            stopCollectionBO.setUserName(userModel.getUserName());
            stopCollectionBO.setRealName(userModel.getRealName());
            stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
            this.saveStopCollectionForContactStop(req, stopCollectionBO);
        }
    }

    /**
     * 短信解除
     *
     * @param casePauseActiveRequest casePauseActiveRequest
     * @param userModel userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> smsRemove(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        logger.info("smsRemove：{}", casePauseActiveRequest);
        String caseNumber = casePauseActiveRequest.getCaseNumber();
        Map<String, Object> resultMap = new HashMap<>(2);
        // 租户Code
        String tenantCode = userModel.getSelectTenantCode();
        ApplyCategory applyCategory = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.SMS_CASE_MEDIATE_REMOVE : ApplyCategory.SMS_CASE_STOP_REMOVE;
        StopTypeEnum stopTypeEnum = StopTypeEnum.SMS;
        StopActionEnum stopActionEnum = StopActionEnum.STOP_REMOVE;
        List<Long> contIdList = Arrays.stream(casePauseActiveRequest.getContactId().split(",")).map(Long::parseLong).collect(Collectors.toList());
        BooleanBuilder booleanBuilder = new BooleanBuilder(QPersonalContact.personalContact.id.in(contIdList)).and(QPersonalContact.personalContact.contValue.isNotNull());
        Iterable<PersonalContact> personalContactsIterable = personalContactRepository.findAll(booleanBuilder);
        if (!personalContactsIterable.iterator().hasNext()) {
            logger.info("list is Empty,caseNumber:{}", caseNumber);
            return null;
        }
        Map<String, List<PersonalContact>> personalContactListMap = IterableUtils.toList(personalContactsIterable).stream().collect(Collectors.groupingBy(PersonalContact::getContValue));
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        List<String> applyNoList = new ArrayList<>();
        personalContactListMap.forEach((contValue, personalContactList) -> {
            CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
            caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
            caseApplyRecordCommonRequest.setApplyDescription(casePauseActiveRequest.getApplyReason());
            caseApplyRecordCommonRequest.setRemark(casePauseActiveRequest.getRemark());
            caseApplyRecordCommonRequest.setCaseNumber(caseNumber);
            ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
            if (null == applyResponse || StringUtils.isEmpty(applyResponse.getApplyNo())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请失败！");
            }
            String applyNo = applyResponse.getApplyNo();
            personalContactList.forEach(personalContact -> {
                Long contId = personalContact.getId();
                boolean exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                        .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                        .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_REMOVE.getAction()))
                        .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在短信" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "解除申请，不能重复申请！");
                }
                exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                        .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                        .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_MODIFY.getAction()))
                        .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在短信" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "修改申请，不能重复申请！");
                }
                BooleanBuilder query = new BooleanBuilder();
                query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseNumber));
                query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
                query.and(QStopCollection.stopCollection.contId.eq(contId));
                query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
                Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
                if (!stopCollectionIterable.iterator().hasNext()) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该号码不处于" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "中");
                }
                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                stopCollectionBO.setStopTypeEnum(stopTypeEnum);
                stopCollectionBO.setPersonalContact(personalContact);
                stopCollectionBO.setCaseInfo(caseInfo);
                stopCollectionBO.setUserId(userModel.getUserId());
                stopCollectionBO.setUserName(userModel.getUserName());
                stopCollectionBO.setRealName(userModel.getRealName());
                stopCollectionBO.setStopActionEnum(stopActionEnum);
                stopCollectionBO.setNeedApprove(true);
                stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
                stopCollectionBO.setStopCollection(stopCollectionIterable.iterator().next());
                stopCollectionBO.setApplyNo(applyNo);
                this.saveStopCollectionRecord(stopCollectionBO);
            });
            // 发布自动审批事件，事务提交后执行
            applicationEventPublisher.publishEvent(new AutoApproveEvent(this, applyNo, applyCategory, userModel));
            applyNoList.add(applyNo);
        });
        resultMap.put("result", "200");
        resultMap.put("description", "申请号：" + String.join("，", applyNoList) + "；申请成功！请至我的申请查看审批进度。");
        return resultMap;
    }

    public Map<String, Object> phoneStop(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        String caseNumber = casePauseActiveRequest.getCaseNumber();
        logger.info("解除方法参数：{}", casePauseActiveRequest);
        Map<String, Object> resultMap = new HashMap<>();
        String[] split = casePauseActiveRequest.getContactId().split(",");
        List<Long> contIds = Arrays.stream(split).map(Long::parseLong).collect(Collectors.toList());
        // 获取相同号码的联系人，同时停催
        // 取所有号码
        Set<String> phoneList = personalContactRepository.selectContValuesById(contIds);
        if (CollectionUtils.isEmpty(phoneList)) {
            return null;
        }
        phoneList.removeIf(StringUtils::isEmpty);
        if (CollectionUtils.isEmpty(phoneList)) {
            return null;
        }
        // 根据号码查询
        List<PersonalContact> samePhoneList = personalContactRepository.selectByContValueCaseNumber(phoneList, caseNumber);
        if (CollectionUtils.isEmpty(samePhoneList)) {
            return null;
        }
        // 所有联系人Id
        List<Long> allContIds = samePhoneList.stream().map(PersonalContact::getId).collect(Collectors.toList());
        //新逻辑，电话停催新增校验
        Boolean flag = this.checkPersonalNumberPauseActive(caseNumber, Lists.newArrayList(phoneList));
        if (!flag) {
            log.error("phoneStop.checkPersonalNumberPauseActive is fail. caseNumber:{}, conIds:{}", caseNumber, allContIds);
            resultMap.put("result", "201");
            resultMap.put("description", "当前" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "号码包含了客户本人可作业的最后一个号码");
            return resultMap;
        }
        CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(caseNumber);
        Map<Long, PersonalContact> idAndPersonalContactMap = samePhoneList.stream()
                .collect(Collectors.toMap(PersonalContact::getId, item -> item, (k1, k2) -> k2));
        for (Long contId : allContIds) {
            //3. 更新业务表
            PersonalContact personalContact = idAndPersonalContactMap.get(contId);
            if (personalContact != null) {
                personalContact.setPausePhone(CommonFlag.YES);
                personalContact.setPausePhoneDate(new Date());
                if (Objects.equals(casePauseActiveRequest.getForever(), Boolean.TRUE)) {
                    personalContact.setPausePhoneDueDate(DateUtils.parseDateTime("2999-12-31 23:59:59", DateUtils.YMDHMS2));
                } else {
                    DateTime dateTime = DateUtil.offsetDay(new Date(), casePauseActiveRequest.getStopCollectionDays() - 1);
                    logger.info("停催有效期：{}", dateTime);
                    personalContact.setPausePhoneDueDate(LocalDateUtils.getEndTime(dateTime));
                }
                logger.info("入库前，联系人信息：{}，当前时间：{}", personalContact, new Date());
                personalContactRepository.updateWhenPausePhone(personalContact.getId(), personalContact.getPausePhone().name(),
                        personalContact.getPausePhoneDate(), personalContact.getPausePhoneDueDate());
                logger.info("入库后，联系人信息：{}，当前时间：{}", personalContact, new Date());
                casePauseActiveRequest.setPhone(personalContact.getContValue());
                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                stopCollectionBO.setStopTypeEnum(StopTypeEnum.PHONE);
                stopCollectionBO.setPersonalContact(personalContact);
                stopCollectionBO.setCaseInfo(byCaseNumber);
                stopCollectionBO.setUserId(userModel.getUserId());
                stopCollectionBO.setUserName(userModel.getUserName());
                stopCollectionBO.setRealName(userModel.getRealName());
                stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
                this.saveStopCollectionForContactStop(casePauseActiveRequest, stopCollectionBO);
                //新逻辑，停催成功后，给eventBus发送消息，单独trycatch不影响主流程
                CaseStopPhoneEvent event = null;
                try {
                    event = CaseStopPhoneEvent.builder().conId(contId).caseNumber(caseNumber).build();
                    log.info("phoneStop.eventBus start.event:{}", event);
                    asyncEventBus.post(event);
                } catch (Exception e) {
                    log.warn("phoneStop.eventBus is fail.event:{}", event, e);
                }
            } else {
                resultMap.put("result", "201");
                resultMap.put("description", "没有联系人！");
                return resultMap;
            }
        }
        //电话停催调用接口
        caseStopService.caseStop(null, allContIds, "STOP_BY_PHONE");
        resultMap.put("result", "200");
        resultMap.put("description", "申请成功！");
        return resultMap;
    }

    /**
     * 联系人电话停催
     *
     * @param personalContactList 联系人列表
     * @param req                 req
     * @param userModel           当前用户
     */
    public void phoneStopByContacts(List<PersonalContact> personalContactList, CasePauseActiveRequest req, UserModel userModel) {
        String caseNumber = req.getCaseNumber();
        logger.info("stop phone,req:{}", req);
        // 查询案件
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        // 遍历停催
        List<Long> allContIds = new ArrayList<>(personalContactList.size());
        for (PersonalContact personalContact : personalContactList) {
            Long contId = personalContact.getId();
            // 更新联系人号码停催信息
            personalContact.setPausePhone(CommonFlag.YES);
            personalContact.setPausePhoneDate(new Date());
            personalContact.setPausePhoneDueDate(this.setStopEndDate(req));
            personalContactRepository.updateWhenPausePhone(contId, personalContact.getPausePhone().name(),
                    personalContact.getPausePhoneDate(), personalContact.getPausePhoneDueDate());
            logger.info("stop phone,personalContact:{}", personalContact);
            // 停催流水
            StopCollectionBO stopCollectionBO = new StopCollectionBO();
            stopCollectionBO.setStopTypeEnum(StopTypeEnum.PHONE);
            stopCollectionBO.setPersonalContact(personalContact);
            stopCollectionBO.setCaseInfo(caseInfo);
            stopCollectionBO.setUserId(userModel.getUserId());
            stopCollectionBO.setUserName(userModel.getUserName());
            stopCollectionBO.setRealName(userModel.getRealName());
            stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
            this.saveStopCollectionForContactStop(req, stopCollectionBO);
            // 发送联系人号码停催消息
            this.sendStopPhoneEvent(caseNumber, contId);
            allContIds.add(contId);
        }
        // 预测外呼停催
        caseStopService.caseStop(null, allContIds, "STOP_BY_PHONE");
    }

    /**
     * 电话解除
     *
     * @param casePauseActiveRequest casePauseActiveRequest
     * @param userModel userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> phoneRemove(CasePauseActiveRequest casePauseActiveRequest, UserModel userModel) {
        logger.info("phoneRemove：{}", casePauseActiveRequest);
        String caseNumber = casePauseActiveRequest.getCaseNumber();
        Map<String, Object> resultMap = new HashMap<>(2);
        // 租户Code
        String tenantCode = userModel.getSelectTenantCode();
        ApplyCategory applyCategory = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.PHONE_CASE_MEDIATE_REMOVE : ApplyCategory.PHONE_CASE_STOP_REMOVE;
        StopTypeEnum stopTypeEnum = StopTypeEnum.PHONE;
        StopActionEnum stopActionEnum = StopActionEnum.STOP_REMOVE;
        List<Long> contIdList = Arrays.stream(casePauseActiveRequest.getContactId().split(",")).map(Long::parseLong).collect(Collectors.toList());
        BooleanBuilder booleanBuilder = new BooleanBuilder(QPersonalContact.personalContact.id.in(contIdList)).and(QPersonalContact.personalContact.contValue.isNotNull());
        Iterable<PersonalContact> personalContactsIterable = personalContactRepository.findAll(booleanBuilder);
        if (!personalContactsIterable.iterator().hasNext()) {
            logger.info("list is Empty,caseNumber:{}", caseNumber);
            return null;
        }
        Map<String, List<PersonalContact>> personalContactListMap = IterableUtils.toList(personalContactsIterable).stream().collect(Collectors.groupingBy(PersonalContact::getContValue));
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        List<String> applyNoList = new ArrayList<>();
        personalContactListMap.forEach((contValue, personalContactList) -> {
            CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
            caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
            caseApplyRecordCommonRequest.setApplyDescription(casePauseActiveRequest.getApplyReason());
            caseApplyRecordCommonRequest.setRemark(casePauseActiveRequest.getRemark());
            caseApplyRecordCommonRequest.setCaseNumber(caseNumber);
            ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
            if (null == applyResponse || StringUtils.isEmpty(applyResponse.getApplyNo())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请失败！");
            }
            String applyNo = applyResponse.getApplyNo();
            personalContactList.forEach(personalContact -> {
                Long contId = personalContact.getId();
                boolean exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                        .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                        .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_REMOVE.getAction()))
                        .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在电话" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "解除申请，不能重复申请！");
                }
                exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                        .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                        .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_MODIFY.getAction()))
                        .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                if (exists) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在电话" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "修改申请，不能重复申请！");
                }
                BooleanBuilder query = new BooleanBuilder();
                query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseNumber));
                query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
                query.and(QStopCollection.stopCollection.contId.eq(contId));
                query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
                Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
                if (!stopCollectionIterable.iterator().hasNext()) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该号码不处于停" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "中");
                }
                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                stopCollectionBO.setStopTypeEnum(stopTypeEnum);
                stopCollectionBO.setPersonalContact(personalContact);
                stopCollectionBO.setCaseInfo(caseInfo);
                stopCollectionBO.setUserId(userModel.getUserId());
                stopCollectionBO.setUserName(userModel.getUserName());
                stopCollectionBO.setRealName(userModel.getRealName());
                stopCollectionBO.setStopActionEnum(stopActionEnum);
                stopCollectionBO.setNeedApprove(true);
                stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
                stopCollectionBO.setStopCollection(stopCollectionIterable.iterator().next());
                stopCollectionBO.setApplyNo(applyNo);
                this.saveStopCollectionRecord(stopCollectionBO);
            });
            // 发布自动审批事件，事务提交后执行
            applicationEventPublisher.publishEvent(new AutoApproveEvent(this, applyNo, applyCategory, userModel));
            applyNoList.add(applyNo);
        });
        resultMap.put("result", "200");
        resultMap.put("description", "申请号：" + String.join("，", applyNoList) + "；申请成功！请至我的申请查看审批进度。");
        return resultMap;
    }

    /**
     * 案件停催激活审批结果执行业务流程
     *
     * @param applyNo      审批号
     * @return 执行结果标志
     */
    public boolean caseStopComplete(String applyNo, UserModel userModel) {
        try {
            CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
            String caseNumber = caseApplyRecord.getCaseNumber();
            Optional<CaseInfo> caseInfoRepositoryOne = caseInfoRepository.findOne(
                    QCaseInfo.caseInfo.caseNumber.eq(caseNumber)
            );
            CaseInfo caseInfo = caseInfoRepositoryOne.orElse(new CaseInfo());

            Optional<CaseInfoRecord> caseInfoRecordRepositoryOne = caseInfoRecordRepository.findOne(
                    QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber)
            );
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepositoryOne.orElse(new CaseInfoRecord());
            //消息拼接
            MsgNotice msgNotice = new MsgNotice();
            if(caseInfoRecordRepositoryOne.isPresent()){
                // 消息类型
                NoticeMsgName noticeMsgName = ApplyCategory.CASE_STOP.equals(caseApplyRecord.getApplyCategory()) ?
                        NoticeMsgName.PAUSE_CASE : NoticeMsgName.CASE_MEDIATE;
                msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
                msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
                msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
                msgNotice.setNoticeType(MsgNoticeType.TASK);
                msgNotice.setMsgType(NoticeMsgType.APPROVE);
                msgNotice.setMsgName(noticeMsgName);
            }
            ApplyStatus applyStatus = caseApplyRecord.getApplyStatus();
            if (ApplyStatus.PASS.equals(applyStatus)) {
//               1 更新案件信息表
                //审核通过后需清空案件的催收员，催收员所属机构，留存到日期，协催催收员，协催催收员所属机构，协催到日期并记录转出流水。
                if(caseInfoRecordRepositoryOne.isPresent()){
                    // 消息类型
                    String msg = ApplyCategory.CASE_STOP.equals(caseApplyRecord.getApplyCategory()) ?
                            "停催" : "停调";
                    msgNotice.setMsgContent("客户\"" + caseInfoRecord.getCaseInfo().getCustomerName() + "\""
                            + String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber()) + "客户" + msg + "申请审批通过");
                    if (Objects.nonNull(caseInfoRecord.getCurrentCollectorId())) {
                        //主催发送消息
                        msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                        Date date = new Date();
                        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                        msgNotice.setCreatedAt(date);
                        msgNotice.setUpdatedAt(date);
                        msgNotice.setIsDelete(0);
                        MsgNotice msgNoticeCopy = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice,msgNoticeCopy);
                        msgNoticeRepository.save(msgNoticeCopy);
                    }
                    if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
                        //协催发送消息
                        msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
                        Date date = new Date();
                        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                        msgNotice.setCreatedAt(date);
                        msgNotice.setUpdatedAt(date);
                        msgNotice.setIsDelete(0);
                        MsgNotice msgNoticeCopy = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice,msgNoticeCopy);
                        msgNoticeRepository.save(msgNoticeCopy);
                    }
                }
                //1.2.1客户信息更新为停催
                Iterable<StopCollectionRecord> recordIterable = stopCollectionRecordRepository.findAll(new BooleanBuilder().and(QStopCollectionRecord.stopCollectionRecord.applyNo.eq(caseApplyRecord.getApplyNo())));
                if (!recordIterable.iterator().hasNext()) {
                    log.error("数据异常,无法通过申请号applyNo={}查到流水记录", caseApplyRecord.getApplyNo());
                    throw new CjjClientException(500, "数据异常,无法通过申请号applyNo" + caseApplyRecord.getApplyNo() + "查到流水记录");
                }
                Date stopEndDate = recordIterable.iterator().next().getStopEndDate();
                caseInfoRepository.updateStopCaseById(caseInfo.getId(), Constants.YES, stopEndDate);
                this.dealCaseStopForApproved(caseApplyRecord, userModel, StopStatusEnum.STOPPING, null);
                    //调用数禾停催接口
                Map<String,String> page = caseStopService.caseStop(Arrays.asList(caseApplyRecord.getCaseNumber()),null,"STOP_BY_CUST");
                //AI停催
                caseStopService.aiStopCase(caseNumber);
                caseStopProducer.sendMsg(CaseStopMsg.builder().caseNumber(caseNumber).build());
                //一键外呼停催
                CaseStopPhoneEvent event = null;
                try {
                    event = CaseStopPhoneEvent.builder().caseNumber(caseInfo.getCaseNumber()).build();
                    log.info("dealCaseStop.eventBus start.event:{}", event);
                    asyncEventBus.post(event);
                } catch (Exception e) {
                    log.warn("eventBus is fail.event:{}", event, e);
                }

                //有一种特殊情况，就是停催审批成功之后，停催的时间就到了，直接再执行解停催
                Date date = DateUtils.currentDayClear();
                Date date1 = DateUtils.dateClear(stopEndDate);
                long res = date.getTime() - date1.getTime();
                if (res > 0) {
                    //先打印日志
                    log.info("案件:{},停催时间已到，直接执行解停催. 当前时间：{}， 停催解除时间：{}", caseInfo.getCaseNumber(), date.getTime(), date1.getTime());
                    this.autoCaseStopRemoveComplete(userModel, caseNumber);
                }
            }else{
                this.dealCaseStopForApproved(caseApplyRecord, userModel, StopStatusEnum.INVALID_BY_REJECT, null);
            }
            msgNoticeService.sendMessageToWeb(msgNotice.getUserId(),MessageType.TASK_NOTICE,MsgNoticeType.TASK);
            return true;
        } catch (Exception exception) {
            log.error("系统未知异常Exception.{}", exception);
            return false;
        }
    }

    //type 1 主催 2 协催 3两者
    public void handRecovery(String caseNumber,String type,UserModel userModel){
        log.info("手动回收案件,案件号:{}",caseNumber);
        Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(
                QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber)
        );
        if(!optional.isPresent()){
            log.info("手动回收案件,案件号:{}的分案信息为空",caseNumber);
            return;
        }
        CaseInfoRecord caseInfoRecord = optional.get();
        Date now = new Date();
        //全部回收 案件变更待分配
        if("3".equals(type)){
            //存在主催 回收主催
            if (Objects.nonNull(caseInfoRecord.getCurrentCollectorId())) {
                recycleCurrent(caseInfoRecord, userModel);
            }
            //存在协催 回收协催
            if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
                recycleAssistCase(caseInfoRecord, userModel);
            }
            CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
            caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
            caseInfo.setUpdatedAt(now);
            caseInfoRepository.save(caseInfo);
            caseInfoRecordRepository.delete(caseInfo.getCaseInfoRecords().get(0));
        }
        // 回收主催，不存在协催案件变更待分配
        if("1".equals(type)){
            recycleCurrent(caseInfoRecord, userModel);
            if (Objects.isNull(caseInfoRecord.getAssistCollectorId())) {
                CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
                caseInfo.setUpdatedAt(now);
                caseInfoRepository.save(caseInfo);
                caseInfoRecordRepository.delete(caseInfo.getCaseInfoRecords().get(0));
            }else {
                //1.2清空催收员信息
                caseInfoRecord.setCurrentCollectorId(null);
                caseInfoRecord.setCurrentCollectorRealName(null);
                caseInfoRecord.setCurrentCollectorCode(null);
                caseInfoRecord.setDeptId(null);
                caseInfoRecord.setDeptCode(null);
                caseInfoRecord.setDeptName(null);
                caseInfoRecord.setCaseExpireDate(null);
                caseInfoRecord.setHandworkCode(null);
                caseInfoRecord.setUpdatedAt(now);
                caseInfoRecordRepository.save(caseInfoRecord);
            }
        }
        //回收协催，不存在主催案件变更待分配
        if("2".equals(type)){
            recycleAssistCase(caseInfoRecord, userModel);
            if (Objects.isNull(caseInfoRecord.getCurrentCollectorId())) {
                CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
                caseInfo.setUpdatedAt(now);
                caseInfoRepository.save(caseInfo);
                caseInfoRecordRepository.delete(caseInfo.getCaseInfoRecords().get(0));
            }else {
                //1.2清空催收员信息
                caseInfoRecord.setAssistCollectorId(null);
                caseInfoRecord.setAssistCollectorRealName(null);
                caseInfoRecord.setAssistDeptCode(null);
                caseInfoRecord.setAssistDeptId(null);
                caseInfoRecord.setAssistDeptName(null);
                caseInfoRecord.setAssistCaseExpireDate(null);
                caseInfoRecord.setUpdatedAt(now);
                caseInfoRecordRepository.save(caseInfoRecord);
            }
        }
        log.info("案件号:{}已正常回收", caseNumber);
    }

    /**
     * 回收主催
     * @param caseInfoRecord
     * @param userModel
     */
    void recycleCurrent(CaseInfoRecord caseInfoRecord, UserModel userModel){
        Date now = new Date();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord=new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.MANUAL_RECYCLING);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        //流转属性
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
        //主催发送消息
        //消息拼接
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
        msgNotice.setMsgType(NoticeMsgType.CASE_TURN);
        msgNotice.setMsgName(NoticeMsgName.CASE_TURN);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                +String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+"电催案件流出");
        msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }

    /**
     * 回收协催
     * @param caseInfoRecord
     * @param userModel
     */
    void recycleAssistCase(CaseInfoRecord caseInfoRecord, UserModel userModel){
        Date now = new Date();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord=new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.MANUAL_RECYCLING);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        //流转属性
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
        //协催发送消息
        //消息拼接
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
        msgNotice.setMsgType(NoticeMsgType.CASE_TURN);
        msgNotice.setMsgName(NoticeMsgName.CASE_TURN);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                +String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+"电催案件流出");
        msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }


    /**
     * 案件停催激活审批结果执行业务流程
     *
     * @param applyNo 审批号
     * @return 执行结果标志
     */
    public boolean caseStopRemoveComplete(String applyNo, UserModel userModel) {
        try {
            CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
            CaseInfo caseInfoDO = caseInfoService.findCaseInfo(caseApplyRecord.getCaseNumber());
            // 消息类型
            NoticeMsgName noticeMsgName = ApplyCategory.CASE_STOP_REMOVE.equals(caseApplyRecord.getApplyCategory()) ?
                    NoticeMsgName.PAUSE_CASE_ACTIVE : NoticeMsgName.CASE_MEDIATE_REMOVE;
            //消息拼接
            MsgNotice msgNotice = new MsgNotice();
            msgNotice.setCaseNumber(caseInfoDO.getCaseNumber());
            msgNotice.setUid(caseInfoDO.getUid());
            msgNotice.setNoticeType(MsgNoticeType.TASK);
            msgNotice.setCustomerName(caseInfoDO.getCustomerName());
            msgNotice.setMsgType(NoticeMsgType.APPROVE);
            msgNotice.setMsgName(noticeMsgName);
            if (ApplyStatus.PASS.equals(caseApplyRecord.getApplyStatus())) {
                Iterable<CaseInfo> caseInfoRecordRepositoryAll = caseInfoRepository.findAll(
                        QCaseInfo.caseInfo.caseNumber.eq(caseApplyRecord.getCaseNumber()));
                for (CaseInfo caseInfo : caseInfoRecordRepositoryAll) {
                    this.dealCaseStopForApproved(caseApplyRecord, userModel, StopStatusEnum.REMOVED, RemoveApplyStatusEnum.PASS);
                    caseInfoRepository.removeStopById(caseInfo.getId());
                    //删除
                    log.info("案件:{},案件记录:{},停催类型:{},停催截止时间:{}"
                            , caseInfo.getCaseNumber()
                            , caseInfo.getId()
                            , caseInfo.getCollectionStatus()
                            , caseInfo.getStopExpireDate());
                }
                // 消息类型
                String msg = ApplyCategory.CASE_STOP_REMOVE.equals(caseApplyRecord.getApplyCategory()) ?
                        "停催" : "停调";
                msgNotice.setMsgContent("客户\"" + caseInfoDO.getCustomerName() + "\""
                        + String.format(Constant.MSG_FORMAT, caseInfoDO.getCaseNumber()) + "客户案件"+ msg +"解除申请审批通过");
                msgNotice.setUserId(caseApplyRecord.getApplyUserId());
                Date date = new Date();
                msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                msgNotice.setCreatedAt(date);
                msgNotice.setUpdatedAt(date);
                msgNotice.setIsDelete(0);
                msgNoticeRepository.save(msgNotice);
            }else{
                // 消息类型
                String msg = ApplyCategory.CASE_STOP_REMOVE.equals(caseApplyRecord.getApplyCategory()) ?
                        "停催" : "停调";
                msgNotice.setMsgContent("客户\"" + caseInfoDO.getCustomerName() + "\""
                        + String.format(Constant.MSG_FORMAT, caseInfoDO.getCaseNumber()) + "客户案件"+ msg +"解除申请审批拒绝");
                msgNotice.setUserId(caseApplyRecord.getApplyUserId());
                Date date = new Date();
                msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                msgNotice.setCreatedAt(date);
                msgNotice.setUpdatedAt(date);
                msgNotice.setIsDelete(0);
                msgNoticeRepository.save(msgNotice);
                // 注：这里为解除停催被拒绝
                this.dealCaseStopForApproved(caseApplyRecord, userModel, null,RemoveApplyStatusEnum.REJECT);
            }
            //图标上的动态数字实时展示
            msgNoticeService.sendMessageToWeb(msgNotice.getUserId(),MessageType.TASK_NOTICE,MsgNoticeType.TASK);
            return true;
        } catch (Exception exception) {
            exception.printStackTrace();
            log.error("系统未知异常Exception.{}", exception.getMessage());
            return false;
        }
    }

    /**
     * 自动案件停催激活审批结果执行业务流程
     * @param userModel userModel
     * @param caseNumber caseNumber
     * @return boolean
     */
    public boolean autoCaseStopRemoveComplete(UserModel userModel, String caseNumber) {
        try {
            Iterable<CaseInfo> caseInfoRecordRepositoryAll = caseInfoRepository.findAll(
                    QCaseInfo.caseInfo.caseNumber.eq(caseNumber));
            for (CaseInfo caseInfo : caseInfoRecordRepositoryAll) {
                //3. 更新业务表
                StopCollectionBO stopCollectionBO = new StopCollectionBO();
                stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
                stopCollectionBO.setCaseInfo(caseInfo);
                stopCollectionBO.setUserId(userModel.getUserId());
                stopCollectionBO.setUserName(userModel.getUserName());
                stopCollectionBO.setRealName(userModel.getRealName());
                stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE_AUTO);
                stopCollectionBO.setNeedApprove(false);
                this.saveStopCollectionForCaseRemove(stopCollectionBO);
                caseInfoRepository.removeStopById(caseInfo.getId());
            }
            return true;
        } catch (Exception exception) {
            log.error("系统未知异常Exception.{}", exception);
            return false;
        }
    }

    /**
     * 案件停催修改到期日审批结果执行业务流程
     *
     * @param applyNo      审批号
     * @return 执行结果标志
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean caseStopUpdateComplete(String applyNo, UserModel userModel) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QStopCollectionRecord.stopCollectionRecord.applyNo.eq(caseApplyRecord.getApplyNo()));
        Iterable<StopCollectionRecord> iterable = stopCollectionRecordRepository.findAll(booleanBuilder);
        if (!iterable.iterator().hasNext()) {
            log.error("无法通过applyNo={}查到停催记录", caseApplyRecord.getApplyNo());
            throw new CjjClientException(500, "数据异常");
        }
        StopCollectionRecord stopCollectionRecord = iterable.iterator().next();
        // 再次校验停催状态
        CaseInfo caseInfo = caseInfoService.findCaseInfo(caseApplyRecord.getCaseNumber());
        if (Objects.isNull(caseInfo) || !Objects.equals(caseInfo.getStopCollectionStatus(), "YES")) {
            log.error("修改停催天数审批更新失败,案件不为停催状态,caseNumber={},stopCollectionStatus={}", caseInfo.getCaseNumber(), caseInfo.getStopCollectionStatus());
            return false;
        }
        this.dealCaseStopForApproved(caseApplyRecord, userModel, StopStatusEnum.STOPPING, null);
        ApplyStatus applyStatus = caseApplyRecord.getApplyStatus();
        if (Objects.equals(ApplyStatus.PASS, applyStatus)) {
            caseInfo.setStopExpireDate(stopCollectionRecord.getStopEndDate());
            caseInfo.setUpdatedAt(new Date());
            caseInfoRepository.save(caseInfo);
        }
        return true;
    }

    /**
     * 检查案件是否停催状态
     *
     * @param casePauseActiveCheckRequest 停催案件页面请求类
     * @param userModel                   当前用户登录类
     * @return 停催案件返回类
     */
    public CasePauseActiveResponse checkCasePause(CasePauseActiveCheckRequest casePauseActiveCheckRequest, UserModel userModel) {
        CasePauseActiveResponse casePauseActiveResponse = new CasePauseActiveResponse();
        try {
            casePauseActiveResponse.setCaseNumber(casePauseActiveCheckRequest.getCaseNumber());
        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
            casePauseActiveResponse.setPauseOrActive(false);
            log.error("案件:{}在案件信息表中无记录.", casePauseActiveResponse.getCaseNumber());
            indexOutOfBoundsException.printStackTrace();
        }
        log.info("案件:{}停催截止日期{},是否停催标志:{}.",
                casePauseActiveResponse.getCaseNumber(),
                casePauseActiveResponse.getLeaveDueDate(),
                casePauseActiveResponse.isPauseOrActive()
        );
        return casePauseActiveResponse;
    }

    /**
     * 停崔案件审核页面信息查询
     *
     * @param casePauseActiveQueryInfoRequest 停催案件页面请求类
     * @param userModel                       当前用户登录类
     * @return 停催案件返回类
     */
    public CasePauseActiveResponse getCasePauseInfo(CasePauseActiveQueryInfoRequest casePauseActiveQueryInfoRequest, UserModel userModel) {
        CasePauseActiveResponse casePauseActiveResponse = new CasePauseActiveResponse();
        Optional<CaseApplyRecord> caseApplyRecordRepositoryOne = caseApplyRecordRepository.findOne(QCaseApplyRecord.caseApplyRecord.id.eq(casePauseActiveQueryInfoRequest.getApplyId())
        );
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepositoryOne.orElse(new CaseApplyRecord());
        casePauseActiveResponse.setApplyCategory(caseApplyRecord.getApplyCategory());
        casePauseActiveResponse.setApplyDescription(caseApplyRecord.getApplyDescription());
        casePauseActiveResponse.setOperatorRealName(caseApplyRecord.getOperatorRealName());
        casePauseActiveResponse.setChannelType(ChannelType.SELF);
        casePauseActiveResponse.setDepartmentName(caseApplyRecord.getApplyUserDeptName());
        casePauseActiveResponse.setApplyStatus(caseApplyRecord.getApplyStatus());
        return casePauseActiveResponse;
    }

    /**
     * 停催电话/短信场景-生成停催
     * 目前会写2个表。1、停催管理表 2、停催流水表
     * @param casePauseActiveRequest 前端请求对象
     * @param stopCollectionBO 停催业务BO
     * @return 停催管理实体
     */
    public StopCollection saveStopCollectionForContactStop(CasePauseActiveRequest casePauseActiveRequest, StopCollectionBO stopCollectionBO) {
        CaseInfo caseInfo = stopCollectionBO.getCaseInfo();
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        PersonalContact personalContact = stopCollectionBO.getPersonalContact();
        // 根据停催类型查询
        BooleanBuilder query = new BooleanBuilder();
        query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
        query.and(QStopCollection.stopCollection.contId.eq(personalContact.getId()));
        query.and(QStopCollection.stopCollection.stopStatus.ne(StopStatusEnum.REMOVED.getStatus())); // 状态不为已解除的记录
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
        StopCollection stopCollection;
        if (stopCollectionIterable.iterator().hasNext()) {
            // 已经存在的更新停催相应业务字段
            stopCollection = stopCollectionIterable.iterator().next();
            if (Objects.nonNull(casePauseActiveRequest.getStopExpireDate())) {
                stopCollection.setStopEndDate(casePauseActiveRequest.getStopExpireDate());
            } else {
                stopCollection.setStopEndDate(this.setStopEndDate(casePauseActiveRequest));
            }
            stopCollection.setApplyUserName(stopCollectionBO.getUserName());
            stopCollection.setApplyRealName(stopCollectionBO.getRealName());
            stopCollection.setApplyFromSystem(stopCollectionBO.getSystem());
            stopCollection.setStopReason(casePauseActiveRequest.getApplyReason());
            stopCollection.setStopRemark(casePauseActiveRequest.getRemark());
            stopCollection.setUpdatedAt(new Date());
        } else {
            // 不存在则新插入一条停催记录
            Date now = new Date();
            stopCollection = new StopCollection();
            stopCollection.setCaseInfo(stopCollectionBO.getCaseInfo());
            stopCollection.setContId(stopCollectionBO.getPersonalContact().getId());
            stopCollection.setContName(stopCollectionBO.getPersonalContact().getContName());
            stopCollection.setContValue(stopCollectionBO.getPersonalContact().getContValue());
            stopCollection.setStopType(stopCollectionBO.getStopTypeEnum().getType());
            stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
            stopCollection.setStopStartTime(now);
            if (Objects.nonNull(casePauseActiveRequest.getStopExpireDate())) {
                stopCollection.setStopEndDate(casePauseActiveRequest.getStopExpireDate());
            } else {
                stopCollection.setStopEndDate(this.setStopEndDate(casePauseActiveRequest));
            }
            stopCollection.setApplyUserName(stopCollectionBO.getUserName());
            stopCollection.setApplyRealName(stopCollectionBO.getRealName());
            stopCollection.setApplyFromSystem(stopCollectionBO.getSystem());
            stopCollection.setStopReason(casePauseActiveRequest.getApplyReason());
            stopCollection.setStopRemark(casePauseActiveRequest.getRemark());
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
            stopCollection.setCreatedAt(now);
            stopCollection.setUpdatedAt(now);
        }
        StopCollection result = stopCollectionRepository.save(stopCollection);
        stopCollectionBO.setStopCollection(result);
        // 写入停催流水表
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }

    /**
     * 停催电话/短信场景-解除停催
     * 目前会写2个表。1、停催管理表 2、停催流水表
     * @param casePauseActiveRequest 前端请求对象,可以为null
     * @param stopCollectionBO 停催业务BO
     * @return 停催管理实体
     */
    public StopCollection saveStopCollectionForContactRemove(CasePauseActiveRequest casePauseActiveRequest, StopCollectionBO stopCollectionBO) {
        CaseInfo caseInfo = stopCollectionBO.getCaseInfo();
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        PersonalContact personalContact = stopCollectionBO.getPersonalContact();
        // 根据停催类型查询
        BooleanBuilder query = new BooleanBuilder();
        query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
        query.and(QStopCollection.stopCollection.contId.eq(personalContact.getId()));
        query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
        if (!stopCollectionIterable.iterator().hasNext()) {
            throw new CjjClientException(500, "该号码不处于停催中");
        }
        StopCollection stopCollection = stopCollectionIterable.iterator().next();
        // 特殊处理：停催解除原因如果为空，则取之前停催原因(感觉产品设计不合理)
        if (!Objects.isNull(casePauseActiveRequest) &&
                !org.apache.commons.lang3.StringUtils.isBlank(casePauseActiveRequest.getApplyReason())) {
            stopCollection.setStopReason(casePauseActiveRequest.getApplyReason());
        }
        // 更新停催相应业务字段,联系人停催无需审批
        Date now = new Date();
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        stopCollection.setRemoveTime(now);
        //stopCollection.setStopEndDate(now);
        stopCollection.setRemoveUserName(stopCollectionBO.getUserName());
        stopCollection.setRemoveRealName(stopCollectionBO.getRealName());
        stopCollection.setRemoveFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(casePauseActiveRequest)) {
            stopCollection.setRemoveReason(casePauseActiveRequest.getApplyReason());
            stopCollection.setRemoveRemark(casePauseActiveRequest.getRemark());
        }
        stopCollection.setUpdatedAt(now);
        stopCollectionRepository.save(stopCollection);
        stopCollectionBO.setStopCollection(stopCollection);
        // 写入停催流水表
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }

    /**
     * 案件停催场景-生成停催
     * @param casePauseActiveRequest 前端请求对象
     * @param stopCollectionBO 停催业务BO
     * @return 停催管理实体
     */
    public StopCollection saveStopCollectionForCase(CasePauseActiveRequest casePauseActiveRequest, StopCollectionBO stopCollectionBO){
        CaseInfo caseInfo = stopCollectionBO.getCaseInfo();
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        // 根据停催类型查询
        BooleanBuilder query = new BooleanBuilder();
        query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
        query.and(QStopCollection.stopCollection.stopStatus.in(Arrays.asList(StopStatusEnum.STOPPING.getStatus(), StopStatusEnum.STOP_APPROVING.getStatus())));
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
        StopCollection stopCollection;
        // 业务幂等，数据正常情况下，不可能查出来2条
        if (stopCollectionIterable.iterator().hasNext()) {
            // 已经存在的更新停催相应业务字段
            stopCollection = stopCollectionIterable.iterator().next();
            if (Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.STOP_APPROVING.getStatus())) {
                log.error("案件case_number={}停催审批中,用户重复申请",stopCollectionBO.getCaseInfo().getCaseNumber());
                throw new CjjClientException(501,"停催审批中,请勿重复提交");
            }else {
                log.error("案件case_number={}停催中,用户重复申请",stopCollectionBO.getCaseInfo().getCaseNumber());
                throw new CjjClientException(501,"该客户已停催");
            }
        } else {
            // 不存在则新插入一条停催记录
            Date now = new Date();
            stopCollection = new StopCollection();
            stopCollection.setCaseInfo(stopCollectionBO.getCaseInfo());
            stopCollection.setStopType(stopCollectionBO.getStopTypeEnum().getType());
            stopCollection.setStopStatus(StopStatusEnum.STOP_APPROVING.getStatus());
            stopCollection.setStopStartTime(now);
            stopCollection.setStopEndDate(this.setStopEndDate(casePauseActiveRequest));
            stopCollection.setApplyUserName(stopCollectionBO.getUserName());
            stopCollection.setApplyRealName(stopCollectionBO.getRealName());
            stopCollection.setApplyFromSystem(stopCollectionBO.getSystem());
            stopCollection.setStopReason(casePauseActiveRequest.getApplyReason());
            stopCollection.setStopRemark(casePauseActiveRequest.getRemark());
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
            stopCollection.setCreatedAt(now);
            stopCollection.setUpdatedAt(now);
        }
        StopCollection result = stopCollectionRepository.save(stopCollection);
        stopCollectionBO.setStopCollection(result);
        // 写入停催流水表
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }

    /**
     * 案件申请解除停催场景-解除停催
     * @param stopCollectionBO 停催业务BO
     * @return 停催管理实体
     */
    public StopCollection saveStopCollectionForCaseRemove(StopCollectionBO stopCollectionBO){
        CaseInfo caseInfo = stopCollectionBO.getCaseInfo();
        StopTypeEnum stopTypeEnum = stopCollectionBO.getStopTypeEnum();
        // 根据停催类型查询
        BooleanBuilder query = new BooleanBuilder();
        query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        query.and(QStopCollection.stopCollection.stopType.eq(stopTypeEnum.getType()));
        query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);

        if (!stopCollectionIterable.iterator().hasNext()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该案件不处于停催中");
        }
        StopCollection stopCollection = stopCollectionIterable.iterator().next();
        // 已经存在的更新停催相应业务字段
        if (Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.STOP_APPROVING.getStatus()) && stopCollectionBO.isNeedApprove()) {
            log.error("案件case_number={}停催解除审批中,用户重复申请", stopCollectionBO.getCaseInfo().getCaseNumber());
            throw new CjjClientException(501, "停催解除审批中,请勿重复提交");
        }

        // 是否需要审批
        if (stopCollectionBO.isNeedApprove()) {
            // 更新解除状态为解除停催申请中
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PENDING.getStatus());
        } else {
            stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
            stopCollection.setRemoveTime(new Date());
            stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        }
        stopCollection.setRemoveUserName(stopCollectionBO.getUserName());
        stopCollection.setRemoveRealName(stopCollectionBO.getRealName());
        stopCollection.setRemoveFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest())) {
            stopCollection.setRemoveReason(stopCollectionBO.getCasePauseActiveRequest().getApplyReason());
            stopCollection.setRemoveRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        }
        stopCollection.setUpdatedAt(new Date());
        StopCollection result = stopCollectionRepository.save(stopCollection);
        stopCollectionBO.setStopCollection(result);
        // 写入停催流水表
        this.saveStopCollectionRecord(stopCollectionBO);
        return stopCollection;
    }

    /**
     * 案件停催状态修改业务场景下(包括停催审批通过、停催解除审批通过)，处理停催流水
     */
    public StopCollection dealCaseStopForApproved(CaseApplyRecord caseApplyRecord, UserModel userModel, StopStatusEnum stopStatusEnum, RemoveApplyStatusEnum removeApplyStatusEnum) {
        String applyNo = caseApplyRecord.getApplyNo();
        Iterable<StopCollectionRecord> recordIterable = stopCollectionRecordRepository.findAll(new BooleanBuilder().and(QStopCollectionRecord.stopCollectionRecord.applyNo.eq(applyNo)));
        if (!recordIterable.iterator().hasNext()) {
            log.error("数据异常,无法通过停催申请号applyNo={}查到停催流水记录", applyNo);
            throw new CjjClientException(500, "数据异常,无法通过停催申请号applyNo" + applyNo + "查到停催流水记录");
        }
        Date now = new Date();
        StopCollectionRecord stopCollectionRecord = recordIterable.iterator().next();
        Optional<StopCollection> optional = stopCollectionRepository.findById(stopCollectionRecord.getStopCollectionId());
        StopCollection stopCollection = optional.orElseThrow(() -> new CjjClientException(500, "数据异常,stopCollectionId=" + stopCollectionRecord.getStopCollectionId()));

        // 更新流水表审批相关字段
        stopCollectionRecord.setApproveUserId(userModel.getUserId());
        stopCollectionRecord.setApproveUserName(userModel.getUserName());
        stopCollectionRecord.setApproveRealName(userModel.getRealName());
        if (Objects.equals(ApplyStatus.PASS, caseApplyRecord.getApplyStatus())) {
            stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
            // 审批通过再次更新停催管理表的停催结束日期(修改停催到期日场景下需要)
            stopCollection.setStopEndDate(stopCollectionRecord.getStopEndDate());
            // 如果是修改停催到期日,还要更新停催主表的原因和备注
            if (Objects.equals(StopActionEnum.STOP_MODIFY.getAction(), stopCollectionRecord.getStopAction())) {
                stopCollection.setStopReason(stopCollectionRecord.getReason());
                stopCollection.setStopRemark(stopCollectionRecord.getRemark());
            }
        } else if (Objects.equals(ApplyStatus.REJECT, caseApplyRecord.getApplyStatus())) {
            stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.REJECT.getStatus());
        }else if(Objects.equals(ApplyStatus.OVERDUE, caseApplyRecord.getApplyStatus())){
            stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.OVERDUE.getStatus());
        }
        stopCollectionRecord.setUpdatedAt(now);
        stopCollectionRecordRepository.save(stopCollectionRecord);

        // 更新停催管理表
        if (Objects.nonNull(stopStatusEnum)) {
            stopCollection.setStopStatus(stopStatusEnum.getStatus());
            if (Objects.equals(StopStatusEnum.REMOVED, stopStatusEnum)) {
                stopCollection.setRemoveTime(now);
            }
        }
        if (Objects.nonNull(removeApplyStatusEnum)) {
            stopCollection.setRemoveApplyStatus(removeApplyStatusEnum.getStatus());
        }
        stopCollection.setUpdatedAt(now);
        stopCollectionRepository.save(stopCollection);
        return stopCollection;
    }

    /**
     * 客户停催过期
     *
     * @param applyNo 申请号
     */
    @Transactional(rollbackFor = Exception.class)
    public void overdueStopCollection(String applyNo) {
        // 查询停催流水
        List<StopCollectionRecord> stopCollectionRecordList = stopCollectionRecordRepository.findByApplyNo(applyNo);
        if (CollectionUtils.isEmpty(stopCollectionRecordList)) {
            log.error("cannot find stop collection record,applyNo:{}", applyNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "数据异常,无法通过停催申请号applyNo" + applyNo + "查到停催流水记录");
        }
        stopCollectionRecordList.forEach(stopCollectionRecord -> {
            // 更新流水表审批相关字段
            Long id = stopCollectionRecord.getId();
            stopCollectionRecordRepository.updateApproveById(id, 0L, Constants.SYSTEM_STR, Constants.SYSTEM_STR, StopApplyStatusEnum.OVERDUE.getStatus());
            // 更新停催管理表
            Long stopCollectionId = stopCollectionRecord.getStopCollectionId();
            stopCollectionRepository.updateStopStatusById(stopCollectionId, StopStatusEnum.INVALID_BY_OVERDUE.getStatus());
        });
    }

    private Date setStopEndDate(CasePauseActiveRequest casePauseActiveRequest) {
        Date stopEndDate;
        if (Objects.equals(casePauseActiveRequest.getForever(), Boolean.TRUE)) {
            stopEndDate = DateUtils.parseDateTime("2999-12-31 23:59:59", DateUtils.YMDHMS2);
        } else {
            stopEndDate = LocalDateUtils.getEndTime(DateUtil.offsetDay(new Date(), casePauseActiveRequest.getStopCollectionDays() - 1));
        }
        return stopEndDate;
    }

    /**
     * 保存停催流水记录
     */
    private void saveStopCollectionRecord(StopCollectionBO stopCollectionBO) {
        StopCollectionRecord record = new StopCollectionRecord();
        Date now = new Date();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getBizNo())) {
            record.setBizNo(stopCollectionBO.getBizNo());
        } else {
            record.setBizNo(DateUtils.convert2Str(now, DateUtils.YMDHMS) + "_" + stopCollectionBO.getCaseInfo().getCaseNumber() + "_" + ShortUUID.generateShortUuid());
        }
        record.setCaseNumber(stopCollectionBO.getCaseInfo().getCaseNumber());
        if (Objects.nonNull(stopCollectionBO.getPersonalContact())) {
            record.setContId(stopCollectionBO.getPersonalContact().getId());
            record.setContName(stopCollectionBO.getPersonalContact().getContName());
            record.setContValue(stopCollectionBO.getPersonalContact().getContValue());
        }
        record.setStopCollectionId(stopCollectionBO.getStopCollection().getId());
        record.setStopType(stopCollectionBO.getStopTypeEnum().getType());
        record.setStopAction(stopCollectionBO.getStopActionEnum().getAction());
        if (Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP) ||
                Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_MODIFY)) {
            record.setStopBizDate(stopCollectionBO.getStopCollection().getStopStartTime());
        } else if (Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_REMOVE) ||
                Objects.equals(stopCollectionBO.getStopActionEnum(), StopActionEnum.STOP_REMOVE_AUTO)) {
            record.setStopBizDate(now);
        } else {
            record.setStopBizDate(now);
        }
        record.setStopEndDate(stopCollectionBO.getStopCollection().getStopEndDate());
        // 申请号可以为空，为空代表不走审批
        record.setApplyNo(stopCollectionBO.getApplyNo());
        if (org.apache.commons.lang3.StringUtils.isBlank(stopCollectionBO.getApplyNo())) {
            record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        } else {
            record.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());
        }
        if (Objects.equals(Boolean.FALSE, stopCollectionBO.isNeedApprove())) {
            record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        }
        record.setApplyTime(now);
        record.setApplyUserId(stopCollectionBO.getUserId());
        record.setApplyUserName(stopCollectionBO.getUserName());
        record.setApplyRealName(stopCollectionBO.getRealName());
        record.setFromSystem(stopCollectionBO.getSystem());
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest()) &&
                org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getCasePauseActiveRequest().getApplyReason())) {
            record.setReason(stopCollectionBO.getCasePauseActiveRequest().getApplyReason());
            record.setRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        } else {
            // 感觉产品设计不合理,这里没有原因取的是stop_collection表的停催原因
            record.setReason(stopCollectionBO.getStopCollection().getStopReason());
        }
        if (Objects.nonNull(stopCollectionBO.getCasePauseActiveRequest()) &&
                org.apache.commons.lang3.StringUtils.isNotBlank(stopCollectionBO.getCasePauseActiveRequest().getRemark())) {
            record.setRemark(stopCollectionBO.getCasePauseActiveRequest().getRemark());
        }
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        stopCollectionRecordRepository.save(record);
    }

    /**
     * 接口:更新停催天数
     */
    @Transactional(rollbackFor = Exception.class)
    public StopUpdateResponse updateStopDays(UpdateStopDaysRequest request, UserModel userModel) {
        List<StopCollection> stopCollectionList = stopCollectionRepository.findAllById(request.getIdList());
        if (CollectionUtils.isEmpty(stopCollectionList)) {
            throw new CjjClientException(ErrorResponseConstant.STOP_COLLECTION_MISS_ERROR_CODE,
                    ErrorResponseConstant.STOP_COLLECTION_MISS_ERROR_MSG);
        }
        // 把停催天数转换成停催日期
        Date stopEndDate;
        if (Objects.equals(request.getForever(), Boolean.TRUE)) {
            stopEndDate = DateUtils.parseDateTime("2999-12-31", DateUtils.YMD2);
        } else {
            stopEndDate = DateUtil.offsetDay(new Date(), request.getStopCollectionDays() - 1);
        }
        request.setStopEndDate(stopEndDate);
        // 先校验数据,再操作,
        stopCollectionList.forEach(stopCollection -> {
            if (!Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.STOPPING.getStatus())) {
                throw new CjjClientException(201, "案件caseNumber=" + stopCollection.getCaseInfo().getCaseNumber() + "不处于" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "中");
            }
            if (!Objects.equals(stopCollection.getStopType(), request.getApplyCategory())) {
                throw new CjjClientException(201, "案件caseNumber=" + stopCollection.getCaseInfo().getCaseNumber() + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "类型不正确");
            }
        });
        if (Objects.equals(request.getApplyCategory(), StopTypeEnum.PHONE.getType())) {
            List<String> applyNoList = this.updatePhoneStopDaysForContact(request, userModel, stopCollectionList);
            StopUpdateResponse stopUpdateResponse = new StopUpdateResponse();
            stopUpdateResponse.setDescription("申请号：" + String.join("，", applyNoList) + "；申请成功！请至我的申请查看审批进度。");
            stopUpdateResponse.setResult(HttpStatus.OK.value());
            return stopUpdateResponse;
        } else if(Objects.equals(request.getApplyCategory(), StopTypeEnum.SMS.getType())){
            List<String> applyNoList = this.updateSmsStopDaysForContact(request, userModel, stopCollectionList);
            StopUpdateResponse stopUpdateResponse = new StopUpdateResponse();
            stopUpdateResponse.setDescription("申请号：" + String.join("，", applyNoList) + "；申请成功！请至我的申请查看审批进度。");
            stopUpdateResponse.setResult(HttpStatus.OK.value());
            return stopUpdateResponse;
        }else if (Objects.equals(request.getApplyCategory(), StopTypeEnum.CASE.getType())) {
            stopCollectionList.forEach(stopCollection -> {
                this.dealUpdateStopDaysForCase(request, userModel, stopCollection);
            });
        }
        return null;
    }

    /**
     * 案件停催天数编辑提交审核
     */
    private void dealUpdateStopDaysForCase(UpdateStopDaysRequest request, UserModel userModel, StopCollection stopCollectionDO){
        // 有无相同申请记录
        boolean exists = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(stopCollectionDO.getCaseInfo().getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_MODIFY, ApplyCategory.CASE_MEDIATE_MODIFY)));
        if (exists) {
            throw new CjjClientException(500, "存在相同的更新" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "到期日申请,客户号=" + stopCollectionDO.getCaseInfo().getCaseNumber());
        }
        // 有无解除停催申请记录
        boolean exists2 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(stopCollectionDO.getCaseInfo().getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_REMOVE, ApplyCategory.CASE_MEDIATE_REMOVE)));
        if (exists2) {
            throw new CjjClientException(500, "存在" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "解除申请,客户号=" + stopCollectionDO.getCaseInfo().getCaseNumber());
        }
        // 租户
        String tenantCode = userModel.getSelectTenantCode();
        // 提交审批单
        ApplyCategory applyCategory = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.CASE_MEDIATE_MODIFY : ApplyCategory.CASE_STOP_MODIFY;
        PauseCaseRequest pauseCaseRequest = new PauseCaseRequest();
        pauseCaseRequest.setCaseNumber(stopCollectionDO.getCaseInfo().getCaseNumber());
        pauseCaseRequest.setApplyCategory(applyCategory);
        pauseCaseRequest.setApplyDescription(request.getApplyReason());
        pauseCaseRequest.setRemark(request.getRemark());
        ApplyResponse applyResponse = caseApplyRecordService.createApproval(pauseCaseRequest, userModel);
        String applyNo = applyResponse.getApplyNo();
        // 记录停催流水记录
        StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.findByType(request.getApplyCategory()));
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_MODIFY);
        stopCollectionBO.setCaseInfo(stopCollectionDO.getCaseInfo());
        StopCollection stopCollectionCopy = new StopCollection();
        BeanUtils.copyProperties(stopCollectionDO,stopCollectionCopy);
        // 更新停催到期日,用于记录流水,但stop_collection停催管理主表不更新此字段,审批后才更新停催主表的停催到期日字段
        if (Objects.equals(request.getForever(), Boolean.TRUE)) {
            stopCollectionCopy.setStopEndDate(DateUtils.parseDateTime("2999-12-31 23:59:59", DateUtils.YMDHMS2));
        } else {
            DateTime dateTime = DateUtil.offsetDay(new Date(), request.getStopCollectionDays() - 1);
            stopCollectionCopy.setStopEndDate(LocalDateUtils.getEndTime(dateTime));
        }
        stopCollectionBO.setStopCollection(stopCollectionCopy);
        CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyReason(request.getApplyReason());
        casePauseActiveRequest.setRemark(request.getRemark());
        stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
        stopCollectionBO.setNeedApprove(true);
        stopCollectionBO.setApplyNo(applyNo);
        stopCollectionBO.setUserId(userModel.getUserId());
        stopCollectionBO.setUserName(userModel.getUserName());
        stopCollectionBO.setRealName(userModel.getRealName());
        stopCollectionBO.setSystem("ares");
        this.saveStopCollectionRecord(stopCollectionBO);
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
    }

    /**
     * 电话停催修改
     *
     * @param request            req
     * @param userModel          userModel
     * @param stopCollectionList stopCollectionList
     * @return List<String>
     */
    private List<String> updatePhoneStopDaysForContact(UpdateStopDaysRequest request,
                                                       UserModel userModel,
                                                       List<StopCollection> stopCollectionList) {
        // 租户Code
        String tenantCode = userModel.getSelectTenantCode();
        ApplyCategory applyCategory = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.PHONE_CASE_MEDIATE_MODIFY : ApplyCategory.PHONE_CASE_STOP_MODIFY;
        StopTypeEnum stopTypeEnum = StopTypeEnum.PHONE;
        StopActionEnum stopActionEnum = StopActionEnum.STOP_MODIFY;
        Map<String, List<StopCollection>> stopCollectionListMap =
                stopCollectionList.stream().collect(Collectors.groupingBy(stopCollection -> stopCollection.getCaseInfo().getCaseNumber()));
        List<String> applyNoList = new ArrayList<>();
        stopCollectionListMap.forEach((caseNumber, stopCollections) -> {
            Map<Long, StopCollection> stopCollectionContIdMap = stopCollections.stream()
                    .collect(Collectors.groupingBy(StopCollection::getContId, Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))));
            BooleanBuilder booleanBuilder = new BooleanBuilder(QPersonalContact.personalContact.id.in(stopCollectionContIdMap.keySet())).and(QPersonalContact.personalContact.contValue.isNotNull());
            Iterable<PersonalContact> personalContactsIterable = personalContactRepository.findAll(booleanBuilder);
            if (!personalContactsIterable.iterator().hasNext()) {
                logger.info("list is Empty,caseNumber:{}", caseNumber);
                return;
            }
            Map<String, List<PersonalContact>> personalContactListMap = IterableUtils.toList(personalContactsIterable).stream().collect(Collectors.groupingBy(PersonalContact::getContValue));
            personalContactListMap.forEach((contValue, personalContactList) -> {
                CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
                caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
                caseApplyRecordCommonRequest.setApplyDescription(request.getApplyReason());
                caseApplyRecordCommonRequest.setRemark(request.getRemark());
                caseApplyRecordCommonRequest.setCaseNumber(caseNumber);
                ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
                if (null == applyResponse || StringUtils.isEmpty(applyResponse.getApplyNo())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请失败！");
                }
                String applyNo = applyResponse.getApplyNo();
                personalContactList.forEach(personalContact -> {
                    Long contId = personalContact.getId();
                    boolean exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                            .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                            .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_REMOVE.getAction()))
                            .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                    if (exists) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在电话" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "解除申请，不能重复申请！");
                    }
                    exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                            .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                            .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_MODIFY.getAction()))
                            .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                    if (exists) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在电话" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "修改申请，不能重复申请！");
                    }
                    StopCollection stopCollection = stopCollectionContIdMap.get(contId);
                    StopCollection stopCollectionCopy = new StopCollection();
                    BeanUtils.copyProperties(stopCollection, stopCollectionCopy);
                    stopCollectionCopy.setStopEndDate(request.getStopEndDate());
                    StopCollectionBO stopCollectionBO = new StopCollectionBO();
                    stopCollectionBO.setStopTypeEnum(stopTypeEnum);
                    stopCollectionBO.setStopActionEnum(stopActionEnum);
                    stopCollectionBO.setPersonalContact(personalContactRepository.findById(stopCollection.getContId()).orElse(null));
                    stopCollectionBO.setCaseInfo(stopCollection.getCaseInfo());
                    stopCollectionBO.setStopCollection(stopCollectionCopy);
                    CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
                    casePauseActiveRequest.setApplyReason(request.getApplyReason());
                    casePauseActiveRequest.setRemark(request.getRemark());
                    stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
                    stopCollectionBO.setNeedApprove(true);
                    stopCollectionBO.setUserId(userModel.getUserId());
                    stopCollectionBO.setUserName(userModel.getUserName());
                    stopCollectionBO.setRealName(userModel.getRealName());
                    stopCollectionBO.setSystem("ares");
                    stopCollectionBO.setApplyNo(applyNo);
                    this.saveStopCollectionRecord(stopCollectionBO);
                });
                caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
                applyNoList.add(applyNo);
            });
        });
        return applyNoList;
    }

    /**
     * 短信停催修改
     *
     * @param request        req
     * @param userModel      userModel
     * @param stopCollectionList 停催
     * @return String
     */
    private List<String> updateSmsStopDaysForContact(UpdateStopDaysRequest request,
                                                     UserModel userModel,
                                                     List<StopCollection> stopCollectionList) {
        // 租户Code
        String tenantCode = userModel.getSelectTenantCode();
        ApplyCategory applyCategory = cn.caijiajia.collectionbase.enums.Tenant.isMediationTenant(tenantCode) ? ApplyCategory.SMS_CASE_MEDIATE_MODIFY : ApplyCategory.SMS_CASE_STOP_MODIFY;
        StopTypeEnum stopTypeEnum = StopTypeEnum.SMS;
        StopActionEnum stopActionEnum = StopActionEnum.STOP_MODIFY;
        Map<String, List<StopCollection>> stopCollectionListMap =
                stopCollectionList.stream().collect(Collectors.groupingBy(stopCollection -> stopCollection.getCaseInfo().getCaseNumber()));
        List<String> applyNoList = new ArrayList<>();
        stopCollectionListMap.forEach((caseNumber, stopCollections) -> {
            Map<Long, StopCollection> stopCollectionContIdMap = stopCollections.stream()
                    .collect(Collectors.groupingBy(StopCollection::getContId, Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))));
            BooleanBuilder booleanBuilder = new BooleanBuilder(QPersonalContact.personalContact.id.in(stopCollectionContIdMap.keySet())).and(QPersonalContact.personalContact.contValue.isNotNull());
            Iterable<PersonalContact> personalContactsIterable = personalContactRepository.findAll(booleanBuilder);
            if (!personalContactsIterable.iterator().hasNext()) {
                logger.info("list is Empty,caseNumber:{}", caseNumber);
                return;
            }
            Map<String, List<PersonalContact>> personalContactListMap = IterableUtils.toList(personalContactsIterable).stream().collect(Collectors.groupingBy(PersonalContact::getContValue));
            personalContactListMap.forEach((contValue, personalContactList) -> {
                CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
                caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
                caseApplyRecordCommonRequest.setApplyDescription(request.getApplyReason());
                caseApplyRecordCommonRequest.setRemark(request.getRemark());
                caseApplyRecordCommonRequest.setCaseNumber(caseNumber);
                ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
                if (null == applyResponse || StringUtils.isEmpty(applyResponse.getApplyNo())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请失败！");
                }
                String applyNo = applyResponse.getApplyNo();
                personalContactList.forEach(personalContact -> {
                    Long contId = personalContact.getId();
                    boolean exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                            .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                            .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_REMOVE.getAction()))
                            .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                    if (exists) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在短信" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "解除申请，不能重复申请！");
                    }
                    exists = stopCollectionRecordRepository.exists(QStopCollectionRecord.stopCollectionRecord.contId.eq(contId)
                            .and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(stopTypeEnum.getType()))
                            .and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_MODIFY.getAction()))
                            .and(QStopCollectionRecord.stopCollectionRecord.applyStatus.eq((StopApplyStatusEnum.APPLYING.getStatus()))));
                    if (exists) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "已存在短信" + StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) + "修改申请，不能重复申请！");
                    }
                    StopCollection stopCollection = stopCollectionContIdMap.get(contId);
                    StopCollection stopCollectionCopy = new StopCollection();
                    BeanUtils.copyProperties(stopCollection, stopCollectionCopy);
                    stopCollectionCopy.setStopEndDate(request.getStopEndDate());
                    StopCollectionBO stopCollectionBO = new StopCollectionBO();
                    stopCollectionBO.setStopTypeEnum(stopTypeEnum);
                    stopCollectionBO.setStopActionEnum(stopActionEnum);
                    stopCollectionBO.setPersonalContact(personalContactRepository.findById(stopCollection.getContId()).orElse(null));
                    stopCollectionBO.setCaseInfo(stopCollection.getCaseInfo());
                    stopCollectionBO.setStopCollection(stopCollectionCopy);
                    CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
                    casePauseActiveRequest.setApplyReason(request.getApplyReason());
                    casePauseActiveRequest.setRemark(request.getRemark());
                    stopCollectionBO.setCasePauseActiveRequest(casePauseActiveRequest);
                    stopCollectionBO.setNeedApprove(true);
                    stopCollectionBO.setUserId(userModel.getUserId());
                    stopCollectionBO.setUserName(userModel.getUserName());
                    stopCollectionBO.setRealName(userModel.getRealName());
                    stopCollectionBO.setSystem("ares");
                    stopCollectionBO.setApplyNo(applyNo);
                    this.saveStopCollectionRecord(stopCollectionBO);
                });
                caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
                applyNoList.add(applyNo);
            });
        });
        return applyNoList;
    }

    /**
     * 过期停催解除
     *
     * @param applyNo 审批号
     */
    public void overdueCaseStopRemove(String applyNo) {
        UserModel userModel = new UserModel();
        userModel.setUserId(0L);
        userModel.setUserName("system");
        userModel.setRealName("system");
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        this.dealCaseStopForApproved(caseApplyRecord, userModel, null, RemoveApplyStatusEnum.OVERDUE);
    }

    /**
     * 联系人停催校验，通过ids
     * @param req PersonalContactStopCheckReq
     * @return PersonalContactStopCheckResp
     */
    public PersonalContactStopCheckResp checkPersonalNumberPauseActive(PersonalContactStopCheckReq req) {
        log.info("CasePauseActiveService.checkPersonalNumberPauseActive start, req:{}", req);
        PersonalContactStopCheckResp resp = new PersonalContactStopCheckResp();
        resp.setCanStopPersonalContact(0);

        String stopType = req.getStopType();
        List<Long> allContIds = req.getAllContIds();
        List<Long> stopContIds = req.getStopContIds();
        //先判断停催类型
        if(StopTypeEnum.PHONE.getType().equals(stopType)){
            //停催号码必须在当前页的号码中
            List<Long> haveList = stopContIds.stream().filter(allContIds::contains).collect(Collectors.toList());
            if(stopContIds.size() != haveList.size()){
                log.warn("停催号码必须在当前页的号码中，请检查！ req:{}", req);
                return resp;
            }

            //查询当前要停催的联系人的id、客户号、号码、号码类型
            List<PersonalContact> personalContactList = personalContactRepository.findPersonalByIds(stopContIds);
            if(CollectionUtils.isEmpty(personalContactList)){
                log.warn("根据联系人id查询联系人为空，请检查！ req:{}", req);
                return resp;
            }
            Set<String> caseNumberList = personalContactList.stream().map(PersonalContact::getCaseNumber).collect(Collectors.toSet());
            if(CollectionUtils.isEmpty(caseNumberList) || caseNumberList.size() != 1){
                log.warn("要停催的案件号必须只有一个，否则不可停催！ req:{}", req);
                return resp;
            }
            String caseNumber = personalContactList.get(0).getCaseNumber();
            List<String> contactRelations = Lists.newArrayList("本人(注册号码)");
            //再根据personalContactList中的手机号再去查询联系人表，获取所有的号码类型，防止有"本人(注册号码)","银行卡预留手机号"跟其他的使用重复号码
            List<String> phoneNumberList = personalContactList.stream().map(PersonalContact::getContValue).collect(Collectors.toList());
            List<String> allContactRelations = personalContactRepository.findContactRelationsByPhoneAndCaseNumber(phoneNumberList, caseNumber);
            List<String> resList = allContactRelations.stream().filter(contactRelations::contains).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(resList)){
                log.info("要停催的联系人不是本人或银行卡预留手机号，可以直接停催。 req:{}", req);
                resp.setCanStopPersonalContact(1);
                return resp;
            }
            //查询当前案件下页面可见的联系人Id、号码类型为（本人(注册号码)、银行卡预留手机号）、未停催号码的联系人id、客户号、号码
            List<PersonalContact> allPersonalContactList = personalContactRepository.findPersonalByIdsAndContactRelationsAndNoPause(allContIds, contactRelations);
            if(CollectionUtils.isEmpty(allPersonalContactList)){
                log.warn("当前案件下页面查询联系人为空，请检查！ req:{}", req);
                return resp;
            }
            //再从查询结果里，移除当前要停催的所有号码
            List<String> pauseNumbers = personalContactList.stream().map(PersonalContact::getContValue).collect(Collectors.toList());
            allPersonalContactList.removeIf(personalContact -> pauseNumbers.contains(personalContact.getContValue()));
            if(CollectionUtils.isEmpty(allPersonalContactList)){
                log.warn("allPersonalContactList is remove all. req:{}", req);
                return resp;
            }
            resp.setCanStopPersonalContact(1);
            return resp;
        }
        return resp;
    }

    /**
     * 联系人停催校验，通过caseNumber
     * @param caseNumber 案件号
     * @param conValues 号码集合
     * @return boolean
     */
    public Boolean checkPersonalNumberPauseActive(String caseNumber, List<String> conValues){
        List<String> contactRelations = Lists.newArrayList("本人(注册号码)");
        List<PersonalContact> allPersonalContactList = personalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause(caseNumber, contactRelations);
        if(CollectionUtils.isEmpty(allPersonalContactList)){
            log.info("checkPersonalNumberPauseActive: caseNumber no have personalContact. caseNumber:{}", caseNumber);
            return false;
        }
        allPersonalContactList.removeIf(personalContact -> conValues.contains(personalContact.getContValue()));
        //判断时候还剩号码
        if(CollectionUtils.isEmpty(allPersonalContactList)){
            log.warn("checkPersonalNumberPauseActive:allPersonalContactList is remove all. caseNumber:{}", caseNumber);
            return false;
        }
        return true;
    }

    /**
     * 发送联系人号码停催消息
     *
     * @param caseNumber 客户号
     * @param contId     联系人Id
     */
    private void sendStopPhoneEvent(String caseNumber, Long contId) {
        // 发送停催消息
        CaseStopPhoneEvent event = CaseStopPhoneEvent.builder()
                .conId(contId)
                .caseNumber(caseNumber)
                .build();
        try {
            log.info("phoneStop.eventBus start.event:{}", event);
            asyncEventBus.post(event);
        } catch (Exception e) {
            log.error("phoneStop.eventBus is fail.event:{}", event, e);
        }
    }

    /**
     * 校验停催天数是否错误
     *
     * @param request req
     * @return CaseStopFeignResponse
     */
    public CaseStopFeignResponse isStopDaysError(CaseStopFeignRequest request) {
        String stopEndDateStr = request.getStopEndDate();
        // 停催天数
        Date stopEndDate = DateUtils.parseDateTime(stopEndDateStr, DateUtils.YMD2);
        int stopCollectionDays = DateUtils.daysBetween(new Date(), stopEndDate);
        // 获取停催原因对应的停催天数
        String applyReason = request.getApplyReason();
        ConstantConfigResponse constantConfigResponse = constantConfigService.tryGetStopUrgingReason(applyReason);
        if (constantConfigResponse == null) {
            return new CaseStopFeignResponse(202, "停催原因枚举值错误");
        }
        // 是否永久停催
        if (DateUtils.FOREVER_DAY.equals(stopEndDateStr)) {
            return null;
        }
        // 是否案件停催
        if (!StopTypeEnum.CASE.getType().equals(request.getStopType())) {
            return null;
        }
        // 常量值
        String allowStopCollectionDays = constantConfigResponse.getParamValue();
        // 是否配置了对应停催天数
        if (StringUtils.isEmpty(allowStopCollectionDays)) {
            return null;
        }
        // 校验停催原因 与 停催天数 符合
        boolean isError = stopCollectionDays > Integer.parseInt(allowStopCollectionDays);
        if (isError) {
            return new CaseStopFeignResponse(202, "停催天数修改内容不合规，请重新调整！");
        }
        return null;
    }

    /**
     * 校验停催天数是否错误
     *
     * @param forever            req
     * @param applyReason        req
     * @param stopCollectionDays req
     * @return boolean
     */
    public boolean isStopDaysError(Boolean forever, String applyReason, Integer stopCollectionDays) {
        // 是否永久停催
        if (Objects.equals(forever, Boolean.TRUE)) {
            return false;
        }
        // 获取停催原因对应的停催天数
        String allowStopCollectionDays = constantConfigService.tryGetStopUrgingReasonParamValue(applyReason);
        // 是否配置了对应停催天数
        if (StringUtils.isEmpty(allowStopCollectionDays)) {
            return false;
        }
        // 校验停催原因 与 停催天数 符合
        if (stopCollectionDays == null) {
            return true;
        }
        return stopCollectionDays > Integer.parseInt(allowStopCollectionDays);
    }
}
