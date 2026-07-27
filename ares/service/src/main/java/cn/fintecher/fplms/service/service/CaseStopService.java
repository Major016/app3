package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.AIStopCallRequest;
import cn.fintecher.fplms.common.model.request.CaseStopFeignRequest;
import cn.fintecher.fplms.common.model.request.CaseStopRemoveFeignRequest;
import cn.fintecher.fplms.common.model.request.PredictCallStrategyRunAgainReq;
import cn.fintecher.fplms.common.model.response.CaseStopFeignResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.bo.stop.StopCollectionBO;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.CaseStopRecordModel;
import cn.fintecher.fplms.service.model.event.CaseStopPhoneEvent;
import cn.fintecher.fplms.service.model.request.CasePauseActiveRequest;
import cn.fintecher.fplms.service.model.request.PorecastNotifyRequest;
import cn.fintecher.fplms.service.model.request.StopCollectionFeignRequest;
import cn.fintecher.fplms.service.model.response.CaseStopInfoResponse;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.producer.CaseStopProducer;
import cn.fintecher.fplms.service.model.response.StopCollectionFeignResponse;
import cn.fintecher.fplms.service.model.response.StopCollectionRecordFeignResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.eventbus.AsyncEventBus;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * The type Case stop service.
 *
 * @description: 数禾接口调用
 */
@Slf4j
@Service("caseStopService")
public class CaseStopService {
    private static final Logger logger = LoggerFactory.getLogger(CaseStopService.class);
    @Value("${shuhe.caseStop}")
    private String caseStop;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private ManualDayJobRepository manualDayJobRepository;

    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private CasePauseActiveService casePauseActiveService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private StopCollectionRepository stopCollectionRepository;

    @Autowired
    private StopCollectionRecordRepository stopCollectionRecordRepository;

    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Autowired
    private CollectionFeignClient collectionFeignClient;

    @Autowired
    private CaseStopProducer caseStopProducer;
    @Autowired
    private PlcCollectionLockRepository plcCollectionLockRepository;
    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;
    @Autowired
    private PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;
    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;

    /**
     * Case stop map.
     *
     * @param caseNumber the case number
     * @param contId     the cont id
     * @param type       the type
     * @return the map
     */
    /*
     * STOP_BY_CUST 客户停催
     * STOP_BY_PHONE 手机停催
     * STOP_BY_MANUAL 手工停催
     * STOP_BY_PROMISE PTP停催
     * */
    public Map<String, String> caseStop(List<String> caseNumber, List<Long> contId, String type) {
        HashMap<String, String> objectObjectHashMap = new HashMap<>();
        JSONArray objects = new JSONArray();
        if (null != caseNumber) {
            BooleanBuilder recombineBuilder = new BooleanBuilder();
            recombineBuilder.and(QCaseInfo.caseInfo.caseNumber.in(caseNumber));
            Iterable<CaseInfo> all = caseInfoRepository.findAll(recombineBuilder);
            List<CaseInfo> caseInfos = IterableUtils.toList(all);
            caseInfos.forEach(e -> {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("uid", e.getUid());
                jsonObject.put("type", type);
                objects.add(jsonObject);
            });
        }
        if (null != contId) {
            BooleanBuilder recombineBuilder = new BooleanBuilder();
            recombineBuilder.and(QPersonalContact.personalContact.id.in(contId));
            Iterable<PersonalContact> all = personalContactRepository.findAll(recombineBuilder);
            List<PersonalContact> personalContactList = IterableUtils.toList(all);
            personalContactList.forEach(e -> {
                CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(e.getCaseNumber());
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("uid", byCaseNumber.getUid());
                jsonObject.put("name", e.getContName());
                jsonObject.put("contId", e.getId());
                jsonObject.put("phone", e.getContValue());
                jsonObject.put("type", type);
                objects.add(jsonObject);
            });
        }
        logger.info("数禾停催接口调用开始：{}", objects);
        logger.info("数禾停催接口url：{}", caseStop);
        String s = HttpUtil.doPostJson(caseStop, objects.toJSONString());
        logger.info("数禾停催接口返回结果：{}", s);
        try {
            if (!"".equals(s)) {
                JSONObject jsonObject = JSON.parseObject(s);
                if ("false".equals(jsonObject.get("success"))) {
                    objectObjectHashMap.put("result", jsonObject.get("code").toString());
                    objectObjectHashMap.put("description", jsonObject.get("msg").toString());
                } else {
                    objectObjectHashMap.put("result", jsonObject.get("code").toString());
                    objectObjectHashMap.put("description", "成功！");
                }
            } else {
                objectObjectHashMap.put("result", "203");
                objectObjectHashMap.put("description", "停催接口未响应！");
            }
            return objectObjectHashMap;
        } catch (Exception e) {
            logger.error("数禾接口返回异常");
        }
        return null;
    }


    /**
     * Predict call stop.
     *
     * @param caseNumber the case number
     * @param contId     the cont id
     * @param phoneCode  the phone code
     */
    public void predictCallStop(String caseNumber, Long contId, String phoneCode) {
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        if (Objects.isNull(caseInfo)) {
            return;
        }
        String stopType = collectionCoreFeignClient.getStopType(caseInfo.getRuleCode(), phoneCode);
        if (StringUtils.isBlank(stopType)) {
            return;
        }
        List<String> caseNumbers = StopType.STOP_PHONE.name().equals(stopType) ? null : Lists.newArrayList(caseNumber);
        List<Long> contIds = StopType.STOP_CUSTOMER.name().equals(stopType) ? null : Lists.newArrayList(contId);
        caseStop(caseNumbers, contIds, StopType.STOP_PHONE.name().equals(stopType) ? "STOP_BY_PHONE" : "STOP_BY_CUST");
    }

