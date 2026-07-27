package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.CollectionPredictCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface PredictCallMapper extends BaseMapper<CollectionPredictCallRecord> {

    @Select("select distinct rule_code from collection_predict_call_record where batch_no = #{batchNo} and`status` is null")
    List<String> getRuleCodes(@Param("batchNo") String batchNo);
}
