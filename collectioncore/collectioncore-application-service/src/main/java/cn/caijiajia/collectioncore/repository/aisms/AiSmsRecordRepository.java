package cn.caijiajia.collectioncore.repository.aisms;

import cn.caijiajia.collectioncore.domain.enums.YESNOEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.NluStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendRoleEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.SendStatusEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AiSmsRecordRepository
 * @author liuxiang2640
 * @date 2024/4/25
 */
@Slf4j
@Repository
public class AiSmsRecordRepository {

    @Resource
    private AiSmsRecordMapper aiSmsRecordMapper;

    /**
     * save
     * @param aiSmsRecord 短信记录
     */
    public void save(AiSmsRecord aiSmsRecord) {
        aiSmsRecordMapper.setCharsetToUtf8mb4();
        aiSmsRecordMapper.save(aiSmsRecord);
    }

    /**
     * queryBySmsSerial
     * @param smsSerial 短信流水号
     * @return AiSmsRecord
     */
    public AiSmsRecord queryBySmsSerial(String smsSerial) {
        if (StringUtils.isBlank(smsSerial)) {
            return null;
        }
        Condition<AiSmsRecord> graphCondition = new Condition<>(AiSmsRecord.class);
        graphCondition.and()
                .andEqual(AiSmsRecord::getSmsSerial, smsSerial);
        return aiSmsRecordMapper.findOne(graphCondition);
    }

    /**
     * 更新
     * @param aiSmsRecord 更新记录
     */
    public void updateById(AiSmsRecord aiSmsRecord) {
        aiSmsRecordMapper.setCharsetToUtf8mb4();
        aiSmsRecordMapper.updateByPrimaryKey(aiSmsRecord);
    }

    /**
     * 查询发送记录
     * @param msgId 短信id
     * @return 发送记录
     */
    public AiSmsRecord getSendRecord(String msgId) {
        Condition<AiSmsRecord> queryCondition = new Condition<>(AiSmsRecord.class);
        queryCondition.and()
                .andEqual(AiSmsRecord::getMsgId, msgId)
                .andEqual(AiSmsRecord::getSendRole, SendRoleEnum.SEND.name());
        return aiSmsRecordMapper.findOne(queryCondition);
    }


    /**
     * updateRepayFlag
     * @param id id
     * @return 是否更新成功
     */
    public boolean updateRepayFlag(Long id) {
        Condition<AiSmsRecord> updateCondition = new Condition<>(AiSmsRecord.class);
        updateCondition.and()
                .andEqual(AiSmsRecord::getId, id)
                .andEqual(AiSmsRecord::getRepayFlag, YESNOEnum.NO.name());

        AiSmsRecord aiSmsRecord = new AiSmsRecord();
        aiSmsRecord.setId(id);
        aiSmsRecord.setRepayFlag(YESNOEnum.YES.name());
        return 1 == aiSmsRecordMapper.update(aiSmsRecord,updateCondition);
    }

    /**
     * 查询发送记录下的全部回复记录
     * @param smsSerial 短信流水号
     * @return  发送记录下的全部回复记录
     */
    public List<AiSmsRecord> queryBySendRecordSmsSerial(String smsSerial) {
        Condition<AiSmsRecord> queryCondition = new Condition<>(AiSmsRecord.class);
        queryCondition.and()
                .andEqual(AiSmsRecord::getSendRecordSmsSerial, smsSerial)
                .andEqual(AiSmsRecord::getNluStatus, NluStatusEnum.NLU_INIT.name());

        Hints<Object> hints = new Hints<>();
        hints.addSort("send_or_reveived_time", Direction.ASC);

        return aiSmsRecordMapper.findAllByConditionHints(queryCondition,hints);
    }

    /**
     * uid、手机号、当日的发送短信条数
     * @param uid uid
     * @param phone 手机号
     * @return 发送次数
     */
    public Map<String,Long> queryAiSmsSendCount(String uid, String phone) {
        List<AiSmsRecord> sendRecords = getAiSmsRecords(uid, phone);
        return buildL0dSendResult(sendRecords);

    }

    /**
     * 组装发送成功与发送总条数
     * @param sendRecords 当日发送记录
     * @return 组装发送成功与发送总条数
     */
    public Map<String, Long> buildL0dSendResult(List<AiSmsRecord> sendRecords) {
        Map<String, Long> sendCountResult = new HashMap<>(2);
        if(CollectionUtils.isEmpty(sendRecords)){
            sendCountResult.put("l0d_ai_sms_send_total_count", 0L);
            sendCountResult.put("l0d_ai_sms_send_success_count", 0L);
            return sendCountResult;
        }
        long sendSuccessCount = sendRecords.stream().filter(sendRecord -> SendStatusEnum.SUCCESS.name().equals(sendRecord.getSendStatus())).count();
        sendCountResult.put("l0d_ai_sms_send_total_count", (long) sendRecords.size());
        sendCountResult.put("l0d_ai_sms_send_success_count", sendSuccessCount);
        return sendCountResult;
    }

    /**
     * 查询当日、uid、手机号短信发送记录
     * @param uid uid
     * @param phone 手机号
     * @return 返回当日、uid、手机号短信发送记录
     */
    public List<AiSmsRecord> getAiSmsRecords(String uid, String phone) {
        Condition<AiSmsRecord> queryCondition = new Condition<>(AiSmsRecord.class);
        //会查出发送中、发送成功、发送失败的所有记录
        queryCondition.and()
                .andEqual(AiSmsRecord::getUid, uid)
                .andEqual(AiSmsRecord::getReceivePhone, phone)
                .andGreaterThan(AiSmsRecord::getCreatedAt, DateUtil.getStartOfDay(new Date()))
                .andEqual(AiSmsRecord::getSendRole, SendRoleEnum.SEND.name());
        return aiSmsRecordMapper.findAllByCondition(queryCondition);
    }

}
