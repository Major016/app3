package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.vo.BadgeShowVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeWearRecordMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeWearRecord;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.UserTenantPair;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * BadgeWearRecordDAO
 *
 * @author qiumingli
 */
public interface BadgeWearRecordDAO extends BadgeWearRecordMapper {
    /**
     * 根据用户名、业务线、数量获取，佩戴类型佩戴徽章key
     * @param userName      用户名
     * @param tenantCode    业务线
     * @param count          数量
     * @param wearTypes     佩戴类型
     * @return  List<String>
     */
    List<String> getBadgeKeysByName(@Param("userName") String userName,
                                    @Param("tenantCode") String tenantCode,
                                    @Param("count") Integer count,
                                    @Param("wearTypes") List<Integer> wearTypes);

    /**
     * 根据徽章key、徽章key、用户名、佩戴类型获取佩戴记录
     *
     * @param badgeSerial 徽章key
     * @param badgeKey    徽章key
     * @param userName    用户名
     * @param wearType    佩戴类型
     * @param tenantCode  业务线
     * @return BadgeWearRecord
     */
    BadgeWearRecord getWearRecordByKeyAndWearTypeAndUserName(@Param("badgeSerial") String badgeSerial,
                                                             @Param("badgeKey") String badgeKey,
                                                             @Param("userName") String userName,
                                                             @Param("wearType") Integer wearType,
                                                             @Param("tenantCode") String tenantCode);

    /**
     * 根据用户名、业务线、数量获取，佩戴类型佩戴徽章key和佩戴类型
     * @param userName      用户名
     * @param tenantCode    业务线
     * @param count          数量
     * @param wearTypes     佩戴类型
     * @return List<BadgeWearRecord>
     */
    List<BadgeWearRecord> getBadgeKeyAndWearTypeByName(@Param("userName") String userName,
                                    @Param("tenantCode") String tenantCode,
                                    @Param("count") Integer count,
                                    @Param("wearTypes") List<Integer> wearTypes);

    /**
     * 根据用户名获取用户徽章展示数据
     * @param userName 用户名
     * @param tenantCode 租户编码
     * @param count 数量
     * @param wearTypes 佩戴类型
     * @return List<BadgeShowResp>
     */
    List<BadgeShowVo> getBadgeShowDataByBadgeKeys(@Param("userName") String userName,
                                                  @Param("tenantCode")String tenantCode,
                                                  @Param("count")Integer count,
                                                  @Param("wearTypes")List<Integer> wearTypes);

    /**
     * 分页查询佩戴徽章的用户和业务线
     * @param offset 偏移量（从 0 开始）
     * @param limit 每页条数
     * @return List<UserTenantPair>
     */
    List<UserTenantPair> pageDistinctTeamWearers(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据用户名、业务线获取该用户的所有团队佩戴记录
     * @param userName userName
     * @param tenantCode tenantCode
     * @return List<BadgeWearRecord>
     */
    List<BadgeWearRecord> listTeamWearByUser(@Param("userName") String userName,
                                             @Param("tenantCode") String tenantCode);

    /**
     * 如果达成编号为空，则更新达成编号
     * @param id id
     * @param achieveNo achieveNo
     * @param updatedBy updatedBy
     * @return int
     */
    int fillAchieveNoIfBlank(@Param("id") Long id,
                             @Param("achieveNo") String achieveNo,
                             @Param("updatedBy") String updatedBy);
}
