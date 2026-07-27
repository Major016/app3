package cn.caijiajia.collection.mapper.batch;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import cn.caijiajia.collection.domain.batch.AvayaRecordExportBatch;

public interface AvayaRecordExportBatchMapper {

    @Insert({
            "insert into `avaya_record_export_batch` ("
                    + "	`from_time`, `to_time`, `num_total`, "
                    + " `num_success`, `file_path`, `source_id`, `job_type`, "
                    + " `begin_time`, `end_time`, `result`"
                    + ") values ("
                    + "	#{fromTime}, #{toTime}, #{numTotal}, "
                    + " #{numSuccess}, #{filePath}, #{sourceId}, #{jobType}, "
                    + " #{beginTime}, #{endTime}, #{result}"
                    + ")"
    })
    int insert(AvayaRecordExportBatch record);


    @Update({
            "update `avaya_record_export_batch` set"
                    + "	`from_time` = #{fromTime}, `to_time` = #{toTime}, "
                    + "	`num_total` = #{numTotal}, `num_success` = #{numSuccess}, "
                    + "	`file_path` = #{filePath}, `source_id` = #{sourceId}, "
                    + "	`begin_time` = #{beginTime}, `end_time` = #{endTime}, "
                    + "	`result` = #{result} ",
            "order by id desc limit 1"
    })
    int updateByPrimaryKey(AvayaRecordExportBatch record);

    // 直接执行SQL语句工具
    @Update({"${sql}"})
    int updateBySql(@Param("sql") String sqlString);

    @Select({"${sql}"})
    @ResultMap("BaseResultMap")
    List<AvayaRecordExportBatch> selectBySql(@Param("sql") String sqlString);

    @Select({"${sql}"})
    int countBySql(@Param("sql") String sqlString);

    @Select({"${sql}"})
    @ResultMap("BaseResultMap")
    AvayaRecordExportBatch getLatestExportBatches(@Param("sql") String sqlString);

}
