package cn.caijiajia.collection.service;

import cn.caijiajia.callinfrastructure.common.resp.DuyanCallInfoResp;
import cn.caijiajia.callinfrastructure.feignclient.DuyanFeignClient;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.common.constant.*;
import cn.caijiajia.collection.common.req.ReductionAmtReq;
import cn.caijiajia.collection.common.req.TNQOrderReq;
import cn.caijiajia.collection.common.req.ThemisCaseJudgeReq;
import cn.caijiajia.collection.common.resp.ThemisCaseJudgeResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.FeatureKeyConf;
import cn.caijiajia.collection.converter.PlcPersonalContactConverter;
import cn.caijiajia.collection.dto.LoanInfoNewItemFeignV2Ext;
import cn.caijiajia.collection.dto.PlcPersonalContactResp;
import cn.caijiajia.collection.feign.CollectioncoreClient;
import cn.caijiajia.collection.form.req.SmsCountReq;
import cn.caijiajia.collection.form.resp.SmsCountResp;
import cn.caijiajia.collection.mapper.RealTimeOutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.themis.domain.AssetCaseInfoExample;
import cn.caijiajia.collection.themis.domain.LawCaseInfoExample;
import cn.caijiajia.collection.themis.mapper.AssetCaseInfoMapper;
import cn.caijiajia.collection.themis.mapper.LawCaseInfoMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.PriceFormatUtils;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanDetailReq;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.collectioncore.common.req.WorkPhoneSmsCountReq;
import cn.caijiajia.collectioncore.common.resp.AiCallCountResp;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneSmsCountResp;
import cn.caijiajia.collectioncore.feignclient.InputItemFeignClient;
import cn.caijiajia.collectioncore.feignclient.WorkPhoneFeignClient;
import cn.caijiajia.distributed.lock.core.constants.DistributedLockConstants;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.riskfeaturecube.common.req.FeatureReq;
import cn.caijiajia.riskfeaturecube.feignclient.RiskFeaturecubeFeignClient;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * The type Feature key service.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/15
 */
@Service
@Slf4j
public class FeatureKeyService {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Autowired
    private Configs configs;
    @Resource(name = "collectionRedisClient")
    private RedisClient redisClient;
    @Autowired
    private CollectioncoreClient collectioncoreClient;
    @Resource
    private PlcSmsRecordMapper plcSmsRecordMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcStopCollectionRecordMapper plcStopCollectionRecordMapper;
    @Resource
    private RealTimeOutsourcedCollectionRecordsMapper realTimeOutsourcedCollectionRecordsMapper;
//    @Autowired
//    private SipRecordMapper sipRecordMapper;
    @Autowired
    private DuyanFeignClient duyanFeignClient;
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Autowired
    private RiskFeaturecubeFeignClient riskFeaturecubeFeignClient;
    @Resource
    private PlcCaseFollowupRecordMapper plcCaseFollowupRecordMapper;
    @Resource
    private PlcPersonalContactMapper plcPersonalContactMapper;
    @Resource
    private PlcPhoneCodeMapper plcPhoneCodeMapper;
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private InputItemFeignClient inputItemFeignClient;
    @Autowired
    private LoanService loanService;
    @Resource
    private PlcCaseActionMapper plcCaseActionMapper;
    @Resource
    private LawCaseInfoMapper lawCaseInfoMapper;
    @Resource
    private AssetCaseInfoMapper assetCaseInfoMapper;
    @Resource
    private PlcMobileAccountMapper plcMobileAccountMapper;
    @Resource
    private PlcPersonalContactConverter plcPersonalContactConverter;
    @Resource
    private WorkPhoneFeignClient workPhoneFeignClient;
    @Resource
    private DistributedLock distributedLock;

    @Resource
    private PlcHeccRecordMapper plcHeccRecordMapper;
    /**
     * The constant PREFIX_KEY_GET_QUEUE_NAME_BY_USER_NAME.
     */
    public static final String PREFIX_KEY_GET_QUEUE_NAME_BY_USER_NAME = "collection.feature.queuename.";

    /**
     * Gets queue name by user name.
     *
     * @param userName the user name
     * @return the queue name by user name
     */
    public String getQueueNameByUserName(String userName) {
        try {
            if (StringUtils.isBlank(userName)) {
                return "/";
            }
            if (configs.getFeatureKeyConf().getFeatureKeyQueueNameRedisSwitch() == 1) {
                log.info("getQueueNameByUserName走缓存");
                return getQueueNameByUserNameFromRedis(userName);
            }
            String queueName = plcUserMapper.getQueueNameByUserName(userName);
            if (StringUtils.isNotEmpty(queueName)) {
                return queueName;
            }
        } catch (Exception e) {
            log.error("getQueueNameByUserName:{}", e);
        }
        return "D#999";
    }