    /**
     * Extrapush list.
     *
     * @param userModel the user model
     */
    public void extrapushList(UserModel userModel) {
        String newBatchNo;
        Date currentDay = DateUtils.currentDay();
        Iterable<ManualDayJobLog> all = manualDayJobRepository.findAll(
                QManualDayJobLog.manualDayJobLog.operatorType.eq(OperatorType.FORECAST_PUSH_CODE).
                        and(QManualDayJobLog.manualDayJobLog.createdAt.gt(currentDay)),
                new Sort(Sort.Direction.DESC, "id"));
        if (!IterableUtils.isEmpty(all)) {
            List<ManualDayJobLog> manualDayJobLogs = IterableUtils.toList(all);
            ManualDayJobLog manualDayJobLog = manualDayJobLogs.get(0);
            if (StringUtils.equals(manualDayJobLog.getJobStatus().toString(), TaskStatus.RUNNING.name())) {
                manualDayJobLog.setJobStatus(TaskStatus.FAILURE);
                manualDayJobRepository.save(manualDayJobLog);
            }
            Long batchNo = Long.valueOf(manualDayJobLog.getJobLog().substring(0, 11)) + 1;
            newBatchNo = batchNo.toString();
        } else {
            newBatchNo = DateUtils.convert2Str(currentDay, "yyyyMMdd") + "002";
        }
        PredictCallStrategyRunAgainReq predictCallStrategyRunAgainReq = new PredictCallStrategyRunAgainReq();
        predictCallStrategyRunAgainReq.setNewBatchNo(newBatchNo);
        collectionCoreFeignClient.runAgainPredictCallStrategy(predictCallStrategyRunAgainReq);
        //新建日批记录表
        Date date = new Date();
        ManualDayJobLog manualDayJobLog = new ManualDayJobLog();
        manualDayJobLog.setOperatorRealName(userModel.getRealName());
        manualDayJobLog.setOperatorTime(date);
        manualDayJobLog.setJobStatus(TaskStatus.RUNNING);
        manualDayJobLog.setCreatedAt(date);
        manualDayJobLog.setUpdatedAt(date);
        manualDayJobLog.setOperatorType(OperatorType.FORECAST_PUSH_CODE);
        manualDayJobLog.setJobLog(newBatchNo);
        manualDayJobRepository.save(manualDayJobLog);
    }

    /**
     * Extrapush notify map.
     *
     * @param porecastNotifyRequest the porecast notify request
     * @return the map
     */
    public Map<String, String> extrapushNotify(PorecastNotifyRequest porecastNotifyRequest) {
        Optional<ManualDayJobLog> byId = manualDayJobRepository.findById(Long.parseLong(porecastNotifyRequest.getId()));
        if (byId.isPresent()) {
            ManualDayJobLog manualDayJobLog = byId.get();
            manualDayJobLog.setJobStatus(porecastNotifyRequest.getStatus().equals("true") ? TaskStatus.SUCCESS : TaskStatus.FAILURE);
            manualDayJobLog.setUpdatedAt(new Date());
            manualDayJobLog.setJobLog(porecastNotifyRequest.getResult());
            manualDayJobRepository.save(manualDayJobLog);
        }
        HashMap<String, String> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put("result", "200");
        objectObjectHashMap.put("description", "成功");
        return objectObjectHashMap;
    }

    /**
     * 查询停催信息
     *
     * @param uid    the uid
     * @param mobile the mobile
     * @param type   the type
     * @return common result
     */
    public CommonResult queryStopCaseStatus(String uid, String mobile, String type) {
        String msg = "空";
        if (StringUtils.equalsIgnoreCase(type, StopCollectionCategory.CASE.name())) {
            //案件停催查询case_info
            Date stopCaseByUid = caseInfoRepository.findStopCaseByUid(uid);
            if (stopCaseByUid != null) {
                msg = stopCaseByUid.toString();
            }
        } else if (StringUtils.equalsIgnoreCase(type, StopCollectionCategory.PHONE.name())) {
            //根据案件和手机号查询停催信息
            PersonalContact phoneStopCaseByInfo = personalContactRepository.findPhoneStopCaseByInfo(uid, mobile);
            if (phoneStopCaseByInfo != null && phoneStopCaseByInfo.getPausePhoneDueDate() != null) {
                msg = phoneStopCaseByInfo.getPausePhoneDueDate().toString();
            }
        } else if (StringUtils.equalsIgnoreCase(type, StopCollectionCategory.SMS.name())) {
            PersonalContact smsStopCaseByInfo = personalContactRepository.findSMSStopCaseByInfo(uid, mobile);
            if (smsStopCaseByInfo != null && smsStopCaseByInfo.getPauseSmsDueDate() != null) {
                msg = smsStopCaseByInfo.getPauseSmsDueDate().toString();
            }
        }
        return new CommonResult(true, 200, msg);

    }

    /**
     * Case stop for feign case stop feign response.
     *
     * @param request the request
     * @return the case stop feign response
     */
    @Transactional(rollbackFor = Exception.class)
    public CaseStopFeignResponse caseStopForFeign(CaseStopFeignRequest request) {
        CaseStopFeignResponse response = new CaseStopFeignResponse();
        CaseInfo caseInfo;
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            caseInfo = caseInfoService.findCaseInfo(request.getCaseNumber());
        } else if (StringUtils.isNotBlank(request.getUid())) {
            caseInfo = caseInfoService.findCaseInfoByUid(request.getUid());
        } else {
            caseInfo = null;
        }
        if (Objects.equals(StopTypeEnum.SMS.getType(), request.getStopType()) ||
                Objects.equals(StopTypeEnum.PHONE.getType(), request.getStopType())) {
            return this.dealContactStop(caseInfo, request);
        } else if (Objects.equals(StopTypeEnum.CASE.getType(), request.getStopType())) {
            if (Objects.isNull(caseInfo)) {
                response.setCode(204);
                response.setMessage("案件号不存在");
                return response;
            }
            return this.dealCaseStop(caseInfo, request);
        } else {
            response.setCode(206);
            response.setMessage("不支持的停催类型");
            return response;
        }
    }

    private CaseStopFeignResponse dealCaseStop(CaseInfo caseInfo, CaseStopFeignRequest request) {
        if (Objects.equals(caseInfo.getStopCollectionStatus(), "YES")) {
            return new CaseStopFeignResponse(208, "客户已经停催");
        }
        PlcCollectionLock plcCollectionLock = plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(caseInfo.getCaseNumber(), CollectionLockStatus.LOCK.getCode());
        Date now = new Date();
        if(Objects.nonNull(plcCollectionLock)
                && Objects.nonNull(plcCollectionLock.getExpireDate())
                && now.before(plcCollectionLock.getExpireDate())){
            return new CaseStopFeignResponse(208, "客户已经停催!");
        }
        // 是否有停催待审批、修改停催待审批、解除停催待审批(可以优化，一次查出3条)
        boolean exists = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(caseInfo.getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_MODIFY, ApplyCategory.CASE_MEDIATE_MODIFY)));
        if (exists) {
            throw new CjjClientException(400, "该案件存在更新停催到期日申请,客户号=" + caseInfo.getCaseNumber() + "无法进行停催");
        }
        boolean exists2 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(caseInfo.getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_REMOVE, ApplyCategory.CASE_MEDIATE_REMOVE)));
        if (exists2) {
            throw new CjjClientException(400, "存在停催解除申请,客户号=" + caseInfo.getCaseNumber() + "无法进行停催");
        }

        boolean exists3 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(caseInfo.getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP, ApplyCategory.CASE_MEDIATE)));
        if (exists3) {
            throw new CjjClientException(400, "存在停催申请,客户号=" + caseInfo.getCaseNumber() + "无法进行停催");
        }

        if (StringUtils.isBlank(request.getBizNo())) {
            request.setBizNo(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + "_" + caseInfo.getCaseNumber() + "_" + ShortUUID.generateShortUuid());
        }
        // 更新case_info表停催字段
        this.updateCaseInfoByStop(caseInfo, request);
        // 主催和协催案件流转并发送消息提醒
