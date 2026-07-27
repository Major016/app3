package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.BadgeTrialQueryReq;
import cn.caijiajia.collectionmeasure.dto.req.BadgeTrialResultQueryReq;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeTrialTaskResultShowResp;
import cn.caijiajia.collectionmeasure.dto.resp.BadgeTrialTaskShowResp;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeAchieveTaskDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveTaskDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * BadgeAchieveTaskDetailDAO
 *
 * @author qiumingli
 */
public interface BadgeAchieveTaskDetailDAO extends BadgeAchieveTaskDetailMapper {
    /**
     * taskIds+用户获取用户达成值
     * @param taskIds taskIds
     * @param userName userName
     * @return List<BadgeAchieveTaskDetail>
     */
    List<BadgeAchieveTaskDetail> getRealRunPlanResultByTaskIds(@Param("taskIds") List<String> taskIds, @Param("userName") String userName);

    /**
     * 分页查询试跑任务列表。
     *
     * @param req      查询条件
     * @param offset   偏移量（从 0 开始）
     * @param pageSize 每页条数
     * @return 任务行列表
     */
    List<BadgeTrialTaskShowResp> selectTrialTasks(@Param("req") BadgeTrialQueryReq req,
                                                  @Param("offset") int offset,
                                                  @Param("pageSize") int pageSize);

    /**
     * 统计满足条件的试跑任务总数。
     *
     * @param req 查询条件
     * @return 总记录数
     */
    int countTrialTasks(@Param("req") BadgeTrialQueryReq req);

    /**
     * 查询最近一条试跑任务（按时间倒序）。
     *
     * @param tenantCode 租户编码
     * @param badgeKey   徽章代码
     * @return 最近一条任务
     */
    BadgeAchieveTask selectLatestTrial(@Param("tenantCode") String tenantCode,
                                       @Param("badgeKey") String badgeKey);

    /**
     * 查询最近一条「成功」状态的试跑任务（按时间倒序）。
     *
     * @param tenantCode 租户编码
     * @param badgeKey   徽章代码
     * @return 最近成功任务
     */
    BadgeAchieveTask selectLatestSuccessfulTrial(@Param("tenantCode") String tenantCode,
                                                 @Param("badgeKey") String badgeKey);

    /**
     * 分页查询试跑结果明细。
     *
     * @param req      查询条件
     * @param offset   偏移量（从 0 开始）
     * @param pageSize 每页条数
     * @return 结果行列表
     */
    List<BadgeTrialTaskResultShowResp> selectTrialResults(@Param("req") BadgeTrialResultQueryReq req,
                                                          @Param("offset") int offset,
                                                          @Param("pageSize") int pageSize);

    /**
     * 统计满足条件的试跑结果明细总数。
     *
     * @param req 查询条件
     * @return 总记录数
     */
    long countTrialResults(@Param("req") BadgeTrialResultQueryReq req);

    /**
     * 查询所有「成功」状态的试跑结果
     *
     * @param req 查询条件
     * @return 结果行列表
     */
    List<BadgeTrialTaskResultShowResp> selectTrialResultsAllSuccess(@Param("req") BadgeTrialResultQueryReq req);

    /**
     * 查询所有试跑结果
     *
     * @param req 查询条件
     * @return 结果行列表
     */
    List<BadgeTrialTaskResultShowResp> selectTrialResultsAll(@Param("req") BadgeTrialResultQueryReq req);

    /**
     * 批量新增
     * @param details   details
     */
    void insertBatch(@Param("details")List<BadgeAchieveTaskDetail> details);
}
