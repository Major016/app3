package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.BadgeListQueryReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeListShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.MyAdornBadgeResp;
import cn.caijiajia.collectionmeasure.dto.vo.BadgeShowVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeAchieveRecordMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 勋章达成记录
 */
public interface BadgeAchieveRecordDAO extends BadgeAchieveRecordMapper {

    /**
     * 统计徽章达成记录列表总数
     * @param req 查询条件
     * @return long
     */
    long countBadgeRecordList(@Param("req") BadgeListQueryReq req);

    /**
     * 分页查询徽章达成记录列表
     * @param req 查询条件
     * @param offset 偏移量（从 0 开始）
     * @param pageSize 每页条数
     * @return List<BadgeListShowResp>
     */
    List<BadgeListShowResp> selectBadgeRecordList(@Param("req") BadgeListQueryReq req,
                                                  @Param("offset") int offset,
                                                  @Param("pageSize") int pageSize);

    /**
     * 根据徽章key获取徽章展示名称和url
     *
     * @param badgeKey   徽章key
     * @param tenantCode 租户编码
     * @return BadgeAchieveRecord
     */
    MyAdornBadgeResp getBadgeShowNameAndUrl(@Param("badgeKey") String badgeKey, @Param("tenantCode") String tenantCode);

    /**
     * 根据流水号更新徽章的已领取状态
     * @param badgeSerial 徽章key
     * @param newStatus 新状态
     * @param oldStatus 旧状态
     * @param userName 用户名
     * @return int
     */
    int updateStatusByReceived(@Param("badgeSerial") String badgeSerial, @Param("newStatus") Byte newStatus, @Param("oldStatus") Byte oldStatus, @Param("userName") String userName);

    /**
     * 根据用户名获取用户徽章展示数据
     * @param userName 用户名
     * @param tenantCode 租户编码
     * @return List<BadgeShowResp>
     */
    List<BadgeShowVo> getBadgeShowDataByUserName(@Param("userName") String userName, @Param("tenantCode") String tenantCode);

    /**
     * 根据下级名称获已领取取徽章展示数据
     * @param underlingNames 下级名称
     * @param tenantCode 租户编码
     * @return List<BadgeShowVo>
     */
    List<BadgeShowVo> getBadgeShowDataByUnderlingNames(@Param("underlingNames") List<String> underlingNames, @Param("tenantCode") String tenantCode);

    /**
     * 根据流水号更新徽章的已回收状态
     * @param badgeAchieveRecord 徽章记录
     * @param oldStatusList 旧状态
     * @return int
     */
    int updateStatusByRecycle(@Param("badgeAchieveRecord") BadgeAchieveRecord badgeAchieveRecord, @Param("oldStatusList")List<Byte> oldStatusList);

    /**
     * 查找存在冲突的用户名列表
     * @param tenantCode 租户编码
     * @param badgeKey 徽章key
     * @param userNames 用户名列表
     * @param statuses 状态列表
     * @return List<String>
     */
    List<String> findConflictedUserNames(@Param("tenantCode") String tenantCode,
                                         @Param("badgeKey") String badgeKey,
                                         @Param("userNames") List<String> userNames,
                                         @Param("statuses") List<Byte> statuses);

    /**
     * 根据达成编号查询达成记录
     * @param achieveNo 达成编号
     * @return BadgeAchieveRecord
     */
    BadgeAchieveRecord selectByAchieveNo(@Param("achieveNo") String achieveNo);

    /**
     * 根据流水号更新徽章的审核状态
     * @param achieveNo 达成编号
     * @param newStatus 新状态
     * @param oldStatus 旧状态
     * @param auditor 审核人
     * @return int
     */
    int updateStatusByApprove(@Param("achieveNo") String achieveNo,
                              @Param("newStatus") Byte newStatus,
                              @Param("oldStatus") Byte oldStatus,
                              @Param("auditor") String auditor);

    /**
     * 查询过期待审核的达成记录ID列表
     * @param deadline 截止时间
     * @param lastId 上次查询的最后一个ID
     * @param limit 限制数量
     * @return List<Long>
     */
    List<Long> selectExpiredPendingIds(@Param("deadline") Date deadline,
                                       @Param("lastId") Long lastId,
                                       @Param("limit") int limit);

    /**
     * 批量过期待审核的达成记录
     * @param ids id
     * @param newStatus 新状态
     * @param oldStatus 旧状态
     * @param auditor 审核人
     * @return int
     */
    int batchApproveRejectExpired(@Param("ids") List<Long> ids,
                                  @Param("newStatus") Byte newStatus,
                                  @Param("oldStatus") Byte oldStatus,
                                  @Param("auditor") String auditor);
    /**
     * 下属员工中是否有人已领取指定徽章
     * @param badgeKey   徽章key
     * @param tenantCode 租户
     * @param userNames  下属用户名集合（非空时再查询）
     * @param received   已领取状态（Byte）
     * @return 命中数量（>0 表示有）
     */
    int countReceivedByBadgeAndUsers(@Param("badgeKey") String badgeKey,
                                     @Param("tenantCode") String tenantCode,
                                     @Param("userNames") List<String> userNames,
                                     @Param("received") Byte received);


    /**
     * 根据下级名称获已领取取徽章key和id
     * @param underlingNames 下级名称
     * @param tenantCode 租户编码
     * @return List<BadgeShowVo>
     */
    List<BadgeShowVo> getBadgeKeyAndIdByUnderlingNames(@Param("underlingNames") List<String> underlingNames, @Param("tenantCode") String tenantCode);

    /**
     * 根据id批量获取数据
     * @param ids id
     * @return List<BadgeAchieveRecord>
     */
    List<BadgeAchieveRecord> getDataByIds(@Param("ids") List<Long> ids);

    /**
     * 根据徽章流水号批量获取发放时间数据
     * @param badgeSerials 徽章流水号
     * @return List<BadgeAchieveRecord>
     */
    List<BadgeAchieveRecord> getGrantDateByBadgeSerials(@Param("badgeSerials") List<String> badgeSerials);

    /**
     * 发放时间最早一个的数据的achieve_no
     * @param badgeKey   徽章key
     * @param tenantCode 租户
     * @param userNames   用户名集合
     * @param status      状态
     * @return String
     */
    String selectEarliestAchieveNoByBadgeAndUsers(@Param("badgeKey") String badgeKey,
                                                  @Param("tenantCode") String tenantCode,
                                                  @Param("userNames") List<String> userNames,
                                                  @Param("status") Byte status);

    /**
     * 根据用户名、徽章key、租户查询用户名
     * @param badgeKey   徽章key
     * @param tenantCode 租户
     * @param nameList   用户名集合
     * @return List<String>
     */
    List<String> selectUserNameByUserNameAndKeyAndTenantCode(@Param("badgeKey")String badgeKey,
                                                             @Param("tenantCode") String tenantCode,
                                                             @Param("nameList")List<String> nameList);
}