//        this.dealTurnRecord(caseInfo);
        // 清空案件分配表催收员信息字段
//        this.clearCollector(caseInfo);
        // 记录停催管理表记录
        StopCollection stopCollection = this.saveStopCollection(caseInfo, request);
        //删除水平越权权限
//        horizontalUltraViresAuth.updateCaseAuth(caseInfo.getCaseNumber());
        caseStopProducer.sendMsg(CaseStopMsg.builder().caseNumber(caseInfo.getCaseNumber()).build());
        //停催AI
        aiStopCase(caseInfo.getCaseNumber());
        // 组装返回参数
        CaseStopFeignResponse caseStopFeignResponse = new CaseStopFeignResponse();
        caseStopFeignResponse.setCode(200);
        caseStopFeignResponse.setMessage("成功");
        CaseStopFeignResponse.CaseStopDetailFeignData data = new CaseStopFeignResponse.CaseStopDetailFeignData();
        data.setCaseNumber(caseInfo.getCaseNumber());
        data.setBizNo(request.getBizNo());
        data.setStopCollectionId(stopCollection.getId());
        caseStopFeignResponse.setData(Collections.singletonList(data));

        CaseStopPhoneEvent event = null;
        try {
            event = CaseStopPhoneEvent.builder().caseNumber(caseInfo.getCaseNumber()).build();
            log.info("dealCaseStop.eventBus start.event:{}", event);
            asyncEventBus.post(event);
        } catch (Exception e) {
            log.warn("eventBus is fail.event:{}", event, e);
        }
        return caseStopFeignResponse;
    }

    private CaseStopFeignResponse dealContactStop(CaseInfo requestCaseInfo, CaseStopFeignRequest request) {
        List<PersonalContact> personalContactList = new ArrayList<>();
        if (Objects.nonNull(request.getContId())) {
            Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(request.getContId());
            PersonalContact personalContact = personalContactOptional.orElse(null);
            if (Objects.nonNull(personalContact)) {
                // 要把客户下同一个号码的都停催
                List<PersonalContact> contactListByCaseNumber = personalContactRepository.findByCaseNumber(personalContact.getCaseNumber());
                contactListByCaseNumber.removeIf(contact -> {
                    // 剔除号码不相等的
                    return !Objects.equals(contact.getContValue(), personalContact.getContValue());
                });
                personalContactList.addAll(contactListByCaseNumber);
            } else {
                personalContactList.add(null);
            }
        } else if (StringUtils.isNotBlank(request.getContValue())) {
            if (Objects.nonNull(requestCaseInfo)) {
                List<PersonalContact> contactListByCaseNumber = personalContactRepository.findByCaseNumber(requestCaseInfo.getCaseNumber());
                contactListByCaseNumber.removeIf(contact -> {
                    // 剔除号码不相等的
                    return !Objects.equals(contact.getContValue(), request.getContValue());
                });
                personalContactList.addAll(contactListByCaseNumber);
            } else {
                // 如果caseInfo为null，代表上游只传了一个号码,找出所有这个号码的记录
                personalContactList.addAll(personalContactRepository.findByContValue(request.getContValue()));
            }
        } else {
            personalContactList.add(null);
        }
        List<PersonalContact> stopContactList = personalContactList.stream().filter(Objects::nonNull)
                // 已经停催的联系人不处理
                .filter(contact -> {
                    if (Objects.equals(request.getStopType(), StopTypeEnum.PHONE.getType())) {
                        return !Objects.equals(contact.getPausePhone(), CommonFlag.YES);
                    } else if (Objects.equals(request.getStopType(), StopTypeEnum.SMS.getType())) {
                        return !Objects.equals(contact.getPauseSms(), CommonFlag.YES);
                    }
                    return false;
                }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stopContactList)) {
            return new CaseStopFeignResponse(207, "处于未停催状态案件或联系人不存在");
        }
        // 执行停催
        // 电话停催
        if (Objects.equals(request.getStopType(), StopTypeEnum.PHONE.getType())) {
            List<Long> contIdList = new ArrayList<>();
            //新增电话停催校验，过滤
            AtomicBoolean flag = new AtomicBoolean(false);
            Map<String, List<PersonalContact>> caseNumberMap = stopContactList.stream().collect(Collectors.groupingBy(PersonalContact::getCaseNumber));
            caseNumberMap.forEach((caseNumber, newDataList) -> {
                List<String> conValueList = newDataList.stream().map(PersonalContact::getContValue).collect(Collectors.toList());
                Boolean res = casePauseActiveService.checkPersonalNumberPauseActive(caseNumber, conValueList);
                flag.set(res);
            });

            if(!flag.get()){
                return new CaseStopFeignResponse(10010003, "当前停催号码包含了客户本人可催收的最后一个号码");
            }
            List<CaseStopFeignResponse.CaseStopDetailFeignData> dataList = stopContactList.stream().map(contact -> {
                contIdList.add(contact.getId());
                CaseInfo caseInfo = caseInfoService.findCaseInfo(contact.getCaseNumber());
                if (StringUtils.isBlank(request.getBizNo())) {
                    request.setBizNo(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + "_" + caseInfo.getCaseNumber() + "_" + ShortUUID.generateShortUuid());
                }
                StopCollection stopCollection = this.saveStopCollectionForContact(contact, request, caseInfo);
                //新逻辑，停催成功后，给eventBus发送消息，单独trycatch不影响主流程
                CaseStopPhoneEvent event = null;
                try {
                    event = CaseStopPhoneEvent.builder().conId(contact.getId()).caseNumber(caseInfo.getCaseNumber()).build();
                    log.info("dealContactStop.eventBus start.event:{}", event);
                    asyncEventBus.post(event);
                } catch (Exception e) {
                    log.warn("eventBus is fail.event:{}", event, e);
                }

                log.info("caseNumber={},contId={}进行电话停催,来源系统={},stopCollectionId={}", caseInfo.getCaseNumber(), contact.getId(), request.getFromSystem(), stopCollection.getId());
                CaseStopFeignResponse.CaseStopDetailFeignData caseStopDetailFeignData = new CaseStopFeignResponse.CaseStopDetailFeignData();
                caseStopDetailFeignData.setCaseNumber(caseInfo.getCaseNumber());
                caseStopDetailFeignData.setContId(contact.getId());
                caseStopDetailFeignData.setContValue(contact.getContValue());
                caseStopDetailFeignData.setStopCollectionId(stopCollection.getId());
                caseStopDetailFeignData.setBizNo(request.getBizNo());
                return caseStopDetailFeignData;
            }).collect(Collectors.toList());
            // 亿迅电话活动也要停催
            Map<String, String> result = this.caseStop(null, contIdList, "STOP_BY_PHONE");
            log.info("联系人id:{}电话停催亿迅结果:{}", contIdList, result);
            CaseStopFeignResponse response = new CaseStopFeignResponse();
            response.setCode(200);
            response.setMessage("成功");
            response.setData(dataList);
            return response;
        }
        // 除了电话就只剩下sms
        else {
            List<CaseStopFeignResponse.CaseStopDetailFeignData> dataList = stopContactList.stream().map(contact -> {
                CaseInfo caseInfo = caseInfoService.findCaseInfo(contact.getCaseNumber());
                if (StringUtils.isBlank(request.getBizNo())) {
                    request.setBizNo(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + "_" + caseInfo.getCaseNumber() + "_" + ShortUUID.generateShortUuid());
                }
                StopCollection stopCollection = this.saveStopCollectionForContact(contact, request, caseInfo);
                log.info("caseNumber={},contId={}进行短信停催,来源系统={},stopCollectionId={}", caseInfo.getCaseNumber(), contact.getId(), request.getFromSystem(), stopCollection.getId());
                CaseStopFeignResponse.CaseStopDetailFeignData caseStopDetailFeignData = new CaseStopFeignResponse.CaseStopDetailFeignData();
                caseStopDetailFeignData.setCaseNumber(caseInfo.getCaseNumber());
                caseStopDetailFeignData.setContId(contact.getId());
                caseStopDetailFeignData.setContValue(contact.getContValue());
                caseStopDetailFeignData.setStopCollectionId(stopCollection.getId());
                caseStopDetailFeignData.setBizNo(request.getBizNo());
                return caseStopDetailFeignData;
            }).collect(Collectors.toList());
            CaseStopFeignResponse response = new CaseStopFeignResponse();
            response.setCode(200);
            response.setMessage("成功");
            response.setData(dataList);
            return response;
        }
    }

    private StopCollection saveStopCollectionForContact(PersonalContact contact, CaseStopFeignRequest request, CaseInfo caseInfo) {
        Date stopEndDate = DateUtils.parseDateTime(request.getStopEndDate(), DateUtils.YMD2);
        if (Objects.equals(request.getStopType(), StopTypeEnum.PHONE.getType())) {
            contact.setPausePhone(CommonFlag.YES);
            contact.setPausePhoneDate(new Date());
            contact.setPausePhoneDueDate(stopEndDate);

        } else if (Objects.equals(request.getStopType(), StopTypeEnum.SMS.getType())) {
            contact.setPauseSms(CommonFlag.YES);
            contact.setPauseSmsDate(new Date());
            contact.setPauseSmsDueDate(stopEndDate);
        }
        contact.setUpdatedAt(new Date());
        personalContactRepository.save(contact);
        // 保存停催管理表
        CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setStopExpireDate(stopEndDate);
        casePauseActiveRequest.setApplyReason(request.getApplyReason());
        casePauseActiveRequest.setRemark(request.getRemark());
        StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.findByType(request.getStopType()));
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        stopCollectionBO.setPersonalContact(contact);
        stopCollectionBO.setCaseInfo(caseInfo);
        stopCollectionBO.setUserId(null);
        stopCollectionBO.setUserName(request.getApplyUserName());
        stopCollectionBO.setRealName(request.getApplyRealName());
        stopCollectionBO.setNeedApprove(false);
        stopCollectionBO.setApplyNo(request.getApplyNo());
        stopCollectionBO.setSystem(request.getFromSystem());
        stopCollectionBO.setBizNo(request.getBizNo());
        return casePauseActiveService.saveStopCollectionForContactStop(casePauseActiveRequest, stopCollectionBO);
    }


    private void updateCaseInfoByStop(CaseInfo caseInfo, CaseStopFeignRequest request) {
        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setStopExpireDate(DateUtils.parseDateTime(request.getStopEndDate(), DateUtils.YMD2));
        caseInfo.setUpdatedAt(new Date());
        caseInfoRepository.save(caseInfo);
    }

    private void dealTurnRecord(CaseInfo caseInfo) {
        UserModel userModel = new UserModel();
        userModel.setUserId(Constants.SYSTEM_ID);
        userModel.setRealName(Constants.SYSTEM_STR);
        //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
        PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, userModel, TurnType.CASE_STOP);
        if (plcAiCaseTurnRecord != null) {
            plcAiCaseTurnRecordRepository.save(plcAiCaseTurnRecord);
        }
        Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(
                QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        if (!optional.isPresent()) {
            return;
        }
        Date now = new Date();
        CaseInfoRecord caseInfoRecord = optional.get();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.CASE_STOP);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        //流转属性
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        // 主催
        if (Objects.nonNull(caseInfoRecord.getCurrentCollectorId())) {
            caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
            caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
            //委外取委外到期日
            caseTurnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER) ?
                    caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate());
            caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
            CaseTurnRecord majorTurnRecord = new CaseTurnRecord();
            BeanUtils.copyProperties(caseTurnRecord, majorTurnRecord);
            caseTurnRecordRepository.save(majorTurnRecord);
            /*if (caseInfoRecord.getCurrentCollectorId() != 0L && caseInfoRecord.getCurrentCollectorId() != 1L) {
                msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                MsgNotice majorMsg = new MsgNotice();
                BeanUtils.copyProperties(caseTurnRecord, majorMsg);
                msgNoticeRepository.save(majorMsg);
                // 数字小红点消息
                msgNoticeService.sendMessageToWeb(msgNotice.getUserId(), MessageType.TASK_NOTICE, MsgNoticeType.TASK);
                // 消息浮窗
                WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage<>();
                webSocketMessage.setMessageType(MessageType.TASK_NOTICE);
                webSocketMessage.setData(Collections.singletonList(msgNotice));
                msgNoticeService.sendMessage(msgNotice.getUserId(), webSocketMessage);
            }*/

        }
        // 协催
        if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
            caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
            CaseTurnRecord assistTurnRecord = new CaseTurnRecord();
            caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
            BeanUtils.copyProperties(caseTurnRecord, assistTurnRecord);
            caseTurnRecordRepository.save(assistTurnRecord);
            /*if (caseInfoRecord.getAssistCollectorId() != 0L && caseInfoRecord.getAssistCollectorId() != 1L) {
                msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
                MsgNotice assistMsg = new MsgNotice();
                BeanUtils.copyProperties(caseTurnRecord, assistMsg);
                msgNoticeRepository.save(assistMsg);
                // 数字小红点消息
                msgNoticeService.sendMessageToWeb(msgNotice.getUserId(), MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);
                // 消息浮窗
                WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage<>();
                webSocketMessage.setMessageType(MessageType.BUSINESS_NOTICE);
                webSocketMessage.setData(Collections.singletonList(msgNotice));
                msgNoticeService.sendMessage(msgNotice.getUserId(), webSocketMessage);
            }*/
        }

    }

    private void clearCollector(CaseInfo caseInfo) {
        Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(
                QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber()));
        if (!optional.isPresent()) {
            return;
        }
        CaseInfoRecord caseInfoRecord = optional.get();
        caseInfoRecord.setUpdatedAt(new Date());
        caseInfoRecord.setCurrentCollectorId(null);
        caseInfoRecord.setCurrentCollectorRealName(null);
        caseInfoRecord.setCurrentCollectorCode(null);
        //清空协催信息
        caseInfoRecord.setAssistCollectorId(null);
        caseInfoRecord.setAssistCollectorRealName(null);
        caseInfoRecord.setAssistDeptCode(null);
        caseInfoRecord.setAssistDeptId(null);
        caseInfoRecord.setAssistCaseExpireDate(null);
        //电催的需要清空机构
        if (caseInfo.getRuleCategory() == RuleCategory.TEL) {
            caseInfoRecord.setDeptId(null);
            caseInfoRecord.setCaseExpireDate(null);
        }
        //委外清空协催信息
        if(caseInfo.getRuleCategory()==RuleCategory.OUTER){
            caseInfoRecord.setAssistDeptName(null);
        }
        caseInfoRecordRepository.save(caseInfoRecord);
    }

    private StopCollection saveStopCollection(CaseInfo caseInfo, CaseStopFeignRequest request) {
        Date now = new Date();
        Date stopEndDate = DateUtils.parseDateTime(request.getStopEndDate(), DateUtils.YMD2);
        StopCollection stopCollection = new StopCollection();
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(now);
        stopCollection.setStopEndDate(stopEndDate);
        stopCollection.setApplyUserName(request.getApplyUserName());
        stopCollection.setApplyRealName(request.getApplyRealName());
        stopCollection.setApplyFromSystem(request.getFromSystem());
        stopCollection.setStopReason(request.getApplyReason());
        stopCollection.setStopRemark(request.getRemark());
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(now);
        stopCollection.setUpdatedAt(now);
        StopCollection result = stopCollectionRepository.save(stopCollection);
        StopCollectionRecord record = new StopCollectionRecord();
        record.setBizNo(request.getBizNo());
        record.setCaseNumber(caseInfo.getCaseNumber());
        record.setStopCollectionId(result.getId());
        record.setStopType(StopTypeEnum.CASE.getType());
        record.setStopAction(StopActionEnum.STOP.getAction());
        record.setStopBizDate(now);
        record.setStopEndDate(stopEndDate);
        record.setApplyNo(request.getApplyNo());
        record.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        record.setApplyTime(now);
        record.setApplyUserId(null);
        record.setApplyUserName(request.getApplyUserName());
        record.setApplyRealName(request.getApplyRealName());
        record.setFromSystem(request.getFromSystem());
        record.setReason(request.getApplyReason());
        record.setRemark(request.getRemark());
        record.setApproveUserId(null);
        record.setApproveUserName(request.getApproveUserName());
        record.setApproveRealName(request.getApproveRealName());
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        stopCollectionRecordRepository.save(record);
        return result;
    }

    /**
     * Case stop remove for feign case stop feign response.
     *
     * @param request the request
     * @return the case stop feign response
     */
    @Transactional(rollbackFor = Exception.class)
    public CaseStopFeignResponse caseStopRemoveForFeign(CaseStopRemoveFeignRequest request) {
        List<StopCollection> stopCollectionList = new ArrayList<>();
        if (Objects.equals(request.getStopType(), StopTypeEnum.CASE.getType())) {
            BooleanBuilder query = new BooleanBuilder();
            query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
            query.and(QStopCollection.stopCollection.stopType.eq(StopTypeEnum.CASE.getType()));
            if (StringUtils.isNotBlank(request.getCaseNumber())) {
                query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(request.getCaseNumber()));
            } else if (StringUtils.isNotBlank(request.getUid())) {
                query.and(QStopCollection.stopCollection.caseInfo.uid.eq(request.getUid()));
            } else {
                return new CaseStopFeignResponse(203, "案件解除停催时必须传入caseNumber或uid");
            }
            Iterable<StopCollection> iterable = stopCollectionRepository.findAll(query);
            stopCollectionList.addAll(IterableUtils.toList(iterable));
        } else if (Objects.equals(request.getStopType(), StopTypeEnum.PHONE.getType()) || Objects.equals(request.getStopType(), StopTypeEnum.SMS.getType())) {
            BooleanBuilder query = new BooleanBuilder();
            query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
            query.and(QStopCollection.stopCollection.stopType.eq(request.getStopType()));
            if (Objects.nonNull(request.getContId())) {
                query.and(QStopCollection.stopCollection.contId.eq(request.getContId()));
            } else if (StringUtils.isNotBlank(request.getContValue())) {
                query.and(QStopCollection.stopCollection.contValue.eq(request.getContValue()));
            } else {
                return new CaseStopFeignResponse(203, "电话或短信解除停催时必须传入手机号或联系人id");
            }
            Iterable<StopCollection> iterable = stopCollectionRepository.findAll(query);
            stopCollectionList.addAll(IterableUtils.toList(iterable));
        } else {
            return new CaseStopFeignResponse(203, "不支持的停催类型");
        }

        // 执行停催
        if (CollectionUtils.isEmpty(stopCollectionList)) {
            return new CaseStopFeignResponse(203, "找不到停催中的记录");
        }
        for (StopCollection stopCollection : stopCollectionList) {
            // 校验是否处于停催中
            if (!Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.STOPPING.getStatus())) {
                continue;
            }
            StopTypeEnum stopTypeEnum = StopTypeEnum.findByType(request.getStopType());
            if (Objects.equals(stopTypeEnum, StopTypeEnum.SMS) || Objects.equals(stopTypeEnum, StopTypeEnum.PHONE)) {
                this.dealContactRemove(request, stopCollection);
            } else if (Objects.equals(stopTypeEnum, StopTypeEnum.CASE)) {
                this.dealCaseRemove(request, stopCollection);
            } else {
                // do nothing

            }
        }
        return new CaseStopFeignResponse(200, "成功");

    }

    private void dealContactRemove(CaseStopRemoveFeignRequest request, StopCollection stopCollection) {
        // 更新联系人表状态
        Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(stopCollection.getContId());
        if (!personalContactOptional.isPresent()) {
            return;
        }
        PersonalContact personalContact = personalContactOptional.get();
        if (Objects.equals(stopCollection.getStopType(), StopTypeEnum.PHONE.getType())) {
            personalContact.setPausePhone(CommonFlag.NO);
            personalContact.setPausePhoneDate(null);
            personalContact.setPausePhoneDueDate(null);
        } else {
            personalContact.setPauseSms(CommonFlag.NO);
            personalContact.setPauseSmsDate(null);
            personalContact.setPauseSmsDueDate(null);
        }
        personalContact.setUpdatedAt(new Date());
        personalContactRepository.save(personalContact);
        // 记录停催管理表
        StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.findByType(stopCollection.getStopType()));
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP_REMOVE);
        stopCollectionBO.setPersonalContact(personalContact);
        stopCollectionBO.setCaseInfo(stopCollection.getCaseInfo());
        stopCollectionBO.setBizNo(request.getBizNo());
        stopCollectionBO.setApplyNo(request.getApplyNo());
        stopCollectionBO.setUserId(null);
        stopCollectionBO.setUserName(request.getApplyUserName());
        stopCollectionBO.setRealName(request.getApplyRealName());
        stopCollectionBO.setSystem(request.getFromSystem());
        stopCollectionBO.setNeedApprove(false);
        CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyReason(request.getReason());
        casePauseActiveRequest.setRemark(request.getRemark());
        casePauseActiveService.saveStopCollectionForContactRemove(casePauseActiveRequest, stopCollectionBO);
    }

    private void dealCaseRemove(CaseStopRemoveFeignRequest request, StopCollection stopCollection) {

        // 是否有停催待审批、修改停催待审批、解除停催待审批(可以优化，一次查出3条)
        boolean exists = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(stopCollection.getCaseInfo().getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_MODIFY, ApplyCategory.CASE_MEDIATE_MODIFY)));
        if (exists) {
            throw new CjjClientException(400, "该案件存在更新停催到期日申请,客户号=" + stopCollection.getCaseInfo().getCaseNumber() + "无法解除停催");
        }
        boolean exists2 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(stopCollection.getCaseInfo().getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP_REMOVE, ApplyCategory.CASE_MEDIATE_REMOVE)));
        if (exists2) {
            throw new CjjClientException(400, "该案件存在停催解除申请,客户号=" + stopCollection.getCaseInfo().getCaseNumber() + "无法解除停催");
        }

        boolean exists3 = caseApplyRecordRepository.exists(QCaseApplyRecord.caseApplyRecord.caseNumber.eq(stopCollection.getCaseInfo().getCaseNumber())
                .and(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING))
                .and(QCaseApplyRecord.caseApplyRecord.applyCategory.in(ApplyCategory.CASE_STOP, ApplyCategory.CASE_MEDIATE)));
        if (exists3) {
            throw new CjjClientException(400, "该案件存在停催申请,客户号=" + stopCollection.getCaseInfo().getCaseNumber() + "无法解除停催");
        }

        CaseInfo caseInfo = stopCollection.getCaseInfo();
        Date now = new Date();
        caseInfo.setStopCollectionStatus("NO");
        caseInfo.setStopExpireDate(null);
        caseInfoRepository.save(caseInfo);
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
        stopCollection.setRemoveTime(now);
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        stopCollection.setRemoveUserName(request.getApplyUserName());
        stopCollection.setRemoveRealName(request.getApplyRealName());
        stopCollection.setRemoveFromSystem(request.getFromSystem());
        stopCollection.setRemoveReason(request.getReason());
        stopCollection.setRemoveRemark(request.getRemark());
        stopCollection.setUpdatedAt(now);
        stopCollectionRepository.save(stopCollection);
        String bizNo = request.getBizNo();
        if (StringUtils.isBlank(bizNo)) {
            bizNo = DateUtils.convert2Str(now, DateUtils.YMDHMS) + "_" + caseInfo.getCaseNumber() + "_" + ShortUUID.generateShortUuid();
        }
        StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo(bizNo);
        stopCollectionRecord.setCaseNumber(caseInfo.getCaseNumber());
        stopCollectionRecord.setStopCollectionId(stopCollection.getId());
        stopCollectionRecord.setStopType(StopTypeEnum.CASE.getType());
        stopCollectionRecord.setStopAction(StopActionEnum.STOP_REMOVE.getAction());
        stopCollectionRecord.setStopBizDate(now);
        stopCollectionRecord.setStopEndDate(stopCollection.getStopEndDate());
        stopCollectionRecord.setApplyNo(request.getApplyNo());
        stopCollectionRecord.setApplyStatus(ApplyStatus.PASS.name());
        stopCollectionRecord.setApplyTime(now);
        stopCollectionRecord.setApplyUserId(null);
        stopCollectionRecord.setApplyUserName(request.getApplyUserName());
        stopCollectionRecord.setApplyRealName(request.getApplyRealName());
        stopCollectionRecord.setFromSystem(request.getFromSystem());
        stopCollectionRecord.setReason(StringUtils.isBlank(request.getReason()) ? stopCollection.getStopReason() : request.getReason());
        stopCollectionRecord.setRemark(request.getRemark());
        stopCollectionRecord.setApproveUserId(null);
        stopCollectionRecord.setApproveUserName(request.getApproveUserName());
        stopCollectionRecord.setApproveRealName(request.getApproveRealName());
        stopCollectionRecord.setCreatedAt(now);
        stopCollectionRecord.setUpdatedAt(now);
        stopCollectionRecordRepository.save(stopCollectionRecord);
    }

    /**
     * Query stop info for feign list.
     *
     * @param request the request
     * @return the list
     */
    public List<StopCollectionFeignResponse> queryStopInfoForFeign(StopCollectionFeignRequest request) {
        // 先查询停催主表
        BooleanBuilder query = new BooleanBuilder();
        if (StringUtils.isNotBlank(request.getUid())) {
            query.and(QStopCollection.stopCollection.caseInfo.uid.eq(request.getUid()));
        }
        if (StringUtils.isNotBlank(request.getContValue())) {
            query.and(QStopCollection.stopCollection.contValue.eq(request.getContValue()));
        }
        if(StringUtils.isNotBlank(request.getStopType())){
            query.and(QStopCollection.stopCollection.stopType.eq(request.getStopType()));
        }
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query);
        List<StopCollection> stopCollectionList = IterableUtils.toList(stopCollectionIterable);
        if (CollectionUtils.isEmpty(stopCollectionList)) {
            return Collections.emptyList();
        }
        List<Long> stopCollectionIdList = stopCollectionList.stream().map(StopCollection::getId).collect(Collectors.toList());

        // 根据id去查停催流水
        BooleanBuilder recordQuery = new BooleanBuilder();
        recordQuery.and(QStopCollectionRecord.stopCollectionRecord.stopCollectionId.in(stopCollectionIdList));
        Iterable<StopCollectionRecord> recordIterable = stopCollectionRecordRepository.findAll(recordQuery);
        List<StopCollectionRecord> stopCollectionRecordList = IterableUtils.toList(recordIterable);
        Map<Long, List<StopCollectionRecord>> recordMap = stopCollectionRecordList.stream().collect(Collectors.groupingBy(StopCollectionRecord::getStopCollectionId));
        // 组装出参
        return stopCollectionList.stream().map(stop -> this.genResponse(stop, recordMap)).collect(Collectors.toList());

    }

    /**
     * 按案件号查询当前停催信息
     *
     * @param caseNumber 客户号
     * @return 停催信息
     */
    public CaseStopInfoResponse queryCaseStopInfoByCaseNumber(String caseNumber) {
        CaseInfo caseInfo = caseInfoService.findCaseInfo(caseNumber);
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(400, "案件号不存在");
        }
        if (!Objects.equals(caseInfo.getStopCollectionStatus(), "YES")) {
            return null;
        }
        if (StringUtils.isBlank(caseInfo.getUid())) {
            throw new CjjClientException(500, "案件未关联uid");
        }
        BooleanBuilder query = new BooleanBuilder();
        query.and(QStopCollection.stopCollection.caseInfo.caseNumber.eq(caseNumber));
        query.and(QStopCollection.stopCollection.stopStatus.eq(StopStatusEnum.STOPPING.getStatus()));
        Iterable<StopCollection> stopCollectionIterable = stopCollectionRepository.findAll(query, Sort.by(Sort.Direction.DESC, "id"));
        Iterator<StopCollection> iterator = stopCollectionIterable.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        StopCollection latestStopCollection = iterator.next();
        CaseStopInfoResponse response = new CaseStopInfoResponse();
        response.setUid(caseInfo.getUid());
        response.setStopType(latestStopCollection.getStopType());
        response.setStopReason(latestStopCollection.getStopReason());
        response.setStopStart(Objects.isNull(latestStopCollection.getStopStartTime()) ? null : DateUtils.convert2Str(latestStopCollection.getStopStartTime(), DateUtils.YMDHMS2));
        response.setStopEnd(Objects.isNull(latestStopCollection.getStopEndDate()) ? null : DateUtils.convert2Str(latestStopCollection.getStopEndDate(), DateUtils.YMDHMS2));
        return response;
    }

    private StopCollectionFeignResponse genResponse(StopCollection stopCollection, Map<Long, List<StopCollectionRecord>> recordMap) {
        StopCollectionFeignResponse response = new StopCollectionFeignResponse();
        response.setStopCollectionId(stopCollection.getId());
        response.setUid(stopCollection.getCaseInfo().getUid());
        response.setCaseNumber(stopCollection.getCaseInfo().getCaseNumber());
        response.setCustomerName(stopCollection.getCaseInfo().getCustomerName());
        response.setContName(stopCollection.getContName());
        if (Objects.nonNull(stopCollection.getContId())) {
            Optional<PersonalContact> optional = personalContactRepository.findById(stopCollection.getContId());
            optional.ifPresent(p -> response.setContactRelation(p.getSocialRelation()));
        }
        response.setContValue(stopCollection.getContValue());
        response.setStopType(stopCollection.getStopType());
        response.setStopStatus(stopCollection.getStopStatus());
        response.setStopStartDate(DateUtils.convert2Str(stopCollection.getStopStartTime(), DateUtils.YMDHMS2));
        response.setStopEndDate(DateUtils.convert2Str(stopCollection.getStopEndDate(), DateUtils.YMDHMS2));
        response.setDueDays((daysBetween(stopCollection.getStopEndDate(), DateUtils.getTimeAtStartOfDay(new Date())).intValue() + 1));
        response.setReason(stopCollection.getStopReason());
        response.setRemark(stopCollection.getStopRemark());
        response.setApplyRealName(stopCollection.getApplyRealName());
        response.setRemoveApplyStatus(stopCollection.getRemoveApplyStatus());
        response.setRemoveTime(Objects.isNull(stopCollection.getRemoveTime()) ? "" : DateUtils.convert2Str(stopCollection.getRemoveTime(), DateUtils.YMDHMS2));
        response.setRemoveRealName(stopCollection.getRemoveRealName());
        response.setCreatedAt(stopCollection.getCreatedAt());

        // 组装停催流水
        List<StopCollectionRecord> stopCollectionRecordList = recordMap.get(stopCollection.getId());
        if (CollectionUtils.isNotEmpty(stopCollectionRecordList)) {
            // 把停催流水倒序排好
            stopCollectionRecordList.sort(Comparator.comparing(StopCollectionRecord::getId).reversed());
            List<StopCollectionRecordFeignResponse> recordFeignResponseList = stopCollectionRecordList.stream().map(collectionRecord -> {
                StopCollectionRecordFeignResponse recordFeignResponse = new StopCollectionRecordFeignResponse();
                recordFeignResponse.setStopAction(collectionRecord.getStopAction());
                recordFeignResponse.setStopBizDate(DateUtils.convert2Str(collectionRecord.getStopBizDate(), DateUtils.YMDHMS2));
                recordFeignResponse.setStopEndDate(DateUtils.convert2Str(collectionRecord.getStopEndDate(), DateUtils.YMDHMS2));
                recordFeignResponse.setApplyNo(collectionRecord.getApplyNo());
                recordFeignResponse.setApplyStatus(collectionRecord.getApplyStatus());
                recordFeignResponse.setApplyTime(DateUtils.convert2Str(collectionRecord.getApplyTime(), DateUtils.YMDHMS2));
                recordFeignResponse.setApproveRealName(collectionRecord.getApproveRealName());
                recordFeignResponse.setFromSystem(collectionRecord.getFromSystem());
                recordFeignResponse.setReason(collectionRecord.getReason());
                recordFeignResponse.setRemark(collectionRecord.getRemark());
                recordFeignResponse.setApproveRealName(collectionRecord.getApproveRealName());
                recordFeignResponse.setCreatedAt(collectionRecord.getCreatedAt());
                return recordFeignResponse;
            }).collect(Collectors.toList());
            response.setStopRecordList(recordFeignResponseList);
        }
        return response;
    }

    private static Long daysBetween(Date one, Date two) {
        return (one.getTime() - two.getTime()) / 86400000;
    }


    /**
     * AI停催 不判断供应商
     *
     * @param caseNumber the case number
     * @return the string
     */
    public String aiStopCase(String caseNumber){
            AIStopCallRequest aiStopCallRequest = new AIStopCallRequest();
            aiStopCallRequest.setCaseNumber(caseNumber);
            return collectionFeignClient.stopCallByCaseNumber(aiStopCallRequest);
    }

    /**
     * 获取停催记录
     *
     * @param applyNo applyNo
     * @return List<CaseStopRecordModel> case stop record model
     */
    public List<CaseStopRecordModel> getCaseStopRecordModel(String applyNo) {
        List<StopCollectionRecord> stopCollectionRecordList = stopCollectionRecordRepository.findByApplyNo(applyNo);
        return stopCollectionRecordList.stream()
                .map(stopCollectionRecord -> {
                    String caseNumber = stopCollectionRecord.getCaseNumber();
                    CaseStopRecordModel caseStopRecordModel = new CaseStopRecordModel();
                    caseStopRecordModel.setCaseNumber(caseNumber);
                    caseStopRecordModel.setCustomerName(caseInfoRepository.findCustomerNameByCaseNumber(caseNumber));
                    caseStopRecordModel.setStopExpireDate(stopCollectionRecord.getStopEndDate());
                    caseStopRecordModel.setApplyReason(stopCollectionRecord.getReason());
                    caseStopRecordModel.setRemark(stopCollectionRecord.getRemark());
                    Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(stopCollectionRecord.getContId());
                    personalContactOptional.ifPresent(personalContact -> {
                        caseStopRecordModel.setPausePhone(PrivacyUtil.encryptMobile(personalContact.getContValue()));
                        caseStopRecordModel.setSocialRelation(personalContact.getSocialRelation());
                    });
                    return caseStopRecordModel;
                }).collect(Collectors.toList());
    }

    /**
     * 获取联系人及相同号码的联系人
     *
     * @param contId     contId
     * @param caseNumber caseNumber
     * @return List<PersonalContact> personal contacts
     */
    public List<PersonalContact> getPersonalContacts(Long contId, String caseNumber) {
        QPersonalContact qpersonalContact = QPersonalContact.personalContact;
        Iterable<PersonalContact> personalContactsIterable =
                personalContactRepository.findAll(new BooleanBuilder(qpersonalContact.id.eq(contId)).and(qpersonalContact.contValue.isNotNull()));
        if (!personalContactsIterable.iterator().hasNext()) {
            logger.info("list is Empty,caseNumber:{}", caseNumber);
            return Collections.emptyList();
        }
        List<PersonalContact> personalContacts = IterableUtils.toList(personalContactsIterable);
        Map<String, List<PersonalContact>> phonePersonalContactMap = personalContacts.stream().collect(Collectors.groupingBy(PersonalContact::getContValue));
        Set<String> phoneList = phonePersonalContactMap.keySet();
        if (CollectionUtils.isEmpty(phoneList)) {
            logger.info("phoneList is Empty");
            return Collections.emptyList();
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder(QPersonalContact.personalContact.caseNumber.eq(caseNumber)
                .and(QPersonalContact.personalContact.contValue.in(phoneList)));
        Iterable<PersonalContact> personalContactsByPhoneIterable = personalContactRepository.findAll(booleanBuilder);
        if (!personalContactsByPhoneIterable.iterator().hasNext()) {
            logger.info("list is Empty,caseNumber:{},phoneList:{}", caseNumber, phoneList);
            return Collections.emptyList();
        }
        return IterableUtils.toList(personalContactsByPhoneIterable);
    }

    /**
     * 过期案件停催流水审批
     *
     * @param applyNo applyNo
     */
    public void overdueCaseStopRecord(String applyNo) {
        Optional.ofNullable(stopCollectionRecordRepository.findByApplyNo(applyNo))
                .ifPresent(stopCollectionRecordList -> {
                    stopCollectionRecordList.forEach(stopCollectionRecord ->
                            stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.OVERDUE.getStatus()));
                    stopCollectionRecordRepository.saveAll(stopCollectionRecordList);
                });
    }

    /**
     * 拒绝案件停催流水审批
     *
     * @param stopCollectionRecord stopCollectionRecord
     * @param userModel            userModel
     */
    public void rejectCaseStopRecord(StopCollectionRecord stopCollectionRecord, UserModel userModel) {
        stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.REJECT.getStatus());
        stopCollectionRecord.setApproveUserId(userModel.getUserId());
        stopCollectionRecord.setApproveUserName(userModel.getUserName());
        stopCollectionRecord.setApproveRealName(userModel.getRealName());
        stopCollectionRecordRepository.save(stopCollectionRecord);
    }

    /**
     * 通过案件停催流水审批
     *
     * @param stopCollectionRecord stopCollectionRecord
     * @param userModel            userModel
     */
    public void passCaseStopRecord(StopCollectionRecord stopCollectionRecord, UserModel userModel) {
        stopCollectionRecord.setApplyStatus(StopApplyStatusEnum.PASS.getStatus());
        stopCollectionRecord.setApproveUserId(userModel.getUserId());
        stopCollectionRecord.setApproveUserName(userModel.getUserName());
        stopCollectionRecord.setApproveRealName(userModel.getRealName());
        stopCollectionRecordRepository.save(stopCollectionRecord);
    }
}
