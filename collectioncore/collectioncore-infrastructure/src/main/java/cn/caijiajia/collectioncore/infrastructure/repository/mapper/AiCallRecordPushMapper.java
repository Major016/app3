package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecordPush;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;


/**
 * @author andone1024
 */
public interface AiCallRecordPushMapper extends BaseMapper<AiCallRecordPush> {

    @Select("SELECT id,channel_code as channelCode,param,push_count as pushCount, biz_serial as bizSerial  from ai_call_record_push where id < #{id} and updated_at > #{startTime}  and  updated_at < #{endTime} and channel_code =#{channelCode} and ( push_status = 'INIT' or push_status = 'FAIL' ) order by id desc limit #{pushLimitCount}")
    List<AiCallRecordPush> queryByTime(@Param("id") long id,@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("channelCode") String channelCode, @Param("pushLimitCount") Integer pushLimitCount);


    @Select("SELECT max(id) as id  from ai_call_record_push where  updated_at > #{finalStartTime}  and  updated_at < #{finalEndTime} and channel_code =#{channelCode} and ( push_status = 'INIT' or push_status = 'FAIL' ) ")
    Long selectMaxId(@Param("finalStartTime") Date finalStartTime,@Param("finalEndTime") Date finalEndTime,@Param("channelCode") String channelCode);
}
