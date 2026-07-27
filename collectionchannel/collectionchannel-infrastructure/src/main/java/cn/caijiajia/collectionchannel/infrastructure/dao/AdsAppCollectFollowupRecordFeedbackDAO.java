package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectFollowupRecordFeedbackMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The interface Ads app collect followup record feedback dao.
 */
@Repository
public interface AdsAppCollectFollowupRecordFeedbackDAO extends AdsAppCollectFollowupRecordFeedbackMapper {

    /**
     * Select ids list.
     *
     * @param batchNo    the batch no
     * @param tenantCode the tenant code
     * @return the list
     */
    @Select({"select",
            "`id`",
            "from `ads_app_collect_followup_record_feedback`",
            "where `tenant_code` = #{tenantCode,jdbcType=VARCHAR}",
            "and `batch_no` = #{batchNo,jdbcType=VARCHAR}"})
    List<Long> selectIds(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);
}