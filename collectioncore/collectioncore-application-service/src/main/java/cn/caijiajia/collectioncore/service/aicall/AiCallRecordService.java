package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.req.AiCallRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelAccountResp;
import cn.caijiajia.collectioncore.common.resp.AiCallCountResp;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.AiCallRecordInputVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.domain.constants.RedisConstants;
import cn.caijiajia.collectioncore.domain.enums.AiCallTaskPushTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.AnswerStatus;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.cycle.SwitchEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AiCallRecordTimbreMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AiTimbreInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.AiSmsCallbackLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallPhoneCircuitCount;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecordTimbre;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiSmsCallbackLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateParamsBoRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/14 16:43
 */

@Service
@Slf4j
public class AiCallRecordService {

    @Autowired
    private AiCallRecordBORepository aiCallRecordBORepository;

    @Autowired
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;

    @Autowired
    private CollectionCoreService collectionCoreService;

    @Autowired
    private AiCallChannelAccountService aiCallChannelAccountService;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;
    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;
    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;
    @Autowired
    private AiCallRecordTimbreMapper aiCallRecordTimbreMapper;
    @Autowired
    private AiTimbreInfoMapper aiTimbreInfoMapper;
    @Autowired
    private AiCallChatLogMapper aiCallChatLogMapper;

    @Autowired
    private AiSmsCallbackLogMapper aiSmsCallbackLogMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private SwitchConfigs switchConfigs;


    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Resource
    private DxAiCallRecordRepository dxAiCallRecordRepository;

    @Resource
    private DistributedLock distributedLock;


    /**
     * 获取 AI 通话记录
     *
     * @param aiCallRecordQueryRequest AI 通话记录查询请求
     * @return Page Bean< AI 调用记录 resp>
     */
    public PageBean<AiCallRecordResp> getAiCallRecord(AiCallRecordQueryRequest aiCallRecordQueryRequest) {
        validateDurationRange(aiCallRecordQueryRequest);
        PageBean<AiCallRecordResp> aiCallRecordRespPageBean = new PageBean<>();
        if (aiCallRecordQueryRequest.getTenant() == null || AiCallTenantEnum.DH.name().equals(aiCallRecordQueryRequest.getTenant())) {
            //向前兼容
             aiCallRecordRespPageBean = aiCallRecordBORepository.queryAiCallRecord(aiCallRecordQueryRequest);
        }else if (AiCallTenantEnum.DX.name().equals(aiCallRecordQueryRequest.getTenant())){
            aiCallRecordRespPageBean=dxAiCallRecordRepository.getAiCallRecord(aiCallRecordQueryRequest);
        }

        if (CollectionUtil.isNotEmpty(aiCallRecordRespPageBean.getList())) {
            fillRobotInfo(aiCallRecordRespPageBean.getList());
            aiCallRecordRespPageBean.getList().forEach(item -> {
                List<Map<String, String>> mapList = new ArrayList<Map<String, String>>();
                if (StringUtils.isNotBlank(item.getParam())) {
                    Map<String, String> map = JSON.parseObject(item.getParam(), Map.class);
                    map.forEach((key, val) -> {
                        List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsBoRepository.queryTemplateParamsByNames(key);
                        if (CollectionUtil.isNotEmpty(aiCallTemplateParamsList)) {
                            //可见则展示
                            if (aiCallTemplateParamsList.get(0).getVisible().equals("1")) {
                                Map<String, String> paramMap = new HashMap<>();
                                paramMap.put(aiCallTemplateParamsList.get(0).getParamName(), val);
                                mapList.add(paramMap);
                            }
                        }
                    });
                }
                List<AiCallChannelAccountResp> aiCallChannelAccounts = aiCallChannelAccountService.getAccountByChannelCode(item.getChannelCode());
                if (CollectionUtil.isEmpty(aiCallChannelAccounts)) {
                    throw new CjjServerException(ErrorResponseConstant.NO_ACCOUNT_ACCORDING_TO_CHANNEL_EXCEPTION_CODE, String.format(ErrorResponseConstant.NO_ACCOUNT_ACCORDING_TO_CHANNEL_EXCEPTION_MSG, item.getChannelCode()));
                }
                item.setChannelAccount(aiCallChannelAccounts.get(0).getAccountName());
                item.setParam(JSON.toJSONString(mapList));
                //手机号脱敏
                if (StringUtils.isNotBlank(item.getMobile())) {
                    item.setMobile(item.getMobile().replaceAll("(\\d{0})\\d*(\\d{2})", "$1*********$2"));
                }
                if (StringUtils.isBlank(item.getCallSerial())) {
                    item.setCallSerial(item.getBizSerial());
                }
            });
        }
        return aiCallRecordRespPageBean;
    }

