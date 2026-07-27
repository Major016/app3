package cn.caijiajia.aresjob.collectionchannel.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdsAppCollectTobUserDiExtMapper {

    @Select({"select `id` from ads_app_collect_tob_user_di where  " +
            "  (id mod #{shardingTotal})=#{shardingItem} and tenant_code=#{tenantCode} and batch_no=#{batchNo}"})
    List<Long> queryIdsBySharding(@Param("batchNo") String batchNo,
            @Param("shardingTotal") int shardingTotal,
                                  @Param("shardingItem") int shardingItem,
                                  @Param("tenantCode") String tenantCode);

    @Select({"select count(`id`) from ads_app_collect_tob_user_di where  " +
            " tenant_code=#{tenantCode} and batch_no=#{batchNo} "})
    int countIds(@Param("batchNo") String batchNo,@Param("tenantCode") String tenantCode);
}