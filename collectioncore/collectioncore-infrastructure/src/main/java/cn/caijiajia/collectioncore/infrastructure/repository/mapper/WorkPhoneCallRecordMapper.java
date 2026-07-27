package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * @author xiongzixuan
 */
//@Mapper
public interface WorkPhoneCallRecordMapper extends BaseMapper<WorkPhoneCallRecord> {

    /**
     * 查询callId不为空但是外部callId为空的流水或账号信息为空的流水
     * @return
     */
    @Select("select call_id from work_phone_call_record " +
            "        where  call_id is not null and call_id !='' " +
            "        and (external_call_id is null or external_call_id ='' or device_owner_id is null or device_owner_id ='') " +
            "        and created_at>=date_sub(now(),interval 10 MINUTE)")
    List<String> selectCallIdNotBlankAndExternalCallIdBlank();

    /**
     * 查询需要下载文件记录
     * @return
     */
    @Select("select call_id as callId, call_mode as callMode, call_type as callType, ani as ani, dnis as dnis," +
            "ringing_result as ringingResult, answer_time as answerTime, end_time as endTime," +
            "device_owner_id as deviceOwnerId,external_call_id as externalCallId," +
            "record_file_url as recordFileUrl, id, uid, call_time as callTime, " +
            "talk_length as talkLength,work_phone_task_id as workPhoneTaskId, created_at as createdAt from work_phone_call_record " +
            "        where  call_mode =2 " +
            "        and created_at>=#{beginTime}" +
            "        and created_at<#{endTime}" +
            "        and (ISNULL(record_file_download_status)=1" +
            "    or LENGTH(trim(record_file_download_status))>0) "+
            "        and ISNULL(record_file_url)=0"+
            "        and LENGTH(trim(record_file_url))>0"+
            "        and oss_record_file_url is null " +
            "        and external_call_id is not null "
            )
    List<WorkPhoneCallRecord> selectDownloadFileRecord(@Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @Select({
            "select count(1) from ai_call_record where outbound_object='PHONE_TYPE_REGISTER_PHONE' " +
                    "and answer_status='0' and date(call_time)=current_date-1 and uid=#{uid}"
    })
    int getCallsSelfCntAcYd(@Param("uid") String uid);

    @Select({
            "select count(1) from ai_call_record where outbound_object='PHONE_TYPE_REGISTER_PHONE' " +
                    "and answer_status='0' and date(call_time)=current_date and uid=#{uid}"
    })
    int getCallsSelfCntAcTd(@Param("uid") String uid);

}
