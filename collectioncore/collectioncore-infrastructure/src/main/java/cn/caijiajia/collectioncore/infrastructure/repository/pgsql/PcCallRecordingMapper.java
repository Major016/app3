package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneNumber;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneRecording;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author pengfeng
 * @version 1.0
 * @date 2024/06/13
 */
public interface PcCallRecordingMapper extends BaseMapper<PcPhoneRecording> {
    @Select({
            "<script>",
            " select call_begin_time as callBeginTime,iccid,phone,device_phone as devicePhone,create_date as createDate from t_pc_call_recording where call_begin_time >=#{startOfDay} and is_call_out=false " +
                    " and phone in " +
                    " <foreach collection='anis' item='item' open='(' separator=',' close=')'>" +
                    " #{item}" +
                    " </foreach>" +
                    " and device_phone in " +
                    " <foreach collection='dnis' item='item' open='(' separator=',' close=')'>" +
                    " #{item}" +
                    " </foreach>",
            " order by call_begin_time desc ",
            "</script>"
    })
    List<PcPhoneRecording> getRecordingByPhone(@Param("startOfDay") long startOfDay, @Param("anis") List<String> anis, @Param("dnis") List<String> dnis);
}