    /**
     * Gets queue name by user name from redis.
     *
     * @param userName the user name
     * @return the queue name by user name from redis
     */
    public String getQueueNameByUserNameFromRedis(String userName) {
        String key = PREFIX_KEY_GET_QUEUE_NAME_BY_USER_NAME + userName;
        String queueName = redisClient.getRedisOps().opsForValue().get(key);
        if (StringUtils.isNotBlank(queueName)) {
            return queueName;
        }
        log.info("getQueueNameByUserNameFromRedis,未查询到缓存，走db userName:{}",userName);
        //未查询到缓存，走db
        queueName = plcUserMapper.getQueueNameByUserName(userName);
        if (StringUtils.isBlank(queueName)) {
            queueName = "D#999";
        }
        redisClient.getRedisOps()
                .opsForValue()
                .set(key, queueName, configs.getFeatureKeyConf().getFeatureKeyQueueNameRedisExpireTime(), TimeUnit.HOURS);
        return queueName;
    }

    /**
     * Query connect count by uid map.
     *
     * @param uid the uid
     * @return the map
     */
    public Map<String, Long> queryConnectCountByUid(String uid) {
        return collectioncoreClient.queryConnectCountByUid(uid);
    }

    /**
     * Gets item value v 2.
     *
     * @param uid the uid
     * @return the item value v 2
     */
    public String getItemValueV2(String uid) {
        return collectioncoreClient.getItemValueV2(uid);
    }

