package cn.caijiajia.collectioncore.service;

import cn.caijiajia.collectioncore.common.resp.BpmDataResp;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.AiCallAudioCallbackBo;
import cn.caijiajia.collectioncore.domain.bo.AiCallReportCallbackBo;
import cn.caijiajia.collectioncore.domain.bo.CallRecordCallBackBo;
import cn.caijiajia.collectioncore.domain.bo.QualityViolationResultMq;
import cn.caijiajia.collectioncore.domain.constants.BpmInfoConfConst;
import cn.caijiajia.collectioncore.domain.enums.BpmProcessKeyEunm;
import cn.caijiajia.collectioncore.domain.enums.QualityBpmStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.QualityOrderStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.*;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiTaskRecordLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskRecordLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.*;
import cn.caijiajia.collectioncore.producer.QualityResultInfoProducer;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wdy
 * @date 2022-03-03
 */
@Service
@Slf4j
public class ConsumerMsgService {

    @Resource
    private QualityOrderInfoMapper orderInfoMapper;
    @Resource
    private QualityOrderIllegalItemRecordMapper itemRecordMapper;
    @Resource
    private QualityOrderFlowRecordMapper flowRecordMapper;
    @Autowired
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    @Autowired
    private InnerssoVoFeignClient innerssoVoFeignClient;
    @Resource
    private QualityIllegalItemDefineMapper qualityIllegalItemDefineMapper;
    @Resource
    private QualityOrderSelfParamRecordMapper qualityOrderSelfParamRecordMapper;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private QualityResultInfoProducer qualityResultInfoProducer;
    @Resource
    private AiTaskRecordLogMapper aiTaskRecordLogMapper;


