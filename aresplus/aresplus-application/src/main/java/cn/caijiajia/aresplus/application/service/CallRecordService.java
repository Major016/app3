package cn.caijiajia.aresplus.application.service;


import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.call.CallRecordConverter;
import cn.caijiajia.aresplus.application.feignclient.req.PhoneEventReq;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.service.caseinfo.CaseScreenAssistService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.call.CaseFollowupRecordBo;
import cn.caijiajia.aresplus.domain.vo.call.AiAutoRecordQueryVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 呼叫流水服务
 */
@Service
@Slf4j
public class CallRecordService {
    @Resource
    private PlcPhoneCodeMapper plcPhoneCodeMapper;
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private PlcAiAutoRecordMapper plcAiAutoRecordMapper;
    @Resource
    private PlcCaseFollowupRecordMapper plcCaseFollowupRecordMapper;
    @Resource
    private MedCaseInfoMapper medCaseInfoMapper;
    @Resource
    private PlcCaseDaycallMapper plcCaseDaycallMapper;
    @Resource
    private PlcCaseFollowupAttributeMapper plcCaseFollowupAttributeMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private PhoneEventService phoneEventService;
    @Resource
    private PlcCallRecordExtendService plcCallRecordExtendService;
    @Resource
    private CaseScreenAssistService caseScreenAssistService;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private CallRecordConverter callRecordConverter;
    @Resource
    private Configs configs;

