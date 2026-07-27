package cn.caijiajia.collectioncore.service.input;

import cn.caijiajia.collectioncore.common.req.InputItemRequest;
import cn.caijiajia.collectioncore.common.req.InputRequest;
import cn.caijiajia.collectioncore.common.resp.cycle.CustomerInfoVo;
import cn.caijiajia.collectioncore.common.resp.cycle.QICallRecordResponse;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderSelfParamRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.PushQualityOrderMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.QualityResultInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityResultInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderSelfParamRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsRecordRepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.feign.CollectionFeignClient;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InputService {

    @Autowired
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private QualityOrderInfoMapper qualityOrderInfoMapper;
    @Autowired
    private QualityOrderSelfParamRecordMapper selfParamRecordMapper;
    @Autowired
    private PushQualityOrderMapper qualityOrderMapper;
    @Autowired
    private QualityResultInfoMapper resultInfoMapper;
    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;
    @Autowired
    private PersonasFeignClient personasFeignClient;
    @Resource
    private AiSmsRecordRepository aiSmsRecordRepository;
    @Resource
    private Configs configs;
    @Autowired
    private CustomerContactFeignClientProxy contactFeignClientProxy;

    /**
     * 通过 uid 获取参数名称
     *
     * @param inputRequest 输入请求
     * @return 字符串
     */
    public String getParamNameByUid(InputRequest inputRequest){
        if(StringUtils.isBlank(inputRequest.getCallId())){
            return "无";
        }
        WorkPhoneCallRecord workPhoneCallRecord = getCallRecord(inputRequest.getCallId());
        if(Objects.isNull(workPhoneCallRecord) || StringUtils.isEmpty(workPhoneCallRecord.getUid())){
            return "无";
        }
        log.info("queryInfoByUid begin,uid[{}]", workPhoneCallRecord.getUid());
        CustomerInfoVo customerInfoVo = aresFeignClient.queryInfoByUid(workPhoneCallRecord.getUid());
        log.info("queryInfoByUid end,customerInfoVo[{}]", customerInfoVo);
        if(Objects.isNull(customerInfoVo) || StringUtils.isEmpty(customerInfoVo.getRuleCode())){
            return "无";
        }
        log.info("queryConstantConfigByRuleCode begin,ruleCode[{}]", customerInfoVo.getRuleCode());
        List<String> configRespList = collectionFeignClient.queryConstantConfigByRuleCode(customerInfoVo.getRuleCode());
        log.info("queryConstantConfigByRuleCode end,configRespList[{}]", configRespList);
        if(CollectionUtils.isEmpty(configRespList)){
            return "无";
        }
        return StringUtils.join(configRespList,",");
    }

    /**
     * 获取电话类型
     *
     * @param inputRequest 输入请求
     * @return 字符串
     */
    public String getPhoneType(InputRequest inputRequest){
        if(StringUtils.isBlank(inputRequest.getCallId())){
            return "无";
        }
        WorkPhoneCallRecord workPhoneCallRecord = getCallRecord(inputRequest.getCallId());
        if(Objects.isNull(workPhoneCallRecord) || StringUtils.isEmpty(workPhoneCallRecord.getCallId())){
            return "无";
        }
        log.info("queryPlcCallRecordByCallId begin,callId[{}]", workPhoneCallRecord.getCallId());
        QICallRecordResponse recordResponse = aresFeignClient.queryCallRecordByCallId(workPhoneCallRecord.getCallId());
        log.info("queryPlcCallRecordByCallId end,recordResponse[{}]", recordResponse);
        if(Objects.isNull(recordResponse) || StringUtils.isEmpty(recordResponse.getPhoneType())){
            return "无";
        }
        return recordResponse.getPhoneType();
    }

    /**
     * 获取通话记录
     *
     * @param callId 呼叫 ID
     * @return 工作电话通话记录
     */
    public WorkPhoneCallRecord getCallRecord(String callId){
        Condition<WorkPhoneCallRecord> condition =new Condition<>(WorkPhoneCallRecord.class);
        condition.and().andEqual(WorkPhoneCallRecord::getExternalCallId,callId)
                .andEqual(WorkPhoneCallRecord::getCallType,5);
        return workPhoneCallRecordMapper.findOne(condition);
    }

    /**
     * 获取电话代码
     *
     * @param inputRequest 输入请求
     * @return 字符串
     */
    public String getPhoneCode(InputRequest inputRequest){
        if(StringUtils.isBlank(inputRequest.getCallId())){
            return "无";
        }
        WorkPhoneCallRecord workPhoneCallRecord = getCallRecord(inputRequest.getCallId());
        if(Objects.isNull(workPhoneCallRecord) || StringUtils.isEmpty(workPhoneCallRecord.getCallId())){
            return "无";
        }
        log.info("getPhoneCodeParaphrase begin,callId[{}]", workPhoneCallRecord.getCallId());
        String phoneCode = collectionFeignClient.getPhoneCodeParaphrase(workPhoneCallRecord.getCallId());
        log.info("getPhoneCodeParaphrase end,phoneCodeParaphrase[{}]", phoneCode);
        if(StringUtils.isEmpty(phoneCode)){
            return "无";
        }
        return phoneCode;
    }

    /**
     * 查询 uid 为 complain
     *
     * @param inputRequest 输入请求
     * @return 整数
     */
    public Integer queryUidIsComplain(InputItemRequest inputRequest){
        Condition<QualityOrderInfo> condition =new Condition<>(QualityOrderInfo.class);
        condition.and().andEqual(QualityOrderInfo::getUnionPagePkValue,inputRequest.getUid());
        List<QualityOrderInfo> orderInfoList = qualityOrderInfoMapper.findAllByConditionHints(condition, new Hints().addSort("updated_at", Direction.DESC));
        if(CollectionUtils.isNotEmpty(orderInfoList)){
            List<String> orderNoList = orderInfoList.stream().map(QualityOrderInfo::getQualityOrderNo).collect(Collectors.toList());
            Condition<QualityOrderSelfParamRecord> paramRecordCondition =new Condition<>(QualityOrderSelfParamRecord.class);
            paramRecordCondition.and().andIn(QualityOrderSelfParamRecord::getQualityOrderNo,orderNoList)
                                      .andEqual(QualityOrderSelfParamRecord::getSelfParamCode,"Complaint_type");
            List<QualityOrderSelfParamRecord> paramRecordList = selfParamRecordMapper.findAllByCondition(paramRecordCondition);
            if(CollectionUtils.isNotEmpty(paramRecordList)){
                List<QualityOrderSelfParamRecord> selfParamRecordList = paramRecordList.stream().filter(record -> StringUtils.isNotBlank(record.getSelfParamInputValue())).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(selfParamRecordList)){
                    return 1;
                }
            }
            return 0;
        }
        return 0;
    }

    /**
     * 按数据 ID 查询会话
     *
     * @param qualityDataId 质量数据 ID
     * @return 字符串
     */
    public String querySessionByDataId(String qualityDataId) {
        if(StringUtils.isEmpty(qualityDataId)){
            return "/";
        }
        Condition<PushQualityOrder> condition=new Condition<>(PushQualityOrder.class);
        condition.and().andEqual(PushQualityOrder::getQualityDataId,qualityDataId);
        PushQualityOrder pushQualityOrder = qualityOrderMapper.findOne(condition);
        if(Objects.isNull(pushQualityOrder) || StringUtils.isEmpty(pushQualityOrder.getSession())){
            return "D#999";
        }
        return pushQualityOrder.getSession();
    }

    /**
     * 查询质量从 ID 开始
     *
     * @param qualityResultInfoId 质量结果信息 ID
     * @return 字符串
     */
    public String queryQualityStartById(String qualityResultInfoId){
        if(StringUtils.isEmpty(qualityResultInfoId)){
            return "/";
        }
        QualityResultInfo qualityResultInfo = resultInfoMapper.findByPrimaryKey(qualityResultInfoId);
        if(Objects.isNull(qualityResultInfo) || StringUtils.isEmpty(qualityResultInfo.getQualityStart())){
            return "D#999";
        }
        return qualityResultInfo.getQualityStart();
    }

    /**
     * 接听电话 自己 CNT 交流 码
     *
     * @param uid uid
     * @return 字符串
     */
    public String getCallsSelfCntAcYd(String uid) {
        String msg = ErrorResponseConstant.D_999;
        try {
            return String.valueOf(workPhoneCallRecordMapper.getCallsSelfCntAcYd(uid));
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return msg;
    }

    /**
     * 接电话 SELF CNT AC TD
     *
     * @param uid uid
     * @return 字符串
     */
    public String getCallsSelfCntAcTd(String uid) {
        String msg = ErrorResponseConstant.D_999;
        try {
            return String.valueOf(workPhoneCallRecordMapper.getCallsSelfCntAcTd(uid));
        } catch (Exception e) {
            log.error("error,uid:{}", uid, e);
        }
        return msg;
    }

    /**
     * 获取手动结果
     *
     * @param uid uid
     * @return 字符串
     */
    public String getToManualResult(String uid) {
        if(StringUtils.isEmpty(uid)){
            return "0";
        }
        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getDelFlag, 1)
                .andEqual(AiCallRecord::getUid,uid)
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andIn(AiCallRecord::getAnswerStatus, Lists.newArrayList("2","3","4"))
                .andNotIn(AiCallRecord::getCommunicationResult,Lists.newArrayList("TS","CLR"));
        long callRecordCount = aiCallRecordMapper.countByCondition(graphCondition);
        return String.valueOf(callRecordCount>0?1:0);
    }

    /**
     * 获取手机是自身
     *
     * @param uid   uid
     * @param phone 电话
     * @return 布尔
     */
    public Boolean getPhoneIsSelf(String uid, String phone) {
        QueryLatestForm queryLatestForm = new QueryLatestForm();
        queryLatestForm.setUids(Lists.newArrayList(uid));
        queryLatestForm.setQuerySystem("collectioncore");
        queryLatestForm.setUseScene("AI_CALL");
        Map<String, List<ConstactResponse>> stringListMap;
        if (configs.getCustomerCardSwitch() == 1) {
            stringListMap = contactFeignClientProxy.queryLatest(queryLatestForm);
        } else {
            stringListMap = personasFeignClient.queryLatest(queryLatestForm);
        }
        log.info("getPhoneIsSelf personasFeignClient.queryLatest req:{},response:{}", JSON.toJSONString(queryLatestForm), JSON.toJSONString(stringListMap));
        if (Objects.isNull(stringListMap)) {
            return null;
        }
        List<ConstactResponse> phoneList = stringListMap.get(uid);
        if (CollectionUtils.isEmpty(phoneList)) {
          return null;
        }
        ConstactResponse constactResponse = phoneList.stream().filter(item -> "PHONE_TYPE_REGISTER_PHONE".equals(item.getPhoneType())).findFirst().orElse(null);
        if (null == constactResponse || StringUtils.isBlank(constactResponse.getPhone())){
            return null;
        }
        return phone.equals(constactResponse.getPhone());

    }

    /**
     * AI 呼叫 CNT
     *
     * @param phone 电话
     * @return 字符串
     */
    public String aiCallCnt(String phone) {
        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiCallRecord::getMobile,phone);
        long callRecordCount = aiCallRecordMapper.countByCondition(graphCondition);
        return String.valueOf(callRecordCount);
    }

    /**
     * uid、手机号、当日的发送短信条数
     * @param uid uid
     * @param phone 手机号
     * @return 发送次数
     */
    public Map<String,Long> queryAiSmsSendCount(String uid, String phone) {
        return aiSmsRecordRepository.queryAiSmsSendCount(uid,phone);
    }
}
