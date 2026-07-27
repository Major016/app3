package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.vo.BadgeShowVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeBaseInfoMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * BadgeBaseInfoDAO
 *
 * @author qiumingli
 */
public interface BadgeBaseInfoDAO extends BadgeBaseInfoMapper {
    /**
     * 获取运行且有效时间内的中的徽章任务
     *
     * @param now        当前时间
     * @param tenantCode 租户编码
     * @return List<BadgeShowVo>
     */
    List<BadgeShowVo> getBadgeShowDataByEffectiveTime(@Param("now") Date now, @Param("tenantCode") String tenantCode);

    /**
     * 获取徽章任务基础数据
     *
     * @param badgeKeys   徽章编码
     * @param tenantCode 租户编码
     * @return List<BadgeShowVo>
     */
    List<BadgeShowVo> getBadgeBaseDataByKeyAndTenantCode(@Param("badgeKeys") List<String> badgeKeys, @Param("tenantCode") String tenantCode);

    /**
     * 获取运行且有效时间内的中的某方案的徽章任务
     * @param now        当前时间
     * @param tenantCode 租户编码
     * @param planCode   方案编码
     * @return List<String>
     */
    List<String> getBadgeShowDataByEffectiveTimeAndPlanAndTenant(@Param("now") Date now, @Param("tenantCode") String tenantCode, @Param("planCode") String planCode);
}
