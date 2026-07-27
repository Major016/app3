package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AgentsAiCallTaskPushLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * @author andone1024
 */
public interface AgentsAiCallTaskPushLogMapper extends BaseMapper<AgentsAiCallTaskPushLog> {


    @Select("SELECT count(id)  from agents_ai_call_task_push_log where batch_no = #{batchNo,jdbcType=VARCHAR}  limit 1")
    Integer existingPushRecords(@Param("batchNo") String batchNo);

    @Insert("<script>"+
            "insert into `agents_ai_call_task_push_log` (batch_no, staff_no, concurrency_num, biz_serial, template_code,\n" +
            "                                            template_name, channel_code, channel_name, uid, name, mobile, param,\n" +
            "                                            outbound_object,user_relation, case_number, cont_id, push_pre_status, push_status)\n" +
            "values <foreach collection=\"list\" item=\"record\" separator =\",\">\n" +
            "    (#{record.batchNo,jdbcType=VARCHAR},\n" +
            "    #{record.staffNo,jdbcType=VARCHAR},\n" +
            "    #{record.concurrencyNum,jdbcType=INTEGER},\n" +
            "    #{record.bizSerial,jdbcType=VARCHAR},\n" +
            "    #{record.templateCode,jdbcType=VARCHAR},\n" +
            "    #{record.templateName,jdbcType=VARCHAR},\n" +
            "    #{record.channelCode,jdbcType=VARCHAR},\n" +
            "    #{record.channelName,jdbcType=VARCHAR},\n" +
            "    #{record.uid,jdbcType=VARCHAR},\n" +
            "    #{record.name,jdbcType=VARCHAR},\n" +
            "    #{record.mobile,jdbcType=VARCHAR},\n" +
            "    #{record.param,jdbcType=VARCHAR},\n" +
            "    #{record.outboundObject,jdbcType=VARCHAR},\n" +
            "    #{record.userRelation,jdbcType=VARCHAR},\n" +
            "    #{record.caseNumber,jdbcType=VARCHAR},\n" +
            "    #{record.contId,jdbcType=BIGINT},\n" +
            "    #{record.pushPreStatus,jdbcType=INTEGER},\n" +
            "    #{record.pushStatus,jdbcType=VARCHAR}\n" +
            "    ) </foreach>"
            + "</script>")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer batchSave(@Param("list") List<AgentsAiCallTaskPushLog> list);
}
