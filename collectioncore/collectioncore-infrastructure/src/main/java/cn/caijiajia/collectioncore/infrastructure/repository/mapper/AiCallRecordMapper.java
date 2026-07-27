package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallPhoneCircuitCount;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 13:31
 */
public interface AiCallRecordMapper extends BaseMapper<AiCallRecord> {

    /**
     * 获取用户当天有效接通次数
     *
     * @return
     */
    @Select("SELECT count(1) FROM ai_call_record WHERE uid = #{uid} and created_at >CURRENT_DATE()\n" +
            "and outbound_object = 'PHONE_TYPE_REGISTER_PHONE' and answer_status = '0'and custom_tag not like '%手机助手%'\n" +
            "and custom_tag not like '%手机秘书%' and custom_tag not like '%语音助手%' and communication_result !='VM';")
    String queryConnectCountByUid(@Param("uid") String uid);

    @Select("SELECT id,record_local_url as recordLocalUrl from ai_call_record where id < #{aiCallRecordId} and record_local_url is not null and record_local_url like '/%' order by id desc limit 200")
    List<AiCallRecord> selectData(@Param("aiCallRecordId") Long aiCallRecordId);

    @Select("SELECT phone_circuit_prefix as phoneCircuit, count(phone_circuit_prefix) as count from ai_call_record where created_at > #{currentDayBeginTime} and mobile = #{phone} and phone_circuit_prefix is not null group by phone_circuit_prefix")
    List<AiCallPhoneCircuitCount> selectCountByPhone(@Param("phone") String phone, @Param("currentDayBeginTime") String currentDayBeginTime);


    @Select("SELECT phone_circuit_prefix as phoneCircuit, count(phone_circuit_prefix) as count from ai_call_record where created_at > #{currentDayBeginTime} and phone_circuit_prefix is not null  group by phone_circuit_prefix")
    List<AiCallPhoneCircuitCount> getTotalCallCnt(@Param("currentDayBeginTime") String currentDayBeginTime);


    @Select("SELECT id,uid,outbound_object as outboundObject,mobile as mobile,communication_result as communicationResult FROM\n" +
            "\tai_call_record WHERE uid = #{uid} and call_status = 'DONE' and created_at >CURRENT_DATE() order by id DESC;")
    List<AiCallRecord> queryAiCallRecordByUid(@Param("uid") String uid);

    /**
     * 根据业务流水号查询机器人外呼记录
     *
     * @param bizSerial
     * @return 机器人版本表主键id
     */
    @Select("SELECT robot_version_id as robotVersionId from ai_call_record where biz_serial = #{bizSerial}")
    AiCallRecord selectRobotVersionId(@Param("bizSerial") String bizSerial);


    /**
     * 根据业务流水号查询机器人外呼记录
     *
     * @param bizSerial bizSerial
     * @return 机器人版本表主键id
     */
    @Select("SELECT template_code  as templateCode from ai_call_record where biz_serial = #{bizSerial}")
    AiCallRecord selectTemplateCode(@Param("bizSerial") String bizSerial);

    /**
     * 根据业务流水号查询机器人外呼记录
     *
     * @param robotVersionId
     * @return 机器人版本表主键id
     */
    @Select("SELECT biz_serial as bizSerial,updated_at as updatedAt from ai_call_record where robot_version_id = #{robotVersionId} order by created_at desc limit 1")
    AiCallRecord selectBizSerial(@Param("robotVersionId") Long robotVersionId);
}
