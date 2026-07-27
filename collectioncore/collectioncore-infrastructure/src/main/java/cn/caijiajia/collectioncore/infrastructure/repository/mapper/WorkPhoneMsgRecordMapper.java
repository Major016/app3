package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneMsgRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface WorkPhoneMsgRecordMapper extends BaseMapper<WorkPhoneMsgRecord> {

    /**
     * 查询taskId不为空但是外部external_msg_id为空的流水（15分钟）
     * @return
     */
    @Select("SELECT task_id FROM work_phone_msg_record WHERE task_id IS NOT NULL AND task_id != '' AND (external_msg_id IS NULL OR external_msg_id = '') AND created_at >= date_sub( now( ), INTERVAL 15 MINUTE)")
    List<String> selectTaskIdNotBlankAndExternalMsgIdBlank();

    /**
     * 查询taskId不为空但是外部external_msg_id为空的流水（24小时）
     * @return
     */
    @Select("SELECT task_id FROM work_phone_msg_record WHERE task_id IS NOT NULL AND task_id != '' AND (external_msg_id IS NULL OR external_msg_id = '') AND created_at >= date_sub( now( ), INTERVAL 24 hour)")
    List<String> selectMsgRecord();
}
