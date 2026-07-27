
package cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityAsrInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author andone1024
 * @date 2022/4/1
 * description: QualityAsrInfoMapper
 */
public interface QualityAsrInfoMapper extends BaseMapper<QualityAsrInfo> {


    @Select("select quality_callback_log_id from quality_asr_info where source_id =#{sourceId} order by created_at desc limit 1")
    Long latestCallbackId(@Param("sourceId") String sourceId);
}
