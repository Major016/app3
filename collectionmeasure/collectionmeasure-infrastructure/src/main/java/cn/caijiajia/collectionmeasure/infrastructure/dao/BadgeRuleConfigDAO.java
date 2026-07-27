package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.BadgeListConfigQueryReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeConfigDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeConfigListShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.SelectElementResp;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeRuleConfigMapper;
import org.apache.ibatis.annotations.Param;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * BadgeRuleConfigDAO
 *
 * @author qiumingli
 */
public interface BadgeRuleConfigDAO extends BadgeRuleConfigMapper {

    /**
     * 按 badgeKey 清空规则的有效期字段（effect_time、expire_time 等），并记录更新信息。
     *
     * @param badgeKey  徽章代码
     * @param updatedBy 更新人
     * @param updatedAt 更新时间
     * @param tenantCode 业务线(租户)代码
     * @return 受影响行数
     */
    int clearEffectAndExpireByBadgeKey(@Param("badgeKey") String badgeKey,
                                       @Param("tenantCode") String tenantCode,
                                       @Param("updatedBy") String updatedBy,
                                       @Param("updatedAt") Date updatedAt);

    /**
     * 分页查询徽章配置列表。
     *
     * @param req      查询条件
     * @param offset   偏移量（从 0 开始）
     * @param pageSize 每页条数
     * @return 列表数据
     */
    List<BadgeConfigListShowResp> selectBadgeList(@Param("req") BadgeListConfigQueryReq req,
                                                  @Param("offset") int offset,
                                                  @Param("pageSize") int pageSize);

    /**
     * 统计符合条件的徽章配置总数。
     *
     * @param req 查询条件
     * @return 总数量
     */
    long countBadgeList(@Param("req") BadgeListConfigQueryReq req);

    /**
     * 查询单个徽章的配置详情。
     *
     * @param badgeKey   徽章代码
     * @param tenantCode 业务线(租户)代码
     * @return 详情
     */
    BadgeConfigDetailResp selectBadgeDetail(@Param("badgeKey") String badgeKey, @Param("tenantCode") String tenantCode);

    /**
     * 查询所有可用于下拉框的徽章选项。
     *
     * @param tenantCode 业务线(租户)代码
     * @return 下拉选项列表
     */
    List<SelectElementResp> selectAllBadgeOptions(@Param("tenantCode") String tenantCode);

    /**
     * 按 badgeKey 清空徽章的领取结果字段（achieve_result 等），并记录更新信息。
     *
     * @param badgeKey  徽章代码
     * @param tenantCode 业务线(租户)代码
     * @param updatedBy 更新人
     * @param updatedAt 更新时间
     * @return 受影响行数
     */
    int clearAchieveResultByBadgeKey(@Param("badgeKey") String badgeKey,
                                     @Param("tenantCode") String tenantCode,
                                     @Param("updatedBy") String updatedBy,
                                     @Param("updatedAt") Date updatedAt);
}