    private void validateDurationRange(AiCallRecordQueryRequest aiCallRecordQueryRequest) {
        if (aiCallRecordQueryRequest.getDurationStart() != null && aiCallRecordQueryRequest.getDurationStart() < 0) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_REQUIRED_CODE, "通话时长起始值不能小于 0");
        }
        if (aiCallRecordQueryRequest.getDurationEnd() != null && aiCallRecordQueryRequest.getDurationEnd() < 0) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_REQUIRED_CODE, "通话时长结束值不能小于 0");
        }
        if (aiCallRecordQueryRequest.getDurationStart() != null && aiCallRecordQueryRequest.getDurationEnd() != null
                && aiCallRecordQueryRequest.getDurationStart() > aiCallRecordQueryRequest.getDurationEnd()) {
            throw new CjjClientException(ErrorResponseConstant.PARAM_REQUIRED_CODE, "通话时长结束值需大于等于起始值");
        }
    }

    private void fillRobotInfo(List<AiCallRecordResp> records) {
        List<Long> robotVersionIds = records.stream()
                .map(AiCallRecordResp::getRobotVersionId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, AiRobotVersionInfo> versionInfoMap = new HashMap<>();
        Map<String, AiRobotBaseInfo> robotInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(robotVersionIds)) {
            Condition<AiRobotVersionInfo> versionCondition = new Condition<>(AiRobotVersionInfo.class);
            versionCondition.and().andIn(AiRobotVersionInfo::getId, robotVersionIds);
            List<AiRobotVersionInfo> versionInfos = aiRobotVersionInfoMapper.findAllByCondition(versionCondition);
            if (CollectionUtil.isNotEmpty(versionInfos)) {
                versionInfoMap = versionInfos.stream()
                        .collect(Collectors.toMap(AiRobotVersionInfo::getId, Function.identity(), (first, second) -> first));
                List<String> aiRobotIds = versionInfos.stream()
                        .map(AiRobotVersionInfo::getAiRobotId)
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(aiRobotIds)) {
                    Condition<AiRobotBaseInfo> robotCondition = new Condition<>(AiRobotBaseInfo.class);
                    robotCondition.and().andIn(AiRobotBaseInfo::getAiRobotId, aiRobotIds);
                    List<AiRobotBaseInfo> robotInfos = aiRobotBaseInfoMapper.findAllByCondition(robotCondition);
                    if (CollectionUtil.isNotEmpty(robotInfos)) {
                        robotInfoMap = robotInfos.stream()
                                .collect(Collectors.toMap(AiRobotBaseInfo::getAiRobotId, Function.identity(), (first, second) -> first));
                    }
                }
            }
        }

        List<String> bizSerials = records.stream()
                .map(AiCallRecordResp::getBizSerial)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, AiCallRecordTimbre> recordTimbreMap = new HashMap<>();
        Map<String, AiTimbreInfo> timbreInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(bizSerials)) {
            List<AiCallRecordTimbre> recordTimbres = aiCallRecordTimbreMapper.selectByBizSerials(bizSerials);
            if (CollectionUtil.isNotEmpty(recordTimbres)) {
                recordTimbreMap = recordTimbres.stream()
                        .filter(recordTimbre -> StringUtils.isNotBlank(recordTimbre.getBizSerial()))
                        .collect(Collectors.toMap(AiCallRecordTimbre::getBizSerial, Function.identity(), (first, second) -> first));
                Map<String, AiCallRecordTimbre> finalRecordTimbreMap = recordTimbreMap;
                List<String> timbreKeys = records.stream()
                        .map(record -> getCallRecordTimbreKey(record, finalRecordTimbreMap.get(record.getBizSerial())))
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(timbreKeys)) {
                    List<AiTimbreInfo> timbreInfos = aiTimbreInfoMapper.selectByTimbreKeys(timbreKeys);
                    if (CollectionUtil.isNotEmpty(timbreInfos)) {
                        timbreInfoMap = timbreInfos.stream()
                                .collect(Collectors.toMap(AiTimbreInfo::getTimbreKey, Function.identity(), (first, second) -> first));
                    }
                }
            }
        }

        for (AiCallRecordResp record : records) {
            AiRobotVersionInfo versionInfo = versionInfoMap.get(record.getRobotVersionId());
            if (versionInfo != null) {
                record.setRobotVersion(versionInfo.getVersion());
                AiRobotBaseInfo robotInfo = robotInfoMap.get(versionInfo.getAiRobotId());
                if (robotInfo != null) {
                    record.setRobotName(robotInfo.getName());
                }
            }
            AiCallRecordTimbre recordTimbre = recordTimbreMap.get(record.getBizSerial());
            String timbreKey = getCallRecordTimbreKey(record, recordTimbre);
            if (StringUtils.isNotBlank(timbreKey)) {
                AiTimbreInfo timbreInfo = timbreInfoMap.get(timbreKey);
                if (timbreInfo != null) {
                    record.setTimbreId(timbreInfo.getId());
                    record.setTimbreName(timbreInfo.getTimbreName());
                }
            }
        }
    }

    private String getCallRecordTimbreKey(AiCallRecordResp record, AiCallRecordTimbre recordTimbre) {
        if (recordTimbre == null) {
            return null;
        }
        if (StringUtils.startsWith(record.getChannelCode(), "shuhe")) {
            return recordTimbre.getTimbreKey();
        }
        return recordTimbre.getRealityTimbreKey();
    }

    /**
     * 按 bizSerial 获取记录结果
     *
     * @param bizSerials 业务序列
     */
    public void getRecordResultByBizserial(String bizSerials) {
        if (StringUtils.isBlank(bizSerials)) {
            return;
        }
        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getDelFlag, 1)
                .andIn(AiCallRecord::getBizSerial, bizSerials.split(","));
        List<AiCallRecord> aiCallRecordList = aiCallRecordMapper.findAllByCondition(graphCondition);
        if (CollectionUtil.isNotEmpty(aiCallRecordList)) {
            aiCallRecordList.forEach(item -> {
                collectionCoreService.obtainSendResult(item);
            });
        }
    }

    /**
     * 通过 uid 获取输入项
     *
     * @param uid uid
     * @return map<string 、 long>
     */
    public Map<String, Long> getImputItemByUid(String uid) {
        if (StringUtils.isBlank(uid)) {
            return null;
        }
        Map<String, Long> map = new HashMap<>();
        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getDelFlag, 1)
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getOutboundObject, "PHONE_TYPE_REGISTER_PHONE");
        Long callCount = aiCallRecordMapper.countByCondition(graphCondition);
        log.info("通过 uid 获取输入项 uid:{} callCount:{}", uid, callCount);
        map.put("callCount", callCount);
        graphCondition.and().andEqual(AiCallRecord::getAnswerStatus, AnswerStatus.CONNECTED.getCode());
        Long connectedCount = aiCallRecordMapper.countByCondition(graphCondition);
        log.info("通过 uid 获取输入项 uid:{} connectedCount:{}", uid, connectedCount);
        map.put("connectedCount", connectedCount);
        return map;
    }

    /**
     * 按 UID 查询连接计数
     * @param uid uid
     * @return map<string 、 long>
     */
    public Map<String, Long> queryConnectCountByUid(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        //打开开关走新逻辑
        if (switchConfigs.getAiCallInputSwitch()) {
            Map<String, Long> resMap = new HashMap<>();
            Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
            condition.and()
                    .andEqual(AiCallRecord::getUid, uid)
                    .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()));
            List<AiCallRecord> aiCallRecords = aiCallRecordMapper.findAllByCondition(condition);
            if (CollectionUtil.isEmpty(aiCallRecords)) {
                resMap.put("commonConnectedCount", 0L);
                resMap.put("closeConnectedCount", 0L);
                return resMap;
            }
            Long commonConnectedCount = aiCallRecords.stream().filter(item ->
                    item.getAnswerStatus() != null && item.getAnswerStatus().equals(AnswerStatus.CONNECTED.getCode()) && item.getOutboundObject().equals("PHONE_TYPE_CONTACTS_2")).count();
            resMap.put("commonConnectedCount", commonConnectedCount);
            Long closeConnectedCount = aiCallRecords.stream().filter(item -> item.getAnswerStatus() != null && item.getAnswerStatus().equals(AnswerStatus.CONNECTED.getCode())
                    && item.getOutboundObject().equals("PHONE_TYPE_CONTACTS_1")).count();
            resMap.put("closeConnectedCount", closeConnectedCount);
            return resMap;
        }
        Map<String, Long> resMap = new HashMap<>();
        Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
        condition.and()
                .andEqual(AiCallRecord::getDelFlag, 1)
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getOutboundObject, "PHONE_TYPE_CONTACTS_2")
                .andEqual(AiCallRecord::getAnswerStatus, AnswerStatus.CONNECTED.getCode());
        Long commonConnectedCount = aiCallRecordMapper.countByCondition(condition);
        resMap.put("commonConnectedCount", commonConnectedCount);
        Condition<AiCallRecord> callRecordCondition = new Condition<>(AiCallRecord.class);
        callRecordCondition.and()
                .andEqual(AiCallRecord::getDelFlag, 1)
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getOutboundObject, "PHONE_TYPE_CONTACTS_1")
                .andEqual(AiCallRecord::getAnswerStatus, AnswerStatus.CONNECTED.getCode());
        Long closeConnectedCount = aiCallRecordMapper.countByCondition(callRecordCondition);
        resMap.put("closeConnectedCount", closeConnectedCount);
        return resMap;
    }

    /**
     * 获取项目值 v2
     *
     * @param uid uid
     * @return 字符串
     */
    public String getItemValueV2(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        return aiCallRecordMapper.queryConnectCountByUid(uid);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void save(AiCallRecord aiCallRecordAdd, List<AiCallChatLog> chatLogs) {
        aiCallRecordMapper.save(aiCallRecordAdd);
        if (CollectionUtils.isNotEmpty(chatLogs)) {
            chatLogs.forEach(chatLog ->  {
                if (StringUtils.isNotEmpty(chatLog.getIntention()) && chatLog.getIntention().length() > 200) {
                    chatLog.setIntention(chatLog.getIntention().substring(0, 200));
                }
                aiCallChatLogMapper.save(chatLog);
            });
        }
    }
    public Map<String, Long> getPhoneCallCnt(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        List<AiCallPhoneCircuitCount> dataList = aiCallRecordMapper.selectCountByPhone(phone, DateUtil.convertDateToStr(DateUtil.getStartOfDay(new Date())));
        HashMap<String, Long> map = new HashMap<>();
        dataList.forEach(item -> map.put("call_cnt_" + item.getPhoneCircuit(), item.getCount()));
        return map;
    }

    public Map<String, Long> getTotalCallCnt() {
        List<AiCallPhoneCircuitCount> dataList = aiCallRecordMapper.getTotalCallCnt(DateUtil.convertDateToStr(DateUtil.getStartOfDay(new Date())));
        HashMap<String, Long> map = new HashMap<>();
        dataList.forEach(item -> map.put("total_cnt_" + item.getPhoneCircuit(), item.getCount()));
        return map;
    }


    public AiCallCountResp getAiCallCount(String uid, String outboundObjectType) {
        Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
        condition.and()
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getOutboundObject, outboundObjectType)
                .andEqual(AiCallRecord::getCallStatus, CallStatus.DONE.name())
                .andIn(AiCallRecord::getChannelCode, configs.getAiCallCountChannelCodes().split(","))
                .andIsNotNull(AiCallRecord::getDuration)
                .andEqual(AiCallRecord::getDelFlag, 1);
        List<AiCallRecord> allAiCallRecord = aiCallRecordMapper.findAllByCondition(condition);
        log.info("getAiCallCount allAiCallRecord:{}", JSON.toJSONString(allAiCallRecord));
        if (CollectionUtils.isEmpty(allAiCallRecord)) {
            return AiCallCountResp.builder().callCount(0).connectedCount(0).build();
        }
        List<AiCallRecord> connectedAiCallRecord = allAiCallRecord.stream().filter(aiCallRecord -> AnswerStatus.CONNECTED.getCode() == aiCallRecord.getAnswerStatus()).collect(Collectors.toList());
        return AiCallCountResp.builder().callCount(allAiCallRecord.size()).connectedCount(connectedAiCallRecord.size()).build();

    }

    public List<AiCallChatLog> getByCallSerial(String callSerial) {
        List<AiCallChatLog> aiCallChatLogs = Collections.emptyList();

        Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
        condition.and()
                .andEqual(AiCallRecord::getCallSerial, callSerial)
                .andEqual(AiCallRecord::getActionMode, AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name())
                .andEqual(AiCallRecord::getDelFlag, 1);
        AiCallRecord aiCallRecord = aiCallRecordMapper.findOne(condition);
        if (aiCallRecord != null) {
            Condition<AiCallChatLog> graphCondition = new Condition<>(AiCallChatLog.class);
            graphCondition.and()
                    .andEqual(AiCallChatLog::getBizSerial, aiCallRecord.getBizSerial())
                    .andEqual(AiCallChatLog::getDelFlag, 1);

            aiCallChatLogs = aiCallChatLogMapper.findAllByConditionHints(graphCondition, new Hints().addSort("begin_time", Direction.ASC));
        }
        return aiCallChatLogs;

    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void batchSaveAiSmsCallback(List<AiSmsCallbackLog> aiSmsCallbackLogs) {
        aiSmsCallbackLogs.forEach(item -> {
            aiSmsCallbackLogMapper.save(item);
        });
    }

    public Map getAiCallCircuitPrefixCnt() {
        String aiCallCntInputSwitch = configs.getAiCallCntInputSwitch();
        if (SwitchEnum.ON.name().equals(aiCallCntInputSwitch)) {
            //查询缓存
            String circuitPrefixCnt = redisClient.getRedisOps().opsForValue().get(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT);
            log.info("redis circuitPrefixCnt:{}", circuitPrefixCnt);
            if (StringUtils.isBlank(circuitPrefixCnt)) {
                Map<String, Long> totalCallCnt = this.getTotalCallCnt();
                redisClient.getRedisOps().opsForValue().set(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT, JSONObject.toJSONString(totalCallCnt), configs.getAiCallCntInputRedisTimeout(), TimeUnit.SECONDS);
                return totalCallCnt;
            }
            return JSONObject.parseObject(circuitPrefixCnt, Map.class);
        }

        return this.getTotalCallCnt();

    }

    public List<AiCallRecordInputVo> queryAiCallRecordByUid(String uid) {
        Condition<AiCallRecord> condition = new Condition<>(AiCallRecord.class);
        condition.and()
                .andEqual(AiCallRecord::getUid, uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getDelFlag, 1);
        List<AiCallRecord> allAiCallRecord = aiCallRecordMapper.findAllByCondition(condition);
        log.info("queryAiCallRecordByUid AiCallRecords:{}", JSON.toJSONString(allAiCallRecord));
        if (CollectionUtils.isEmpty(allAiCallRecord)) {
            return Lists.newArrayList();
        }
        return allAiCallRecord.stream().map(record ->
                AiCallRecordInputVo.builder().answerStatus(record.getAnswerStatus())
                        .outboundObject(record.getOutboundObject()).communicationResult(record.getCommunicationResult())
                        .transferType(record.getTransferType()).userRelation(record.getUserRelation()).build()
        ).collect(Collectors.toList());
    }



    /**
     * 单线程定时刷新缓存（使用分布式锁保证集群中只有一个线程执行）
     * 定时任务表达式：每5分钟执行一次（根据实际业务调整）
     */
    @Scheduled(cron = "0/20 * * * * ?")
    public void scheduledRefreshCache() {
        log.info("开始执行定时缓存刷新");
        refreshCacheWithLock();
    }


    /**
     * 刷新缓存数据并使用分布式锁保证线程安全
     * 该方法通过获取分布式锁来确保同一时间只有一个实例执行缓存刷新操作，
     * 避免并发情况下数据不一致的问题。主要流程包括获取锁、查询总调用次数、
     * 将数据写入Redis缓存，最后释放锁。
     */
    public void refreshCacheWithLock() {
        boolean isLocked = false;
        try {
            isLocked = distributedLock.tryLock(DistributedConstants.AI_COUNT_CNT_LOCK, 1, 20);
            if (!isLocked) {
                log.info("定时缓存刷新未获取锁");
                return;
            }
            log.info("定时缓存刷新已获取锁，开始刷入数据");
            Map<String, Long> totalCallCnt = this.getTotalCallCnt();
            redisClient.getRedisOps().opsForValue().set(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT, JSONObject.toJSONString(totalCallCnt), configs.getAiCallCntInputRedisTimeout(), TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.error("定时缓存刷新异常", e);
        }finally {
            distributedLock.unlock(DistributedConstants.AI_COUNT_CNT_LOCK);
        }

    }





}