    /**
     * 工作手机短信发送量
     *
     * @param userId userId
     * @param start  start
     * @param end    end
     * @return String work phone send msg count
     */
    public String getWorkPhoneSendMsgCount(String userId, Date start, Date end) {
        try {
            // D#999时，不查询
            if (CollectionConstants.DEFAULT_ERROR.equals(userId)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            if (StringUtils.isBlank(userId)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            Long count = plcSmsRecordMapper.selectWorkPhoneSendMsgCount(Long.parseLong(userId), start, end);
            if (count == 0) {
                return CollectionConstants.N;
            }
            return String.valueOf(count);
        } catch (Exception e) {
            log.warn("getWorkPhoneSendCount，userId:{}", userId, e);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 短信发送量
     *
     * @param req req
     * @return String sms send count
     */
    public SmsCountResp getSmsSendCount(SmsCountReq req) {
        Long userId = req.getUserId();
        String channel = req.getChannel();
        TimeRange timeRange = req.getTimeRange();
        // 计算起止时间
        Date start = null;
        Date end = null;
        switch (timeRange) {
            case TODAY:
                Date now = new Date();
                start = DateUtils.getTimeAtStartOfDay(now);
                end = DateUtils.getTimeAtEndOfDay(now);
                break;
            case LATEST:
                Integer time = req.getTime();
                if (time == null) {
                    // default
                    time = 1;
                }
                ChronoUnit timeUnit = req.getTimeUnit();
                if (timeUnit == null) {
                    // default
                    timeUnit = ChronoUnit.MINUTES;
                }
                start = DateUtils.localDateTime2Date(LocalDateTime.now().minus(time, timeUnit));
                end = new Date();
                break;
        }
        // 统计
        SmsCountResp resp = new SmsCountResp();
        Long smsCount = plcSmsRecordMapper.countSmsSend(userId, channel, start, end);
        resp.setSmsCount(smsCount);
        return resp;
    }

    /**
     * Gets stop dif day.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the stop dif day
     */
    public Integer getStopDifDay(String uid, String phone) {
        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        if (StringUtils.isNotBlank(caseNumber)) {
            return plcStopCollectionRecordMapper.selectMaxStopEndDateDiff(caseNumber, phone);
        }
        return null;
    }

    /**
     * 获取Uid分案时间
     *
     * @param uid uid
     * @return String current distribute time
     */
    public String getCurrentDistributeTime(String uid) {
        Date distributeTime = plcCaseInfoRecordMapper.selectDistributeTimeByUid(uid);
        if (distributeTime == null) {
            return null;
        }
        return DateUtils.convert2Str(distributeTime, DateUtils.YMD2);
    }

    /**
     * 获取老平台客户当日转人工拨号结果
     *
     * @param uid uid
     * @return int real time out count by uid
     */
    public int getRealTimeOutCountByUid(String uid) {
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        int count = realTimeOutsourcedCollectionRecordsMapper.countByUidAndTime(uid, start, end);
        return count > 0 ? 1 : 0;
    }

    /**
     * 获取老平台AI外呼次数（老平台）
     *
     * @param contactMobile contactMobile
     * @return int real time out count by contact mobile
     */
    public int getRealTimeOutCountByContactMobile(String contactMobile) {
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        return realTimeOutsourcedCollectionRecordsMapper.countByContactMobileAndTime(contactMobile, start, end);
    }

    /**
     * 客户维度单个模版单个号码发送短信次数
     * 模板和号码可以为空
     *
     * @param uid          uid
     * @param phone        phone
     * @param templateCode templateCode
     * @param start        the start
     * @param end          the end
     * @return Long msg send count
     */
    public String getMsgSendCount(String uid, String phone, String templateCode, Date start, Date end) {
        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        if (StringUtils.isBlank(caseNumber)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        try {
            Long msgSendCount = plcSmsRecordMapper.getMsgSendCount(caseNumber, phone, templateCode, start, end);
            return String.valueOf(msgSendCount);
        } catch (Exception e) {
            log.error("getMsgSendCount error，uid:{},{}", uid, e.getMessage());
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 获取当日AI转人工案量
     *
     * @return String ai to man cnt cache
     * @throws InterruptedException the interrupted exception
     */
    public String getAiToManCntCache() throws InterruptedException {
        // 当前开始～结束
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        // 配置开关
        FeatureKeyConf featureKeyConf = configs.getFeatureKeyConf();
        if (CommonFlag.NO.getCodeIntValue().equals(featureKeyConf.getFeatureKeyAiToManCntRedisSwitch())) {
            // 从DB查询
            return this.getAiToManCnt(start, end);
        }
        // 查询缓存
        String cacheKey = RedisConstants.AI_TO_MAN_CNT;
        String aiCnt = redisClient.getRedisOps().opsForValue().get(cacheKey);
        if (StringUtils.isNotBlank(aiCnt)) {
            return aiCnt;
        }
        // 加锁
        String lockKey = DistributedLockConstant.AI_TO_MAN_CNT_LOCK;
        boolean isLock = distributedLock.tryLock(lockKey, 1L, DistributedLockConstants.LOCK_TIMEOUT);
        // 是否加锁成功
        if (isLock) {
            try {
                // 再次查询缓存
                aiCnt = redisClient.getRedisOps().opsForValue().get(cacheKey);
                if (StringUtils.isNotBlank(aiCnt)) {
                    return aiCnt;
                }
                Integer aiToManCntRedisExpireTime = featureKeyConf.getFeatureKeyAiToManCntRedisExpireTime();
                // 从db查询
                log.info("getAiToManCnt from db");
                aiCnt = this.getAiToManCnt(start, end);
                // 设置缓存过期时间
                // 当前时间+缓存过期秒
                Date expireAt = DateUtils.localDateTime2Date(LocalDateTime.now().plusSeconds(aiToManCntRedisExpireTime));
                // 缓存过期时间不能超过当天结束时间
                expireAt = expireAt.getTime() > end.getTime() ? end : expireAt;
                // 放入缓存
                redisClient.getRedisOps().opsForValue().set(cacheKey, aiCnt);
                // 设置过期时间
                redisClient.getRedisOps().expireAt(cacheKey, expireAt);
                return aiCnt;
            } catch (Exception e) {
                log.error("get ai cnt error", e);
                return CollectionConstants.DEFAULT_ERROR;
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        log.warn("get ai cnt lock fail");
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 获取当日AI转人工案量
     *
     * @param start the start
     * @param end   the end
     * @return String ai to man cnt
     */
    public String getAiToManCnt(Date start, Date end) {
        // 实时转人工案件
        Set<String> realTimeCaseNumberList = plcCaseInfoRecordMapper.getAiToManRealTimeCnt(start, end);
        // 离线转人工案件
        Set<String> offlineCaseNumberList = plcCaseInfoRecordMapper.getAiToManOfflineCnt(start, end);
        // 合并
        realTimeCaseNumberList.addAll(offlineCaseNumberList);
        // 返回数量
        return String.valueOf(realTimeCaseNumberList.size());
    }

    /**
     * 当日已发送的通知中心短信数量
     *
     * @param uid   the uid
     * @param phone the phone
     * @return original send count
     */
    public String getOriginalSendCount(String uid, String phone) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        Long sendCount = plcSmsRecordMapper.getSendCount(caseInfo.getCaseNumber(), phone, CollectionConstants.ORIGINAL);
        return String.valueOf(sendCount);
    }

    /**
     * 当日已发送的工作手机短信数量
     *
     * @param uid   the uid
     * @param phone the phone
     * @return ao chuang send count
     */
    public String getAoChuangSendCount(String uid, String phone) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        Long sendCount = plcSmsRecordMapper.getSendCount(caseInfo.getCaseNumber(), phone, CollectionConstants.AO_CHUANG);
        return String.valueOf(sendCount);
    }

    /**
     * Gets release code by source.
     *
     * @param callId the call id
     * @param source the source
     * @return the release code by source
     */
    public String getReleaseCodeBySource(String callId, String source) {
        //亿讯挂断方
        if(StringUtils.equals(CollectionConstants.DUYAN, source)){
            //度言挂断方   REMOTE：客户，LOCAL：坐席
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
            if (Objects.isNull(plcCallRecord)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            DuyanCallInfoResp duyanCallInfo = duyanFeignClient.getDuyanCallInfo(plcCallRecord.getCallUuid());
            if (Objects.isNull(duyanCallInfo)) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            String hangUpBy = duyanCallInfo.getHangUpBy();
            if(StringUtils.equals(CollectionConstants.REMOTE, hangUpBy)){
                return "客户挂机";
            }else if(StringUtils.equals(CollectionConstants.LOCAL, hangUpBy)){
                return "坐席挂机";
            }else{
                return "其他";
            }
        }else if(StringUtils.equals(CollectionConstants.HECC, source)){
            PlcHeccRecord plcHeccRecord = plcHeccRecordMapper.getRecordByCallId(callId);
            if(plcHeccRecord==null||StringUtils.isBlank(plcHeccRecord.getHangUp())){
                return CollectionConstants.DEFAULT_ERROR;
            }
            if(StringUtils.equals(CollectionConstants.REMOTE, plcHeccRecord.getHangUp())){
                return "客户挂机";
            }else if(StringUtils.equals(CollectionConstants.LOCAL, plcHeccRecord.getHangUp())){
                return "坐席挂机";
            }else{
                return "其他";
            }
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 工作手机获取当天拨打次数
     *
     * @param uid uid
     * @return String string
     */
    public String countPersonalContactSelfRelation(String uid) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        LocalDateTime localDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(0, 0, 0)).minusDays(14);
        String caseNumber = caseInfo.getCaseNumber();
        Date time = DateUtils.localDateTime2Date(localDateTime);
        List<String> contValueList = plcPersonalContactMapper.selectContValueSelfRelation(caseNumber, time);
        if (CollectionUtils.isEmpty(contValueList)) {
            return "0";
        }
        List<String> historyContValueList = plcPersonalContactMapper.selectContValueByParam(caseNumber, time, contValueList);
        if (!CollectionUtils.isEmpty(historyContValueList)) {
            contValueList.removeAll(historyContValueList);
        }
        return String.valueOf(contValueList.size());
    }

    /**
     * 工作手机获取当天拨打次数
     *
     * @param event the event
     * @param key   the key
     * @param phone phone
     * @return String feature cube event count
     */
    public String getFeatureCubeEventCount(String event, String key, String phone) {
        FeatureReq req = this.buildFeatureReq(event, phone, true, this.getParam(phone));
        Map<String, Object> featureInput;
        try {
            featureInput = riskFeaturecubeFeignClient.getByEventConfig(req);
        } catch (Exception e) {
            log.error("invoke riskfeaturecube error", e);
            return CollectionConstants.DEFAULT_ERROR;
        }
        Object count = featureInput.get(key);
        if (count == null) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        return count.toString();
    }

    /**
     * 构建特征输入项req
     *
     * @param event    event
     * @param uid      uid
     * @param absolute absolute
     * @param param    param
     * @return FeatureReq
     */
    private FeatureReq buildFeatureReq(String event, String uid, Boolean absolute, Map<String, Object> param) {
        return FeatureReq.builder()
                .eventName(event)
                .uid(uid)
                .absolute(absolute)
                .params(param)
                .build();
    }

    /**
     * 设置电话号码参数
     *
     * @param phone phone
     */
    private Map<String, Object> getParam(String phone) {
        Map<String, Object> param = Maps.newHashMap();
        param.put("phone", phone);
        return param;
    }

    /**
     * Gets through amount.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the through amount
     */
    public String getThroughAmount(String uid, String phone) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        Long throughAmount = plcCallRecordMapper.getThroughAmount(caseInfo.getCaseNumber(), phone);
        return String.valueOf(throughAmount);
    }

    /**
     * Gets new flag.
     *
     * @param uid the uid
     * @return the new flag
     */
    public String getNewFlag(String uid) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUidAndCollectionStatus(uid, "入催");
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        return StringUtils.isNotBlank(caseInfo.getNewFlag()) ? caseInfo.getNewFlag() : "";
    }

    /**
     * Gets out bound count.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the out bound count
     */
    public String getOutBoundCount(String uid, String phone) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        Long outBoundCount = plcCallRecordMapper.getOutBoundCount(caseInfo.getCaseNumber(), phone);
        return String.valueOf(outBoundCount);
    }

    /**
     * Gets phone code list.
     *
     * @param uid   the uid
     * @param phone the phone
     * @return the phone code list
     */
    public String getPhoneCodeList(String uid, String phone) {
        List<Map<String, Object>> res = Lists.newArrayList();
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return errorResult();
        }
        List<PlcCaseFollowupRecord> followupRecordList = plcCaseFollowupRecordMapper.getPhoneCodeList(caseInfo.getCaseNumber(), phone);
        //查询不到电话码
        if (CollectionUtils.isEmpty(followupRecordList)) {
            return errorResult();
        }
        List<String> codeList = followupRecordList.stream().map(PlcCaseFollowupRecord::getPhoneCode).collect(Collectors.toList());
        List<PlcPhoneCode> plcPhoneCodeList = plcPhoneCodeMapper.findByPhoneCode(codeList);
        Map<String, String> phoneCodeMap = plcPhoneCodeList.stream()
                .collect(Collectors.toMap(k -> k.getTelephoneCode(), v -> v.getPhoneCodeParaphrase(), (v1, v2) -> v1));
        //组装数据
        for (int i = 0; i < followupRecordList.size(); i++) {
            PlcCaseFollowupRecord caseFollowupRecord = followupRecordList.get(i);
            Map<String, Object> phoneCodeParaphrase = new HashMap<>(3);
            String paraphrase = StringUtils.isNotBlank(phoneCodeMap.get(caseFollowupRecord.getPhoneCode())) ?
                    phoneCodeMap.get(caseFollowupRecord.getPhoneCode()) : CollectionConstants.DEFAULT_ERROR;
            phoneCodeParaphrase.put(CollectionConstants.CODE, paraphrase);
            phoneCodeParaphrase.put(CollectionConstants.VAL, i + 1);
            if (StringUtils.isBlank(caseFollowupRecord.getCallId())) {
                phoneCodeParaphrase.put(CollectionConstants.LENGTH, CollectionConstants.DEFAULT_ERROR);
                res.add(phoneCodeParaphrase);
                continue;
            }
            String talkLength = plcCallRecordMapper.getTalkLengthByCallId(caseFollowupRecord.getCallId());
            if (StringUtils.isBlank(talkLength)) {
                phoneCodeParaphrase.put(CollectionConstants.LENGTH, CollectionConstants.DEFAULT_ERROR);
                res.add(phoneCodeParaphrase);
                continue;
            }
            phoneCodeParaphrase.put(CollectionConstants.LENGTH, talkLength);
            res.add(phoneCodeParaphrase);
        }
        return JSONObject.toJSONString(res);
    }

    /**
     * Error result string.
     *
     * @return the string
     */
    public String errorResult(){
        List<Map<String, Object>> res = Lists.newArrayList();
        Map<String, Object> phoneCodeParaphrase = new HashMap<>(3);
        phoneCodeParaphrase.put(CollectionConstants.CODE, CollectionConstants.DEFAULT_ERROR);
        phoneCodeParaphrase.put(CollectionConstants.VAL, 0);
        phoneCodeParaphrase.put(CollectionConstants.LENGTH, CollectionConstants.DEFAULT_ERROR);
        res.add(phoneCodeParaphrase);
        return JSONObject.toJSONString(res);
    }

    /**
     * 是否首期逾期接口
     *
     * @param uid        uid
     * @param tenantCode tenantCode
     * @return String string
     */
    public String firstInstallmentOverdue(String uid, String tenantCode) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        List<String> loanNoList = plcLoanInfoMapper.selectLoanByCaseNumber(caseInfo.getCaseNumber(), tenantCode);
        if (CollectionUtils.isEmpty(loanNoList)) {
            return CommonFlag.NO.getDesc();
        }
        LoanDetailReq req = new LoanDetailReq();
        req.setLoanNoList(loanNoList);
        req.setTenantCode(tenantCode);
        LoanResp loanResp = collectionChannelFeignClient.getLoanDetailList(req);
        if (loanResp == null) {
            return CommonFlag.NO.getDesc();
        }
        List<LoanVO> loanVOList = loanResp.getLoanVOList();
        if (CollectionUtils.isEmpty(loanVOList)) {
            return CommonFlag.NO.getDesc();
        }
        boolean firstInstallmentOverdue = loanVOList.stream().anyMatch(loanVO -> {
            List<LoanStageVO> loanStageVOList = loanVO.getLoanStageVOList();
            if (CollectionUtils.isEmpty(loanStageVOList)) {
                return false;
            }
            Optional<LoanStageVO> loanStageVoOptional = loanStageVOList.stream().filter(stage -> CollectionConstants.ONE.equals(stage.getStageNo())).findFirst();
            if (loanStageVoOptional.isPresent()) {
                LoanStageVO loanStageVO = loanStageVoOptional.get();
                String termStatus = loanStageVO.getTermStatus();
                return TermStatus.O.name().equals(termStatus);
            }
            return false;
        });
        return firstInstallmentOverdue ? CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc();
    }

    /**
     * Get notary overdue order execute num by uid string.
     *
     * @param uid the uid
     * @return the string
     */
    public String getNotaryOverdueOrderExecuteNumByUid(String uid){
        //根据uid获取所有的订单

        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanService.getLoanInfo(uid);
        List<String> orderList = tnqBillRespFeignV2.getLoanList().stream().filter(loanVO -> (loanVO.getOverDueDays()!=null && loanVO.getOverDueDays()>0)).map(loanVO->loanVO.getBillNo()).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(orderList)){
            return "0";
        }
        int orderSize = orderList.size();

        int execNum = plcCaseInfoMapper.getNotaryOverdueOrderExecuteNum(orderList);
        if(execNum==0){
            return "0";
        }else if(orderSize==execNum){
            return "2";
        }else {
            return "1";
        }




    }

    /**
     * 通过不同场景查询，该客户手工+AI当日接通/外呼总次数
     *
     * @param uid        uid
     * @param caseNumber 客户号
     * @param scene      场景
     * @return String string
     * @throws ExecutionException   the execution exception
     * @throws InterruptedException the interrupted exception
     */
    public String countAiAndManualCallByScene(String uid, String caseNumber, String scene) throws ExecutionException, InterruptedException {
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(caseNumber)) {
            return CollectionConstants.DEFAULT_ERROR;
        } else {
            if (StringUtils.isBlank(uid)) {
                uid = plcCaseInfoMapper.getCaseUid(caseNumber);
            }
            if (StringUtils.isBlank(caseNumber)) {
                caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
            }
        }
        // r_collection_r_man_call_count
        if (FeatureKeyCallScene.man_call_count.name().equals(scene)) {
            // 手工本人当日外呼总次数
            Date now = new Date();
            Date start = DateUtils.getTimeAtStartOfDay(now);
            Date end = DateUtils.getTimeAtEndOfDay(now);
            Long count = plcCallRecordMapper.countManCallByCaseNumber(caseNumber, false, start, end);
            return count.toString();
        }
        // r_collection_r_ai_and_man_call_count
        if (FeatureKeyCallScene.ai_and_man_call_count.name().equals(scene)) {
            return this.getAiAndManualCallCount(uid, caseNumber);
        }
        // r_collection_r_ai_and_man_call_ans_count
        if (FeatureKeyCallScene.ai_and_man_call_ans_count.name().equals(scene)) {
            return this.getAiAndManualCallAnsCount(uid, caseNumber);
        }
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 查询该客户手工+AI本人当日外呼总次数
     *
     * @param uid        uid
     * @param caseNumber 客户号
     * @return String
     */
    private String getAiAndManualCallCount(String uid, String caseNumber){
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        AiCallCountResp aiCallCountResp = inputItemFeignClient.getAiCallCount(uid, "PHONE_TYPE_REGISTER_PHONE");
        Long  manualCallCount =  plcCallRecordMapper.countManCallByCaseNumber(caseNumber, false, start, end);
        Long aiCallCount = aiCallCountResp == null || aiCallCountResp.getCallCount() == null ? null : Long.valueOf(aiCallCountResp.getCallCount());
        return this.addNumber(aiCallCount, manualCallCount);
    }

    /**
     * 查询该客户手工+AI本人当日接通总次数
     *
     * @param uid        uid
     * @param caseNumber 客户号
     * @return String
     */
    private String getAiAndManualCallAnsCount(String uid, String caseNumber)  {
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        AiCallCountResp aiCallCountResp =inputItemFeignClient.getAiCallCount(uid, "PHONE_TYPE_REGISTER_PHONE");
        Long manualCallCount =plcCallRecordMapper.countManCallByCaseNumber(caseNumber, true, start, end);
        Long aiCallCount = aiCallCountResp == null || aiCallCountResp.getConnectedCount() == null ? null : Long.valueOf(aiCallCountResp.getConnectedCount());
        return this.addNumber(aiCallCount, manualCallCount);
    }

    /**
     * addNumber
     *
     * @param nums nums
     * @return String
     */
    private String addNumber(Long... nums) {
        long total = 0;
        for (Long num : nums) {
            if (num == null) {
                return CollectionConstants.DEFAULT_ERROR;
            }
            total += num;
        }
        return Long.toString(total);
    }

    /**
     * 获取线路前缀
     *
     * @param callId callId
     * @return String phone circuit prefix
     */
    public String getPhoneCircuitPrefix(String callId) {
        String phoneCircuitPrefix = plcCallRecordMapper.selectPhoneCircuitPrefixByCallId(callId);
        if (StringUtils.isBlank(phoneCircuitPrefix)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        return phoneCircuitPrefix;
    }

    /**
     * 获取loanCore订单信息并添加二级渠道
     *
     * @param billReq the bill req
     * @return List<LoanInfoNewItemFeignV2Ext> list
     */
    public List<LoanInfoNewItemFeignV2Ext> getLoanCoreDataWithChannelLv2Name(TNQBillReqFeign billReq){
        return loanService.getLoanCoreDataWithChannelLv2Name(billReq);
    }

    /**
     * 获取最近几天行动码列表
     *
     * @param customerNo the customer no
     * @param latestDays the latest days
     * @return List<String> list
     */
    public List<String> getCaseActionCodes(String customerNo, Integer latestDays){
        List<String> actionCodes = plcCaseActionMapper.getCaseAction(customerNo, latestDays);
        return actionCodes;
    }

    /**
     * 获取联系人信息
     *
     * @param uid the uid
     * @return List<PlcPersonalContactResp> list
     */
    public List<PlcPersonalContactResp> getPersonalContact(String uid){
        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        if(StringUtils.isBlank(caseNumber)){
            return null;
        }
        List<PlcPersonalContact> personalContact = plcPersonalContactMapper.getPersonalContact(caseNumber);
        if(CollectionUtils.isEmpty(personalContact)){
            return null;
        }
        return personalContact.stream().map(e -> plcPersonalContactConverter.plcPersonalContact2PlcPersonalContactResp(e)).collect(Collectors.toList());
    }

    /**
     * 查询客户名下在催订单的交易流水信息
     *
     * @param tnqOrderReq 包含客户UID和订单状态等查询条件的请求对象
     * @return 返回一个包含订单交易信息的列表 ，如果查询不到任何信息则返回空列表
     */
    public List<LoanOrderItemFeign> getCollectionTnqOrder(TNQOrderReq tnqOrderReq) {
        List<LoanOrderItemFeign> loanOrderItemFeignList = new ArrayList<>();
        if (StringUtils.isBlank(tnqOrderReq.getUid())) {
            return loanOrderItemFeignList;
        }
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(tnqOrderReq.getUid());

        if (Objects.isNull(caseInfo)) {
            return loanOrderItemFeignList;
        }
        // 查shuhe在催订单
        List<String> loanNoList = plcLoanInfoMapper.selectLoanByCaseNumber(caseInfo.getCaseNumber(), "shuhe");
        if (CollectionUtils.isEmpty(loanNoList)) {
            return loanOrderItemFeignList;
        }
        TNQOrderRespFeign tnqOrderRespFeign = loanService.tnqOrder(loanNoList, tnqOrderReq.getOrderType(), tnqOrderReq.getOrderStatus());
        return Objects.isNull(tnqOrderRespFeign) ? loanOrderItemFeignList : tnqOrderRespFeign.getOrderList();
    }

    /**
     * 当日已发送的云短信数量
     *
     * @param uid   the uid
     * @param phone the phone
     * @return cloud sms send count
     */
    public String getCloudSmsSendCount(String uid, String phone) {
        PlcCaseInfo caseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (Objects.isNull(caseInfo)) {
            return CollectionConstants.DEFAULT_ERROR;
        }
        Long sendCount = plcSmsRecordMapper.getCloudSmsSendCount(caseInfo.getCaseNumber(), phone, "AOCHUANG_CLOUD");
        return String.valueOf(sendCount);
    }

    /**
     * 当日队列和职场已使用普通/特殊减免额度
     *
     * @param req req
     * @return String
     */
    public String getReductionAmt(ReductionAmtReq req) throws InterruptedException {
        Long userId = req.getUserId();
        String uid = req.getUid();
        String adjustType = req.getAdjustType();
        // 获取职场
        String jobMarket = plcUserMapper.selectJobMarketByUserId(userId);
        // 获取Uid对应的规则码
        String ruleCode = plcCaseInfoMapper.selectRuleCodeByUid(uid);
        // 当日
        Date now = new Date();
        Date start = DateUtils.getTimeAtStartOfDay(now);
        Date end = DateUtils.getTimeAtEndOfDay(now);
        // 配置开关
        FeatureKeyConf featureKeyConf = configs.getFeatureKeyConf();
        if (CommonFlag.NO.getCodeIntValue().equals(featureKeyConf.getFeatureKeyReductionAmtSumRedisSwitch())) {
            // 从DB查询
            return this.getReductionAmtSum(adjustType, ruleCode, jobMarket, start, end);
        }
        // 查询缓存
        String cacheKey = RedisConstants.REDUCTION_AMT_SUM + adjustType + ":" + ruleCode + ":" + jobMarket;
        String cacheValue = redisClient.getRedisOps().opsForValue().get(cacheKey);
        if (StringUtils.isNotBlank(cacheValue)) {
            log.debug("cache hit,ruleCode:{},jobMarket:{},cacheValue:{}", ruleCode, jobMarket, cacheValue);
            return cacheValue;
        }
        // 加锁
        String lockKey = DistributedLockConstant.REDUCTION_AMT_SUM_LOCK + adjustType + ":" + ruleCode + ":" + jobMarket;
        boolean isLock = distributedLock.tryLock(lockKey, 1L, DistributedLockConstants.LOCK_TIMEOUT);
        // 是否加锁成功
        if (!isLock) {
            log.warn("get reduction cacheValue cnt lock fail");
            return CollectionConstants.DEFAULT_ERROR;
        }
        try {
            // 再次查询缓存
            cacheValue = redisClient.getRedisOps().opsForValue().get(cacheKey);
            if (StringUtils.isNotBlank(cacheValue)) {
                log.debug("cache hit,ruleCode:{},jobMarket:{},cacheValue:{}", ruleCode, jobMarket, cacheValue);
                return cacheValue;
            }
            // get from db
            cacheValue = this.getReductionAmtSum(adjustType, ruleCode, jobMarket, start, end);
            // 设置缓存过期时间
            // 当前时间+缓存过期秒
            Integer expireTime = featureKeyConf.getFeatureKeyReductionAmtSumExpireTime();
            Date expireAt = DateUtils.localDateTime2Date(LocalDateTime.now().plusSeconds(expireTime));
            // 缓存过期时间不能超过当天结束时间
            expireAt = expireAt.getTime() > end.getTime() ? end : expireAt;
            // 放入缓存
            redisClient.getRedisOps().opsForValue().set(cacheKey, cacheValue);
            // 设置过期时间
            redisClient.getRedisOps().expireAt(cacheKey, expireAt);
            return cacheValue;
        } catch (Exception e) {
            log.error("get ai cnt error", e);
            return CollectionConstants.DEFAULT_ERROR;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 根据参数，统计减免已用额度
     *
     * @param ruleCode   规则码
     * @param jobMarket  职场
     * @param adjustType 调整分类
     * @param start      开始
     * @param end        结束
     * @return String
     */
    private String getReductionAmtSum(String adjustType, String ruleCode, String jobMarket, Date start, Date end) {
        // 获取对应规则码下所有案件、职场下所有人 发起的对应减免金额
        Integer amtInt = plcCaseInfoMapper.sumAmtByParam(ruleCode, jobMarket, adjustType, start, end);
        if (amtInt == null) {
            return "0";
        }
        // 分转元
        return PriceFormatUtils.getStringFormatValue(amtInt, true);
    }

    /**
     * 是否themis系统案件
     *
     * @param req req
     * @return ThemisCaseJudgeResp
     */
    public ThemisCaseJudgeResp isThemisCase(ThemisCaseJudgeReq req) {
        // 响应
        ThemisCaseJudgeResp resp = new ThemisCaseJudgeResp();
        String uid = req.getUid();
        // 是否是法诉案件
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        lawCaseInfoExample.createCriteria().andUidEqualTo(uid);
        int count = lawCaseInfoMapper.countByExample(lawCaseInfoExample);
        if (count > 0) {
            resp.setResult(true);
            return resp;
        }
        // 是否是委外案件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria().andUidEqualTo(uid);
        count = assetCaseInfoMapper.countByExample(assetCaseInfoExample);
        if (count > 0) {
            resp.setResult(true);
            return resp;
        }
        resp.setResult(false);
        return resp;
    }

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param devicePhone SIM卡号
     * @return String
     * @throws InterruptedException e
     */
    public String getWorkPhoneSmsTodayCount(String devicePhone) throws InterruptedException {
        // 配置开关
        FeatureKeyConf featureKeyConf = configs.getFeatureKeyConf();
        if (CommonFlag.NO.getCodeIntValue().equals(featureKeyConf.getFeatureKeyWorkPhoneSmsCntRedisSwitch())) {
            // 从DB查询
            return this.getWorkPhoneSmsTodayCountDb(devicePhone);
        }
        // 查询缓存
        String cacheKey = RedisConstants.WORK_PHONE_SMS_TODAY_COUNT + devicePhone;
        String count = redisClient.getRedisOps().opsForValue().get(cacheKey);
        if (StringUtils.isNotBlank(count)) {
            // 返回
            return count;
        }
        // 加锁
        String lockKey = DistributedLockConstant.WORK_PHONE_SMS_TODAY_COUNT_LOCK + devicePhone;
        boolean isLock = distributedLock.tryLock(lockKey, 1L, DistributedLockConstants.LOCK_TIMEOUT);
        // 是否加锁成功
        if (isLock) {
            try {
                // 再次查询缓存
                count = redisClient.getRedisOps().opsForValue().get(cacheKey);
                if (StringUtils.isNotBlank(count)) {
                    // 返回
                    return count;
                }
                // 查询DB
                count = this.getWorkPhoneSmsTodayCountDb(devicePhone);
                // 放入缓存
                redisClient.getRedisOps().opsForValue().set(cacheKey, count);
                // 设置过期时间
                redisClient.getRedisOps().expire(cacheKey, featureKeyConf.getFeatureKeyWorkPhoneSmsCntExpireTime(), TimeUnit.SECONDS);
                // 返回
                return count;
            } catch (Exception e) {
                log.error("get work phone sms cnt error", e);
                return CollectionConstants.DEFAULT_ERROR;
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        // 返回
        log.warn("get work phone sms cnt error");
        return CollectionConstants.DEFAULT_ERROR;
    }

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param devicePhone SIM卡号
     * @return String
     */
    private String getWorkPhoneSmsTodayCountDb(String devicePhone) {
        // 查询SIM卡号对应的账号
        String mobileAccount = plcMobileAccountMapper.selectMobileAccountByMobileNumber(devicePhone);
        // 查询账号对应的手机号
        WorkPhoneSmsCountReq req = new WorkPhoneSmsCountReq();
        req.setDevicePhone(devicePhone);
        req.setUserName(mobileAccount);
        WorkPhoneSmsCountResp workPhoneSmsCountResp = workPhoneFeignClient.getWorkPhoneSmsTodayCount(req);
        if (workPhoneSmsCountResp == null) {
            return "0";
        }
        String count = workPhoneSmsCountResp.getCount();
        return StringUtils.isBlank(count) ? "0" : count;
    }
}