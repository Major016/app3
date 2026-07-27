package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotCallTestTextReq;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.config.structmap.AiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.config.structmap.DxAiCallTaskLogStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/15 9:42
 */
@Service
public class AiCallChatLogService {

    @Autowired
    private AiCallChatLogMapper aiCallChatLogMapper;

    @Autowired
    private AiCallChatLogStructMapper aiCallChatLogStructMapper;

    @Autowired
    private AiCallRecordService aiCallRecordService;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Autowired
    private DxAiCallRecordMapper dxAiCallRecordMapper;

    @Autowired
    private DxAiCallChatLogMapper dxAiCallChatLogMapper;

    @Autowired
    private DxAiCallTaskLogStructMapper dxAiCallTaskLogStructMapper;

    public List<AiCallChatLogResp> getChatLogByCallSerial(String callSerial) {
        Condition<AiCallChatLog> graphCondition = new Condition<>(AiCallChatLog.class);
        graphCondition.and()
                .andEqual(AiCallChatLog::getCallSerial, callSerial)
                .andEqual(AiCallChatLog::getDelFlag, 1);

        List<AiCallChatLog> aiCallChatLog = aiCallChatLogMapper.findAllByConditionHints(graphCondition, new Hints().addSort("begin_time", Direction.ASC));

        if (CollectionUtils.isEmpty(aiCallChatLog)){
            //兼容修复ai_call_chat_log表落callSerial字段bug
            aiCallChatLog=aiCallRecordService.getByCallSerial(callSerial);
        }
        return  aiCallChatLog.stream().map(item -> aiCallChatLogStructMapper.mapAiCallChatLogResp(item)
        ).collect(Collectors.toList());

    }
    /**
     * 根据机器人版本ID获取外呼对话日志列表
     * <p>
     * 通过机器人版本ID查询对应的外呼记录，获取最新一条记录的业务流水号，
     * 然后根据业务流水号查询关联的对话日志，并按开始时间升序排列返回。
     * 如果传入了id参数，则查询id小于该值的记录中最新的一条。
     * </p>
     *
     * @param aiRobotCallTestTextReq 机器人通话测试文本请求对象，包含：
     *                               - robotVersionId: 机器人版本ID，用于查询关联的外呼记录
     *                               - id: 记录ID（可选），用于查询指定ID之前的记录
     * @return List<AiCallChatLogResp> 返回对话日志响应列表，按开始时间升序排列；如果没有找到记录则返回空列表
     */
    public List<AiCallChatLogResp> getChatLogByVersionId(AiRobotCallTestTextReq aiRobotCallTestTextReq) {

        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getId, aiRobotCallTestTextReq.getRobotVersionId());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        String tenant = aiRobotVersionInfo.getTenant();

        if(AiCallTenantEnum.DH.name().equals(tenant)){

            Condition<AiCallRecord> recordCondition = new Condition<>(AiCallRecord.class);
            recordCondition.and()
                    .andEqual(AiCallRecord::getRobotVersionId, aiRobotCallTestTextReq.getRobotVersionId());

            if (aiRobotCallTestTextReq.getId() != null) {
                // id不为空：查询robot_version_id匹配且id小于传入id的记录，倒序取第一条
                recordCondition.and()
                        .andLessThan(AiCallRecord::getId, aiRobotCallTestTextReq.getId());
            }

            // 按id倒序排，取最新一条
            List<AiCallRecord> aiCallRecords = aiCallRecordMapper.findAllByConditionHints(
                    recordCondition, new Hints().addSort("id", Direction.DESC));

            if (CollectionUtils.isEmpty(aiCallRecords)) {
                return new ArrayList<>();
            }
            AiCallRecord aiCallRecord = aiCallRecords.get(0);
            String bizSerial = aiCallRecord.getBizSerial();

            Condition<AiCallChatLog> graphCondition = new Condition<>(AiCallChatLog.class);
            graphCondition.and()
                    .andEqual(AiCallChatLog::getBizSerial, bizSerial)
                    .andEqual(AiCallChatLog::getDelFlag, 1);

            List<AiCallChatLog> aiCallChatLog = aiCallChatLogMapper.findAllByConditionHints(graphCondition, new Hints().addSort("begin_time", Direction.ASC));

            List<AiCallChatLogResp> respList = new ArrayList<>();

            if(CollectionUtils.isNotEmpty(aiCallChatLog)){
                respList = aiCallChatLog.stream()
                        .map(item -> aiCallChatLogStructMapper.mapAiCallChatLogResp(item))
                        .collect(Collectors.toList());
            }else{
                AiCallChatLogResp aiCallChatLogResp = new AiCallChatLogResp();
                respList.add(aiCallChatLogResp);
            }

            Long callId = aiCallRecord.getId();

            if (!CollectionUtils.isEmpty(respList)) {
                Date callBeginTime = aiCallRecord.getAnswerTime();
                Date callEndTime = aiCallRecord.getHangupTime();
                respList.forEach(resp -> {
                    resp.setCallBeginTime(callBeginTime);
                    resp.setCallEndTime(callEndTime);
                    resp.setCallId(callId);
                });
            }
            return respList;
        }else{
            // 电销
            Condition<DxAiCallRecord> recordCondition = new Condition<>(AiCallRecord.class);
            recordCondition.and()
                    .andEqual(DxAiCallRecord::getRobotVersionId, aiRobotCallTestTextReq.getRobotVersionId());

            if (aiRobotCallTestTextReq.getId() != null) {
                // id不为空：查询robot_version_id匹配且id小于传入id的记录，倒序取第一条
                recordCondition.and()
                        .andLessThan(DxAiCallRecord::getId, aiRobotCallTestTextReq.getId());
            }

            // 按id倒序排，取最新一条
            List<DxAiCallRecord> aiCallRecords = dxAiCallRecordMapper.findAllByConditionHints(
                    recordCondition, new Hints().addSort("id", Direction.DESC));

            if (CollectionUtils.isEmpty(aiCallRecords)) {
                return new ArrayList<>();
            }
            DxAiCallRecord aiCallRecord = aiCallRecords.get(0);
            String bizSerial = aiCallRecord.getBizSerial();

            Condition<AiCallChatLog> graphCondition = new Condition<>(AiCallChatLog.class);
            graphCondition.and()
                    .andEqual(AiCallChatLog::getBizSerial, bizSerial)
                    .andEqual(AiCallChatLog::getDelFlag, 1);

            List<DxAiCallChatLog> aiCallChatLog = dxAiCallChatLogMapper.findAllByConditionHints(graphCondition, new Hints().addSort("begin_time", Direction.ASC));

            List<AiCallChatLogResp> respList = new ArrayList<>();

            if(CollectionUtils.isNotEmpty(aiCallChatLog)){
                respList = aiCallChatLog.stream()
                        .map(item -> dxAiCallTaskLogStructMapper.mapAiCallChatLogResp(item))
                        .collect(Collectors.toList());
            }else{
                AiCallChatLogResp aiCallChatLogResp = new AiCallChatLogResp();
                respList.add(aiCallChatLogResp);
            }

            Long callId = aiCallRecord.getId();

            if (!CollectionUtils.isEmpty(respList)) {
                Date callBeginTime = aiCallRecord.getAnswerTime();
                Date callEndTime = aiCallRecord.getHangupTime();
                respList.forEach(resp -> {
                    resp.setCallBeginTime(callBeginTime);
                    resp.setCallEndTime(callEndTime);
                    resp.setCallId(callId);
                });
            }
            return respList;
        }
    }
}