    /**
     * 查询电话总结流水
     *
     * @param req FollowupRecordReq
     * @return PageResponse<AiAutoRecordQueryResp>
     */
    public PageResponse<FollowupQueryResp> queryFollowUpRecordList(FollowupRecordReq req) {
        // 组装查询条件
        AiAutoRecordQueryVo aiAutoRecordQueryVo = this.assembleFollowupQuery(req);
        if (aiAutoRecordQueryVo == null) {
            return PageResponse.empty();
        }
        // 查询
        PageResponse<FollowupQueryResp> pageResp;
        List<CaseFollowupRecordBo> caseFollowupRecordBos;
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            caseFollowupRecordBos = plcCaseFollowupRecordMapper.queryFollowUpRecordList(aiAutoRecordQueryVo);
            // 分页信息
            pageResp = PageResponse.ofPageSize(page.getTotal(), req.getSize());
        }
        BaseUserModel baseUserModel = req.getBaseUserModel();
        pageResp.setContent(this.assembleFollowupResp(aiAutoRecordQueryVo, caseFollowupRecordBos, baseUserModel));
        return pageResp;
    }

    /**
     * 修改电话流水
     * @param callRecordResultMsg callRecordResultMsg
     */
    public void receiveCallRecordResultMsg(WorkPhoneCallRecordResultMsg callRecordResultMsg) {
        //锁
        String redisKey = RedisLockKey.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + callRecordResultMsg.getExternalCallId();
        distributedLock.lock(redisKey);
        try {
            // 更新电话流水
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callRecordResultMsg.getCallId());
            // 不存在或者已经处理过
            if (plcCallRecord == null || StringUtils.isNotBlank(plcCallRecord.getCallUuid())) {
                log.info("数据异常,工作手机接通回调callId不存在或者已经处理过,callId={}", callRecordResultMsg.getCallId());
                return;
            }
            //更新催记信息
            if(!"已接通".equals(callRecordResultMsg.getRingingResult())){
                PlcCaseFollowupRecord followupRecord = plcCaseFollowupRecordMapper.queryFollowUpByCallId(callRecordResultMsg.getCallId());
                if(followupRecord != null){
                    PlcCaseFollowupRecord record = new PlcCaseFollowupRecord();
                    record.setId(followupRecord.getId());
                    if("网络忙".equals(callRecordResultMsg.getRingingResult())){
                        record.setPhoneCode("BUSY");
                    }else{
                        record.setPhoneCode("NOAS");
                    }
                    record.setFollowContent(callRecordResultMsg.getRingingResult());
                    record.setUpdatedAt(new Date());
                    // 更新催记未接通的电话码
                    plcCaseFollowupRecordMapper.updateByPrimaryKeySelective(record);
                    log.info("更新催记未接通的电话码成功,原来为{}，callId={}", followupRecord.getPhoneCode(), callRecordResultMsg.getCallId());
                }
            }
            // 网络忙
            if("网络忙".equals(callRecordResultMsg.getRingingResult())){
                plcCallRecord.setRingingResult(14);
                plcCallRecord.setRecordFileUrl("");
                plcCallRecordMapper.updateByPrimaryKeySelective(plcCallRecord);
                this.savePlcCallRecordExtend(plcCallRecord.getCallId());
                return;
            }
            // 判断callType
            Integer callType = plcCallRecord.getCallType();
            // 判断电话号码是否一致
            if (!Objects.equals(plcCallRecord.getPhone(), callRecordResultMsg.getDnis())&& 4 != callType) {
                log.error("数据异常,工作手机接通回调手机号与呼出手机号不一致,callId={},回调手机号={}", plcCallRecord.getCallId(), callRecordResultMsg.getDnis());
                return;
            }
            // 更新数据
            PlcCallRecord updateData = callRecordConverter.toPlcCallRecord(callRecordResultMsg);
            updateData.setUpdatedAt(new Date());
            updateData.setRecordFileUrl("");
            updateData.setRingingResult("已接通".equals(callRecordResultMsg.getRingingResult()) ? 0 : 1);
            updateData.setId(plcCallRecord.getId());
            plcCallRecordMapper.updateByPrimaryKeySelective(updateData);
            this.savePlcCallRecordExtend(plcCallRecord.getCallId());
            // 接通次数+1
            if (!"已接通".equals(callRecordResultMsg.getRingingResult())) {
                return;
            }
            //排除caseNumber为空的问题
            if(StringUtils.isNotEmpty(plcCallRecord.getCaseNumber())&&StringUtils.isNotEmpty(plcCallRecord.getDnis())){
                List<PlcCaseDaycall> daycall = plcCaseDaycallMapper.findByCaseNumberAndPhone(plcCallRecord.getCaseNumber(), plcCallRecord.getDnis());
                if (CollectionUtils.isEmpty(daycall)) {
                    return;
                }
                PlcCaseDaycall plcCaseDaycall = daycall.get(0);
                plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
                plcCaseDaycall.setUpdatedAt(new Date());
                plcCaseDaycallMapper.updateByPrimaryKeySelective(plcCaseDaycall);
            }
            // 输入项
            if(4 != callType){
                this.dealPhoneEvent(plcCallRecord.getCallId(), plcCallRecord.getPhone(), plcCallRecord.getCaseNumber(), "WORKPHONE_EVENT_ESTABLISHED");
            }
        } finally {
            // 解锁
            distributedLock.unlock(RedisLockKey.WORK_PHONE_CALL_RECORD_UPDATE_LOCK + callRecordResultMsg.getExternalCallId());
        }
    }

    /**
     * 新增通话记录ext
     * @param callId callId
     */
    private void savePlcCallRecordExtend(String callId) {
        //新增通话记录ext
        PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
        plcCallRecordExt.setCallId(callId);
        plcCallRecordExt.setBusinessCode("");
        plcCallRecordExt.setLostCall("");
        plcCallRecordExt.setUpdatedAt(new Date());
        plcCallRecordExt.setCreatedAt(new Date());
        //插入通话记录ext
        plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);
    }

    /**
     * 处理通话事件
     * @param callId callId
     * @param phone phone
     * @param caseNumber caseNumber
     * @param eventType eventType
     */
    private void dealPhoneEvent(String callId, String phone, String caseNumber, String eventType) {
        //通话事件
        PhoneEventReq phoneEventReq = PhoneEventReq.builder()
                .phone(phone)
                .caseNumber(caseNumber)
                .eventType(eventType)
                .bizSerial(callId)
                .build();
        //保存通话事件
        phoneEventService.save(phoneEventReq);
    }

    /**
     * 修改电话流水
     * @param callRecordResultMsg callRecordResultMsg
     */
    public void changeCallRecordResultMsg(WorkPhoneCallRecordResultMsg callRecordResultMsg) {
        // 更新电话流水
        String redisKey = RedisLockKey.WORK_PHONE_CALL_RECORD_SECOND_UPDATE_LOCK + callRecordResultMsg.getCallId();
        // 锁
        distributedLock.lock(redisKey);
        try {
            // 查询电话流水
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callRecordResultMsg.getCallId());
            // 不存在
            if (Objects.isNull(plcCallRecord)) {
                log.info("数据异常,工作手机接通回调callId不存在,callId={}", callRecordResultMsg.getCallId());
                return;
            }
            //更新数据
            Date answerTime = callRecordResultMsg.getAnswerTime();
            Date endTime = callRecordResultMsg.getEndTime();
            String ringLength = callRecordResultMsg.getRingLength();
            //不为空的情况下才更新
            if (Objects.nonNull(answerTime)) {
                plcCallRecord.setAnswerTime(answerTime);
            }
            //不为空的情况下才更新
            if (Objects.nonNull(endTime)) {
                plcCallRecord.setEndTime(endTime);
            }
            //不为空的情况下才更新
            if (StringUtils.isNotEmpty(ringLength)) {
                plcCallRecord.setRingLength(ringLength);
            }
            // 更新
            plcCallRecordMapper.updateByPrimaryKeySelective(plcCallRecord);
        } catch (Exception e) {
            log.error("修改通话记录异常", e);
        } finally {
            // 解锁
            distributedLock.unlock(redisKey);
        }

    }

    /**
     * 组装电话总结请求
     *
     * @param req req
     * @return AiAutoRecordQueryVo
     */
    private AiAutoRecordQueryVo assembleFollowupQuery(FollowupRecordReq req) {
        // 操作时间必填
        Date operatorAtMin = req.getOperatorAtMin();
        Date operatorAtMax = req.getOperatorAtMax();
        if (operatorAtMin == null || operatorAtMax == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "操作时间必填");
        }
        // 转化
        AiAutoRecordQueryVo aiAutoRecordQueryVo = callRecordConverter.toAiAutoRecordQueryVo(req);
        // 电话码
        String phoneCodeParaphrase = req.getPhoneCode();
        if (StringUtils.isNotBlank(phoneCodeParaphrase)) {
            // 翻译电话码
            String telephoneCode = plcPhoneCodeMapper.selectCodeByPhoneCodeParaphrase(phoneCodeParaphrase);
            if (StringUtils.isBlank(telephoneCode)) {
                return null;
            }
            // 获取电话码
            aiAutoRecordQueryVo.setPhoneCode(telephoneCode);
        }
        // 是否联系到人
        String isCanContactPerson = req.getIsCanContactPerson();
        if (StringUtils.isNotBlank(isCanContactPerson)) {
            List<String> telephoneCodeList = plcPhoneCodeMapper.queryTelephoneCode(isCanContactPerson);
            if (CollectionUtils.isEmpty(telephoneCodeList)) {
                return null;
            }
            aiAutoRecordQueryVo.setPhoneCodes(telephoneCodeList);
        }
        // 电话码 与 是否联系到人 取交集
        String phoneCode = aiAutoRecordQueryVo.getPhoneCode();
        List<String> phoneCodeList = aiAutoRecordQueryVo.getPhoneCodes();
        if (StringUtils.isNotBlank(phoneCode) && CollectionUtils.isNotEmpty(phoneCodeList)) {
            // 是否有交集
            if (!phoneCodeList.contains(phoneCode)) {
                return null;
            }
            // 清空 是否联系到人，以 电话码 为准
            aiAutoRecordQueryVo.setPhoneCodes(null);
        }
        // 是否查询历史数据
        boolean isHitHistory = operatorAtMin.before(DateUtils.addDays(DateUtils.currentDay(), configs.getAresCallRecordHistoryDay()));
        aiAutoRecordQueryVo.setSearchHistory(isHitHistory);
        return aiAutoRecordQueryVo;
    }

    /**
     * 组装电话总结响应
     *
     * @param aiAutoRecordQueryVo      查询条件
     * @param caseFollowupRecordBoList 电话总结
     * @param baseUserModel            当前用户
     * @return List<FollowupQueryResp>
     */
    private List<FollowupQueryResp> assembleFollowupResp(AiAutoRecordQueryVo aiAutoRecordQueryVo,
                                                         List<CaseFollowupRecordBo> caseFollowupRecordBoList,
                                                         BaseUserModel baseUserModel) {
        if (CollectionUtils.isEmpty(caseFollowupRecordBoList)) {
            return Collections.emptyList();
        }
        int size = caseFollowupRecordBoList.size();
        List<Long> idList = new ArrayList<>(size);
        List<String> callIdList = new ArrayList<>(size);
        List<String> caseNumberList = new ArrayList<>(size);
        caseFollowupRecordBoList.forEach(
                caseFollowupRecordBo -> {
                    idList.add(caseFollowupRecordBo.getId());
                    String callId = caseFollowupRecordBo.getCallId();
                    if (StringUtils.isNotBlank(callId)) {
                        callIdList.add(callId);
                    }
                    caseNumberList.add(caseFollowupRecordBo.getCaseNumber());
                }
        );
        // 获取常量
        Map<String, String> paramValueAndNameMap = constantConfigRepository.queryValueAndNameMap(ConstantsConfig.CALL_TYPE_FOLLOW);
        // 获取催记扩展属性
        Map<Long, List<PlcCaseFollowupAttribute>> caseFollowupAttributeMap = this.getCaseFollowupAttribute(idList);
        // 获取通话记录
        Boolean searchHistory = aiAutoRecordQueryVo.getSearchHistory();
        Map<String, PlcCallRecord> callIdAndPlcCallRecordMap = this.getCallIdAndPlcCallRecord(searchHistory, callIdList);
        List<Long> operatorIdList = callIdAndPlcCallRecordMap.values().stream()
                .map(PlcCallRecord::getOperatorId)
                .distinct()
                .collect(Collectors.toList());
        // 获取AI小结
        Map<String, PlcAiAutoRecord> callIdAndPlcAiAutoRecordMap = this.getAiAutoRecord(callIdList);
        // 获取同屏辅助
        List<String> hasScreenAssistRecrodCallIdList = this.getHasScreenAssistCallId(callIdList);
        // 获取调解案件号
        Map<String, String> caseNumberAndMedNoMap = this.getMedNoByCaseNumber(caseNumberList);
        // 查询操作人
        Map<Long, String> idAndRealNameMap = this.getOperatorNameMap(operatorIdList);
        // 组装
        return caseFollowupRecordBoList.stream().map(caseFollowupRecordBo -> {
            // 转化
            FollowupQueryResp followupQueryResp = callRecordConverter.toAiAutoRecordQueryResp(caseFollowupRecordBo);
            // 枚举翻译
            this.getEnumDesc(followupQueryResp, paramValueAndNameMap);
            // 脱敏
            this.encryptSensitive(followupQueryResp);
            // 补充字段
            // 催记扩展属性
            this.assembleFollowupAttribute(caseFollowupRecordBo, caseFollowupAttributeMap, followupQueryResp);
            // by callId 补充信息
            String callId = followupQueryResp.getCallId();
            if (StringUtils.isNotBlank(callId)) {
                // 通话信息
                this.assembleCallRecord(callIdAndPlcCallRecordMap, idAndRealNameMap, callId, followupQueryResp);
                // AI小结
                this.assembleAiAutoRecord(callIdAndPlcAiAutoRecordMap, callId, followupQueryResp);
                // 是否含有同屏辅助记录
                followupQueryResp.setHasScreenAssistRecord(hasScreenAssistRecrodCallIdList.contains(callId));
            }

            // 调解
            this.assembleMedInfo(followupQueryResp, caseNumberAndMedNoMap);
            // 操作区域
            this.assembleOperatorInfo(baseUserModel, followupQueryResp, caseFollowupRecordBo, callIdAndPlcCallRecordMap, searchHistory);
            return followupQueryResp;
        }).collect(Collectors.toList());
    }

    /**
     * 枚举翻译
     *
     * @param followupQueryResp    followupQueryResp
     * @param paramValueAndNameMap paramValueAndNameMap
     */
    private void getEnumDesc(FollowupQueryResp followupQueryResp, Map<String, String> paramValueAndNameMap) {
        // 翻译呼叫类型
        Integer callType = followupQueryResp.getCallType();
        if (callType != null) {
            // 翻译
            String paramCode = callType.toString();
            String paramName = paramValueAndNameMap.getOrDefault(paramCode, paramCode);
            followupQueryResp.setCallTypeDesc(paramName);
        }
    }

    /**
     * 脱敏
     *
     * @param followupQueryResp followupQueryResp
     */
    private void encryptSensitive(FollowupQueryResp followupQueryResp) {
        // 电话号码脱敏
        followupQueryResp.setTargetPhone(PrivacyUtil.encryptMobile(followupQueryResp.getTargetPhone()));
        // 催记脱敏
        followupQueryResp.setFollowContent(PrivacyUtil.encryptRemark(followupQueryResp.getFollowContent()));
        // 联系人姓名脱敏
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        followupQueryResp.setContName(PrivacyUtil.encryptStr(followupQueryResp.getContName(), aresPersonContactSpecialSymbols));
    }

    /**
     * 催记扩展属性
     *
     * @param caseFollowupRecordBo     caseFollowupRecordBo
     * @param caseFollowupAttributeMap caseFollowupAttributeMap
     * @param followupQueryResp        followupQueryResp
     */
    private void assembleFollowupAttribute(CaseFollowupRecordBo caseFollowupRecordBo, Map<Long, List<PlcCaseFollowupAttribute>> caseFollowupAttributeMap, FollowupQueryResp followupQueryResp) {
        Long id = caseFollowupRecordBo.getId();
        List<PlcCaseFollowupAttribute> plcCaseFollowupAttributeList = caseFollowupAttributeMap.get(id);
        followupQueryResp.setAttributeList(callRecordConverter.toFollowupAttributeVO(plcCaseFollowupAttributeList));
    }

    /**
     * 通话信息
     *
     * @param callIdAndPlcCallRecordMap callIdAndPlcCallRecordMap
     * @param idAndRealNameMap          idAndRealNameMap
     * @param callId                    callId
     * @param followupQueryResp         followupQueryResp
     */
    private void assembleCallRecord(Map<String, PlcCallRecord> callIdAndPlcCallRecordMap,
                                    Map<Long, String> idAndRealNameMap,
                                    String callId,
                                    FollowupQueryResp followupQueryResp) {
        PlcCallRecord plcCallRecord = callIdAndPlcCallRecordMap.get(callId);
        if (plcCallRecord != null) {
            followupQueryResp.setCallTime(plcCallRecord.getCallTime());
            followupQueryResp.setEndTime(plcCallRecord.getEndTime());
            followupQueryResp.setRecordFileUrlId(plcCallRecord.getId());
            followupQueryResp.setRecordFileUrl(StringUtils.isNotEmpty(plcCallRecord.getRecordFileUrl()) ? "Y" : "");
            followupQueryResp.setOperatorRealName(idAndRealNameMap.get(plcCallRecord.getOperatorId()));
        }
    }

    /**
     * AI小结
     *
     * @param callIdAndPlcAiAutoRecordMap callIdAndPlcAiAutoRecordMap
     * @param callId                      callId
     * @param followupQueryResp           followupQueryResp
     */
    private void assembleAiAutoRecord(Map<String, PlcAiAutoRecord> callIdAndPlcAiAutoRecordMap, String callId, FollowupQueryResp followupQueryResp) {
        PlcAiAutoRecord plcAiAutoRecord = callIdAndPlcAiAutoRecordMap.get(callId);
        if (plcAiAutoRecord != null) {
            followupQueryResp.setAiPhoneCode(plcAiAutoRecord.getCommunicateResult());
            followupQueryResp.setAiCollectionRecord(plcAiAutoRecord.getSummary());
        }
    }

    /**
     * 调解
     *
     * @param followupQueryResp     followupQueryResp
     * @param caseNumberAndMedNoMap caseNumberAndMedNoMap
     */
    private void assembleMedInfo(FollowupQueryResp followupQueryResp, Map<String, String> caseNumberAndMedNoMap) {
        // 调解案件号
        String caseNumber = followupQueryResp.getCaseNumber();
        String medNo = caseNumberAndMedNoMap.get(caseNumber);
        followupQueryResp.setMedNo(medNo);
    }

    /**
     * 组装操作区域
     *
     * @param baseUserModel        baseUserModel
     * @param followupQueryResp    followupQueryResp
     * @param caseFollowupRecordBo caseFollowupRecordBo
     * @param searchHistory        searchHistory
     */
    private void assembleOperatorInfo(BaseUserModel baseUserModel,
                                      FollowupQueryResp followupQueryResp,
                                      CaseFollowupRecordBo caseFollowupRecordBo,
                                      Map<String, PlcCallRecord> callIdAndPlcCallRecordMap,
                                      Boolean searchHistory) {
        if (baseUserModel == null) {
            // 兼容历史版本，无此字段
            return;
        }
        // 当前用户
        Long userId = baseUserModel.getUserId();
        // 催记信息的实际操作人
        Long operatorId = caseFollowupRecordBo.getOperatorId();
        if (StringUtils.isNotEmpty(caseFollowupRecordBo.getCallId())) {
            PlcCallRecord plcCallRecord = callIdAndPlcCallRecordMap.get(caseFollowupRecordBo.getCallId());
            if (plcCallRecord != null) {
                operatorId = plcCallRecord.getOperatorId();
            }
        }
        // (未总结 ｜ AI下的总结(follow.operator_id=-1))
        boolean wzjAiXiZjBl = "WZJ".equals(caseFollowupRecordBo.getPhoneCode())
                || cn.caijiajia.collectionbase.common.Constants.AI_ID.equals(caseFollowupRecordBo.getOperatorId());
        // 是否可以补充总结: 非历史 & 本人 & (未总结 ｜ AI下的总结(follow.operator_id=-1))
        boolean isRepair = !searchHistory
                && userId.equals(operatorId)
                && wzjAiXiZjBl;
        followupQueryResp.setIsRepair(isRepair);
        // 是否可以播放录音：非委外｜操作人属于当前用户的当前机构以及子机构（包含机构负责人）｜操作人是system 0
        boolean isPlay = !DepartmentType.OUTER.equals(baseUserModel.getDepartmentType())
                || baseUserModel.getDeptAllUserId().contains(operatorId)
                || Constants.SYSTEM_ID.equals(operatorId);
        followupQueryResp.setIsPlay(isPlay);
    }

    /**
     * 获取催记扩展属性
     *
     * @param idList idList
     * @return Map<Long, List<PlcCaseFollowupAttribute>>
     */
    private Map<Long, List<PlcCaseFollowupAttribute>> getCaseFollowupAttribute(List<Long> idList) {
        List<PlcCaseFollowupAttribute> plcCaseFollowupAttributeList = plcCaseFollowupAttributeMapper.selectByFollowupId(idList);
        return plcCaseFollowupAttributeList.stream().collect(Collectors.groupingBy(PlcCaseFollowupAttribute::getFollowupId));
    }

    /**
     * 获取通话记录
     *
     * @param searchHistory 是否查询历史
     * @param callIdList    通话Id
     * @return Map<String, PlcCallRecord>
     */
    private Map<String, PlcCallRecord> getCallIdAndPlcCallRecord(Boolean searchHistory, List<String> callIdList) {
        if (CollectionUtils.isEmpty(callIdList)) {
            return new HashMap<>();
        }
        List<PlcCallRecord> plcCallRecordList = plcCallRecordMapper.selectSimpleByCallIds(callIdList, searchHistory);
        if (CollectionUtils.isEmpty(plcCallRecordList)) {
            return new HashMap<>();
        }
        // 转化map
        return plcCallRecordList.stream()
                .collect(Collectors.toMap(PlcCallRecord::getCallId, item -> item,
                        (k1, k2) -> k2));
    }

    /**
     * 获取操作人映射
     *
     * @param operatorIdList operatorIdList
     * @return Map<Long, String>
     */
    private Map<Long, String> getOperatorNameMap(List<Long> operatorIdList) {
        if (CollectionUtils.isEmpty(operatorIdList)) {
            return new HashMap<>();
        }
        List<PlcUser> plcUserList = plcUserMapper.selectRealNameByUserId(operatorIdList);
        return plcUserList.stream()
                .collect(Collectors.toMap(PlcUser::getId, PlcUser::getRealName, (v1, v2) -> v1));
    }

    /**
     * 获取AI小结
     *
     * @param callIdList 通话Id
     * @return Map<String, PlcAiAutoRecord>
     */
    private Map<String, PlcAiAutoRecord> getAiAutoRecord(List<String> callIdList) {
        if (CollectionUtils.isEmpty(callIdList)) {
            return new HashMap<>();
        }
        List<PlcAiAutoRecord> aiAutoRecordList = plcAiAutoRecordMapper.selectByCallId(callIdList);
        if (CollectionUtils.isEmpty(aiAutoRecordList)) {
            return new HashMap<>();
        }
        return aiAutoRecordList.stream()
                .collect(Collectors.toMap(PlcAiAutoRecord::getCallId, item -> item,
                        (k1, k2) -> k2));
    }

    /**
     * 获取有同屏辅助记录的CallId
     *
     * @param callIdList 话务流水Id
     * @return List<String>
     */
    private List<String> getHasScreenAssistCallId(List<String> callIdList) {
        if (CollectionUtils.isEmpty(callIdList)) {
            return Collections.emptyList();
        }
        // 查询同屏辅助流水
        return caseScreenAssistService.checkCallIdHasScreenAssist(callIdList);
    }

    /**
     * 获取调解案件号
     *
     * @param caseNumberList 案件号
     * @return Map<String, String>
     */
    private Map<String, String> getMedNoByCaseNumber(List<String> caseNumberList) {
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return new HashMap<>();
        }
        // 查询调解案件号
        List<MedCaseInfo> caseNumberAndMedNoMapList = medCaseInfoMapper.selectMedNoByCaseNumber(caseNumberList);
        if (CollectionUtils.isEmpty(caseNumberAndMedNoMapList)) {
            return new HashMap<>();
        }
        // 转化map
        return caseNumberAndMedNoMapList.stream()
                .collect(Collectors.toMap(MedCaseInfo::getCaseNumber, MedCaseInfo::getMedNo,
                        (k1, k2) -> k2));
    }

}