    public void processBpmMsg(Map<String, Object> msg) {
        String sfwg = null;
        String operator;
        String operatorId;
        JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(msg));
        if (Objects.isNull(object)) {
            log.error("bpm消息数据返回为空");
            return;
        }
        //工单状态
        String bpmStatus = object.getString(BpmInfoConfConst.BPM_STATUS);
        if (StringUtils.isEmpty(bpmStatus)) {
            bpmStatus = object.getString("STATUS");
        }
        //工单号
        String bpmProcessNo = object.getString(BpmInfoConfConst.BPM_ORDER_NO);
        String processKey = object.getString(BpmInfoConfConst.PROCESS_KEY);
        if (StringUtils.isEmpty(bpmProcessNo)) {
            log.error("processBpmMagicKeyMsg 回调的数据格式有误，data = {}", JSONObject.toJSONString(msg));
            return;
        }
        //当前处理人
        operator = object.getString(BpmInfoConfConst.BPM_OPERATOR);
        operatorId = object.getString(BpmInfoConfConst.BPM_OPERATORID);
        String startUid = object.getString(BpmInfoConfConst.BPM_STARTUID);
        log.info("责任人姓名 operator:{},操作人id:{} ,流程id:{}", operator, operatorId, startUid);
        //获取质检单单号，更新质检单信息
        String dataMap = object.getString("dataMap");
        JSONArray zdata = object.getJSONArray("zdata");
        if (!CollectionUtils.isEmpty(zdata)) {
            //违规项信息
            if (Objects.nonNull(zdata.getJSONObject(0))) {
                //根据质检项获取对应的流程key
                String qualityItemCode = object.getJSONObject("dataMap").getString("ZJX_CODE");
                if (StringUtils.isEmpty(qualityItemCode)) {
                    return;
                }
                JSONArray wggData = zdata.getJSONObject(0).getJSONArray(getZdataKey(processKey));
                wggData.sort(Comparator.comparing(obj -> ((JSONObject) obj).getDate("GXSJ")).reversed());
                sfwg = wggData.getJSONObject(0).getString("SFWG");
                log.info("是否违规sfwg:{}", sfwg);
                if (!CollectionUtils.isEmpty(wggData)) {
                    //更新违规项code
                    this.updateIllegalItemRecord(dataMap, wggData, bpmStatus);
                }
            }
            //更新流水信息
            updateOrderFlowRecord(operator, operatorId, dataMap, bpmStatus);
            //处理质检单信息
            if (!StringUtils.isEmpty(dataMap)) {
                BpmDataResp bpmDataResp = JSON.parseObject(dataMap, BpmDataResp.class);
                String qualityOrderNo = bpmDataResp.getZJDLSH();
                Condition<QualityOrderInfo> condition = new Condition<>(QualityOrderInfo.class);
                condition.and().andEqual(QualityOrderInfo::getQualityOrderNo, qualityOrderNo);
                QualityOrderInfo orderInfo = orderInfoMapper.findOne(condition);
                //组装质检单信息
                orderInfo.setBpmOrderNo(bpmProcessNo);
                orderInfo.setQualityOrderStatus("STATUS_APPROVED".equals(bpmStatus) ? "FINISHED" : "PROCESSING");
                orderInfo.setBpmIllegalResult(sfwg);
                String updatedBy = getUpdateByUid(operatorId);
                orderInfo.setUpdatedBy(StringUtils.isNotEmpty(updatedBy) ? updatedBy : operator);
                orderInfo.setUpdatedAt(new Date());
                //更新质检单信息
                log.info("更新质检单信息 orderInfo:{}", JSON.toJSONString(orderInfo));
                try {
                    orderInfoMapper.updateByPrimaryKey(orderInfo);
                    //审批完成发送mq消息（贷后考试）
                    if (switchConfigs.getQuality_violation_result_mq_switch() && "STATUS_APPROVED".equals(bpmStatus) && "postLoan".equals(bpmDataResp.getYWCJ_CODE())) {
                        QualityViolationResultMq violationResultMq = QualityViolationResultMq.builder()
                                .inspectionOrderNo(orderInfo.getQualityOrderNo())
                                .businessScene("postLoan")
                                .violation("是".equals(sfwg))
                                .responsiblePerson(getEnglishUserName(orderInfo.getLiableStaffId()))
                                .qualityItemCode(orderInfo.getQualityItemCode())
                                .createTime(DateUtils.convert2Str(orderInfo.getCreatedAt(), "yyyy-MM-dd HH:mm:ss"))
                                .violationItems(getViolationItems(orderInfo.getQualityOrderNo()))
                                .customFields(getCustomFields(orderInfo.getQualityOrderNo()))
                                .build();
                        qualityResultInfoProducer.qualityViolationResultMq(violationResultMq);
                    }
                } catch (Exception e) {
                    log.error("更新质检单信息失败", e);
                    throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "更新质检单信息失败");
                }
            }
        }
    }

    /**
     * 获取自定义字段信息
     *
     * @param qualityOrderNo 质检单号
     * @return 自定义字段信息
     */
    private Map<String, Object> getCustomFields(String qualityOrderNo) {
        Map<String, Object> result = new HashMap<>();
        Condition<QualityOrderSelfParamRecord> condition = new Condition<>(QualityOrderSelfParamRecord.class);
        condition.and().andEqual(QualityOrderSelfParamRecord::getQualityOrderNo, qualityOrderNo);
        List<QualityOrderSelfParamRecord> SelfParamRecords = qualityOrderSelfParamRecordMapper.findAllByCondition(condition);
        log.info("getCustomFields查询自定义字段列表 SelfParamRecords:{}", JSON.toJSONString(SelfParamRecords));
        SelfParamRecords.forEach(SelfParamRecord -> result.put(SelfParamRecord.getSelfParamCode(), SelfParamRecord.getSelfParamInputValue()));
        return result;
    }

    /**
     * 获取违规项信息
     *
     * @param qualityOrderNo 质检单号
     * @return 违规项集合
     */
    private List<QualityViolationResultMq.ViolationItem> getViolationItems(String qualityOrderNo) {
        Condition<QualityOrderIllegalItemRecord> condition = new Condition<>(QualityOrderIllegalItemRecord.class);
        condition.and().andEqual(QualityOrderIllegalItemRecord::getQualityOrderNo, qualityOrderNo)
                .andEqual(QualityOrderIllegalItemRecord::getQualityItemFlag, "FINAL");
        List<QualityOrderIllegalItemRecord> itemRecords = itemRecordMapper.findAllByCondition(condition);
        log.info("getViolationItems查询违规项列表 itemRecords:{}", JSON.toJSONString(itemRecords));
        List<String> illegalItemCodes = itemRecords.stream().map(QualityOrderIllegalItemRecord::getIllegalItemCode).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(illegalItemCodes)) {
            Condition<QualityIllegalItemDefine> conditionIllegalItemDefine = new Condition<>(QualityIllegalItemDefine.class);
            conditionIllegalItemDefine.and().andIn(QualityIllegalItemDefine::getIllegalItemCode, illegalItemCodes);
            List<QualityIllegalItemDefine> illegalItemDefines = qualityIllegalItemDefineMapper.findAllByCondition(conditionIllegalItemDefine);
            log.info("getViolationItems查询违规项定义列表 illegalItemDefines:{}", JSON.toJSONString(illegalItemDefines));
            if (!CollectionUtils.isEmpty(illegalItemDefines)) {
                return illegalItemDefines.stream().map(item ->
                        QualityViolationResultMq.ViolationItem.builder()
                                .violationCode(item.getIllegalItemCode())
                                .violationName(item.getIllegalItemName())
                                .violationLevelCode(item.getIllegalLevel()).build()
                ).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    /**
     * 获取英文名类似zhangsan0524
     *
     * @param liableStaffId 责任人id
     * @return 英文名
     */
    private String getEnglishUserName(String liableStaffId) {
        if (StringUtils.isNotEmpty(liableStaffId)) {
            User user = innerssoVoFeignClient.showUser(liableStaffId);
            if (user != null) {
                //获取英文名 类似zhangsan0524
                return user.getUsername();
            }
        }
        return "";
    }

    public void updateIllegalItemRecord(String dataMap, JSONArray data, String bpmStatus) {
        BpmDataResp bpmDataResp = JSON.parseObject(dataMap, BpmDataResp.class);
        String qualityOrderNo = bpmDataResp.getZJDLSH();
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        if ("STATUS_APPROVING".equals(bpmStatus)) {
            log.info("工单状态未结束不处理最终违规项qualityOrderNo:{}", qualityOrderNo);
            return;
        }
        //倒序获取
        for (int i = data.size() - 1; i >= 0; i--) {
            JSONObject jsonObject = data.getJSONObject(i);
            log.info("bpm违规项信息列表illegalList:{}", JSON.toJSONString(jsonObject));
            String code = jsonObject.getString("WGX_CODE");
            String[] codes = code.split(",");
            //先查询有没有最终的违规项有的话先删除再新增
            Condition<QualityOrderIllegalItemRecord> condition = new Condition<>(QualityOrderIllegalItemRecord.class);
            condition.and().andEqual(QualityOrderIllegalItemRecord::getQualityOrderNo, qualityOrderNo)
                    .andEqual(QualityOrderIllegalItemRecord::getQualityItemFlag, "FINAL");
            List<QualityOrderIllegalItemRecord> itemRecords = itemRecordMapper.findAllByCondition(condition);
            log.info("违规项列表 itemRecords:{}", JSON.toJSONString(itemRecords));
            //不为空的话删除
            if (!CollectionUtils.isEmpty(itemRecords)) {
                List<Long> ids = itemRecords.stream().map(QualityOrderIllegalItemRecord::getId).collect(Collectors.toList());
                log.info("删除违规项信息列表ids:{}", ids);
                itemRecordMapper.deleteByPrimaryKeys(ids);
            }
            List<QualityOrderIllegalItemRecord> itemRecordList = new ArrayList<>();
            for (String s : codes) {
                QualityOrderIllegalItemRecord itemRecord = new QualityOrderIllegalItemRecord();
                itemRecord.setCreatedBy(ParameterThreadLocal.getName());
                itemRecord.setUpdatedBy(ParameterThreadLocal.getName());
                itemRecord.setQualityOrderNo(qualityOrderNo);
                itemRecord.setIllegalItemCode(s);
                itemRecord.setQualityItemFlag("FINAL");
                itemRecordList.add(itemRecord);
            }
            try {
                log.info("质检单绑定的违规项 itemRecordList:{}", JSON.toJSONString(itemRecordList));
                itemRecordMapper.saveAll(itemRecordList);
                itemRecordList.clear();
            } catch (Exception e) {
                log.error("质检单绑定的违规项添加失败", e);
                throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "质检单绑定的违规项添加失败");
            }
        }
    }


    /**
     * 更新订单流记录
     *
     * @param operator   操作人
     * @param operatorId 操作人 ID
     * @param dataMap    数据
     * @param status     状态
     */
    public void updateOrderFlowRecord(String operator, String operatorId, String dataMap, String status) {
        BpmDataResp bpmDataResp = JSON.parseObject(dataMap, BpmDataResp.class);
        String qualityOrderNo = bpmDataResp.getZJDLSH();
        Condition<QualityOrderFlowRecord> condition = new Condition<>(QualityOrderFlowRecord.class);
        condition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, qualityOrderNo);
        QualityOrderFlowRecord flowRecord = flowRecordMapper.findOne(condition);
        //获取下一个处理人和ids
        try {
            HashMap<String, String> param = new HashMap<>();
            if (Objects.isNull(flowRecord) || StringUtils.isEmpty(flowRecord.getBpmInstanceNo())) {
                log.warn("流程实例id为空，job补偿");
                return;
            }
            param.put("processInstId", flowRecord.getBpmInstanceNo());
            log.info("根据流程实例ID获取当前流程待办人入参param:{}", JSON.toJSONString(param));
            String bpmRes = oaplusAwsbpmFeignClient.getString("shuhegroup.process.task.targets", param);
            JSONObject jsonObject = JSONObject.parseObject(bpmRes);
            if (!Objects.isNull(jsonObject) && !StringUtils.isEmpty(jsonObject.getString("userIds"))) {
                flowRecord.setBpmStaffIds(jsonObject.getString("userIds").replace(" ", ","));
                //获取处理人姓名
                List<String> uidList = Arrays.asList(jsonObject.getString("userIds").replace(" ", ",").split(","));
                List<String> bpmStaffNames = new ArrayList<>();
                uidList.stream().forEach(uid -> {
                    try {
                        User user = innerssoVoFeignClient.showUser(uid);
                        bpmStaffNames.add(user.getCommonName());
                    } catch (Exception e) {
                        flowRecord.setBpmStaffIds(operatorId);
                        flowRecord.setBpmStaffNames(operator);
                        updateFlowRecord(flowRecord, bpmDataResp.getZJXQ(), status);
                        log.warn("查询用户姓名异常", e);
                    }
                });
                if (!CollectionUtils.isEmpty(bpmStaffNames)) {
                    flowRecord.setBpmStaffIds(StringUtils.join(uidList, ","));
                    flowRecord.setBpmStaffNames(StringUtils.join(bpmStaffNames, ","));
                    updateFlowRecord(flowRecord, bpmDataResp.getZJXQ(), status);
                }
            } else {
                flowRecord.setBpmStaffIds("/");
                flowRecord.setBpmStaffNames("/");
                updateFlowRecord(flowRecord, bpmDataResp.getZJXQ(), status);
            }
            log.info("根据流程实例ID获取当前流程待办人出参param:{}", JSON.toJSONString(jsonObject));
        } catch (Exception e) {
            log.error("根据流程实例ID获取当前流程待办人异常", e);
        }
    }


    /**
     * 获取bpm数据key
     *
     * @param processKey 流程key
     * @return 字符串
     */
    public String getZdataKey(String processKey) {
        switch (processKey) {
            case "bpm_qc_behavior":
                return BpmProcessKeyEunm.bpm_qc_behavior.getValue();
            case "bpm_qc_voice":
                return BpmProcessKeyEunm.bpm_qc_voice.getValue();
            case "bpm_qc_complain_V2":
                return BpmProcessKeyEunm.bpm_qc_complain_V2.getValue();
            case "bpm_qc_electricPin":
                return BpmProcessKeyEunm.bpm_qc_electricPin.getValue();
            default:
                return BpmProcessKeyEunm.bpm_qc_tcomplaint.getValue();
        }
    }

    public Boolean isConsume(Map<String, Object> msg) {
        JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(msg));
        BpmDataResp bpmDataResp = JSON.parseObject(object.getString("dataMap"), BpmDataResp.class);
        Condition<QualityOrderInfo> condition = new Condition<>(QualityOrderInfo.class);
        condition.and().andEqual(QualityOrderInfo::getQualityOrderNo, bpmDataResp.getZJDLSH());
        QualityOrderInfo orderInfo = orderInfoMapper.findOne(condition);
        if (!Objects.isNull(orderInfo)) {
            if (QualityOrderStatus.FINISHED.name().equals(orderInfo.getQualityOrderStatus())) {
                return true;
            }
        }
        return false;
    }

    public void updateFlowRecord(QualityOrderFlowRecord flowRecord, String qualityDetailUrl, String status) {
        QualityOrderFlowRecord record = new QualityOrderFlowRecord();
        log.info("质检单流水信息flowRecord:{}", JSON.toJSONString(flowRecord));
        BeanUtils.copyProperties(flowRecord, record);
        record.setQualityDetailUrl(qualityDetailUrl);
        if ("STATUS_APPROVED".equals(status)) {
            record.setBpmStaffNames("/");
            record.setBpmStaffIds("/");
            record.setBpmApproveStatus(QualityBpmStatusEnum.APPROVED.name());
        } else {
            record.setBpmApproveStatus(QualityBpmStatusEnum.APPROVING.name());
        }
        record.setUpdatedBy(ParameterThreadLocal.getName());
        try {
            flowRecordMapper.updateByPrimaryKey(record);
        } catch (Exception e) {
            log.error("质检单审核信息更新失败", e);
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "质检单审核信息更新失败");
        }
    }

    public String getUpdateByUid(String uid) {
        try {
            User user = innerssoVoFeignClient.showUser(uid);
            if (StringUtils.isNotEmpty(user.getCommonName())) {
                return user.getCommonName();
            }
        } catch (Exception e) {
            log.warn("查询更新人异常", e);
        }
        return null;
    }

    /**
     * 处理AI陪练机器人话务回调
     * 创建或更新 ai_task_record_log 记录
     *
     * @param callBackBo 话务回调数据
     */
    public void processAiBotCallCallback(CallRecordCallBackBo callBackBo) {
        if (callBackBo == null || StringUtils.isEmpty(callBackBo.getTaskRecordNo())) {
            log.warn("processAiBotCallCallback 话务回调数据为空或任务记录编号为空");
            return;
        }

        String recordNo = callBackBo.getTaskRecordNo();
        String callNo = callBackBo.getCallNo();

        try {
            // 查询是否已存在该记录
            Condition<AiTaskRecordLog> condition = new Condition<>(AiTaskRecordLog.class);
            condition.and().andEqual(AiTaskRecordLog::getRecordNo, recordNo)
                    .andEqual(AiTaskRecordLog::getCallRecordId, callNo);
            AiTaskRecordLog existLog = aiTaskRecordLogMapper.findOne(condition);

            if (existLog != null) {
                // 使用字段级别更新，只更新话务相关字段，避免覆盖其他字段（如录音、评分）
                int updated = aiTaskRecordLogMapper.updateCallInfo(
                        recordNo,
                        callNo,
                        callBackBo.getStartTime(),
                        callBackBo.getEndTime(),
                        callBackBo.getDuration(),
                        callBackBo.getCallcenterCallUuid(),
                        1  // status
                );
                log.info("更新AI陪练任务日志话务信息成功，recordNo={}, callNo={}, updated={}", recordNo, callNo, updated);
            } else {
                // 构建录音文件信息（如果有）
                String callRecordFileInfo = null;
                if (StringUtils.isNotEmpty(callBackBo.getCallRecordFile())) {
                    JSONObject fileInfo = new JSONObject();
                    fileInfo.put("ossAccount", callBackBo.getOssAccount());
                    fileInfo.put("bucket", callBackBo.getCallRecordOssBucket());
                    fileInfo.put("file", callBackBo.getCallRecordFile());
                    callRecordFileInfo = fileInfo.toJSONString();
                }

                // 创建新记录
                AiTaskRecordLog newLog = AiTaskRecordLog.builder()
                        .recordNo(recordNo)
                        .callRecordId(callNo)
                        .tenant(callBackBo.getTenant())
                        .startTime(callBackBo.getStartTime())
                        .endTime(callBackBo.getEndTime())
                        .duration(callBackBo.getDuration())
                        .callcenterCallUuid(callBackBo.getCallcenterCallUuid())
                        .callRecordFileInfo(callRecordFileInfo)
                        .status(1)  // 已完成
                        .createdBy("system")
                        .updatedBy("system")
                        .build();

                aiTaskRecordLogMapper.save(newLog);
                log.info("创建AI陪练任务日志成功，recordNo={}, callNo={}", recordNo, callNo);
            }
        } catch (Exception e) {
            log.error("处理AI陪练机器人话务回调异常，recordNo={}, callNo={}", recordNo, callNo, e);
        }
    }

    /**
     * 处理AI陪练机器人录音回调
     * 更新 ai_task_record_log 的录音信息
     *
     * @param audioCallbackBo 录音回调数据
     */
    public void processAiBotAudioCallback(AiCallAudioCallbackBo audioCallbackBo) {
        if (audioCallbackBo == null || StringUtils.isEmpty(audioCallbackBo.getTaskRecordNo())) {
            log.warn("processAiBotAudioCallback 录音回调数据为空或任务记录编号为空");
            return;
        }

        String recordNo = audioCallbackBo.getTaskRecordNo();
        String callNo = audioCallbackBo.getCallNo();

        try {
            // 查询记录
            Condition<AiTaskRecordLog> condition = new Condition<>(AiTaskRecordLog.class);
            condition.and().andEqual(AiTaskRecordLog::getRecordNo, recordNo)
                    .andEqual(AiTaskRecordLog::getCallRecordId, callNo);
            AiTaskRecordLog log = aiTaskRecordLogMapper.findOne(condition);

            if (log != null) {
                // 构建录音文件信息
                JSONObject fileInfo = new JSONObject();
                fileInfo.put("ossAccount", audioCallbackBo.getOssAccount());
                fileInfo.put("bucket", audioCallbackBo.getCallRecordOssBucket());
                fileInfo.put("file", audioCallbackBo.getCallRecordFile());

                // 使用字段级别更新，只更新录音相关字段，避免覆盖其他字段（如话务、评分）
                int updated = aiTaskRecordLogMapper.updateAudioInfo(
                        recordNo,
                        callNo,
                        fileInfo.toJSONString(),
                        audioCallbackBo.getCallcenterCallUuid()
                );
                ConsumerMsgService.log.info("更新AI陪练任务日志录音信息成功，recordNo={}, callNo={}, updated={}", recordNo, callNo, updated);
            } else {
                ConsumerMsgService.log.warn("未找到对应的AI陪练任务日志记录，recordNo={}, callNo={}", recordNo, callNo);
            }
        } catch (Exception e) {
            ConsumerMsgService.log.error("处理AI陪练机器人录音回调异常，recordNo={}, callNo={}", recordNo, callNo, e);
        }
    }

    /**
     * 处理AI陪练机器人报告评分回调
     * 更新 ai_task_record_log 的得分信息
     *
     * @param reportCallbackBo 报告评分回调数据
     */
    public void processAiBotScoreCallback(AiCallReportCallbackBo reportCallbackBo) {
        if (reportCallbackBo == null || StringUtils.isEmpty(reportCallbackBo.getTaskRecordNo())) {
            log.warn("processAiBotScoreCallback 报告评分回调数据为空或任务记录编号为空");
            return;
        }

        String recordNo = reportCallbackBo.getTaskRecordNo();
        String callNo = reportCallbackBo.getCallNo();

        try {
            // 查询记录
            Condition<AiTaskRecordLog> condition = new Condition<>(AiTaskRecordLog.class);
            condition.and().andEqual(AiTaskRecordLog::getRecordNo, recordNo)
                    .andEqual(AiTaskRecordLog::getCallRecordId, callNo);
            AiTaskRecordLog log = aiTaskRecordLogMapper.findOne(condition);

            if (log != null) {
                // 使用字段级别更新，只更新评分字段，避免覆盖其他字段（如话务、录音）
                int updated = aiTaskRecordLogMapper.updateScoreInfo(
                        recordNo,
                        callNo,
                        reportCallbackBo.getScore()
                );
                ConsumerMsgService.log.info("更新AI陪练任务日志评分成功，recordNo={}, callNo={}, score={}, updated={}",
                        recordNo, callNo, reportCallbackBo.getScore(), updated);
            } else {
                ConsumerMsgService.log.warn("未找到对应的AI陪练任务日志记录，recordNo={}, callNo={}", recordNo, callNo);
            }
        } catch (Exception e) {
            ConsumerMsgService.log.error("处理AI陪练机器人报告评分回调异常，recordNo={}, callNo={}", recordNo, callNo, e);
        }
    }
}
