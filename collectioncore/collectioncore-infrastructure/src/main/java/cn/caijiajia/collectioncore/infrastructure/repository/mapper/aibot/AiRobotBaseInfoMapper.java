package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotManageListReq;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotManageResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotManageVersionInfoResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfoWithVersion;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public interface AiRobotBaseInfoMapper extends BaseMapper<AiRobotBaseInfo> {


    /**
     * 查询所有未删除的机器人名称
     * @param tenant 租户ID(可选),如果提供则按租户过滤
     * @return 机器人名称列表
     **/
    List<String> selectAllRobotNames(@Param("tenant") String tenant);

    /**
     * 插入AI机器人基础信息
     *
     * @param aiRobotBaseInfo 查询条件
     * @return 影响的行数，成功插入返回1
     */
    int insertAiRobotBaseInfo(AiRobotBaseInfo aiRobotBaseInfo);

    /**
     * 根据机器人ID更新机器人名称
     *
     * @param aiRobotId 机器人唯一ID，不能为null或空字符串
     * @param name 新的机器人名称，不能为null或空字符串
     * @param updatedBy 更新人，不能为null
     * @return 影响的行数，1表示成功，0表示机器人不存在或已删除
     */
    int updateNameByRobotId(@Param("aiRobotId") String aiRobotId,
                            @Param("name") String name,
                            @Param("updatedBy") String updatedBy);


    /**
     * 查询机器人以及版本信息
     * @param req list req
     * @return 机器人以及版本信息列表
     */
    List<AiRobotBaseInfoWithVersion>selectAiRobotDetailListWithVersion(AiRobotManageListReq req);

    /**
     * 根据AI机器人ID查询机器人基础信息
     *
     * @param aiRobotId AI机器人ID，不能为null
     * @return 机器人基础信息
     */
    AiRobotBaseInfo selectByAiRobotId(@Param("aiRobotId") String aiRobotId);

    /**
     * 根据AI机器人ID查询机器人详细信息（包含生效版本和最新版本）
     *
     * @param aiRobotId AI机器人ID，不能为null
     * @return 机器人详细信息（包含版本信息），如果不存在或已删除则返回null
     */
    AiRobotBaseInfoWithVersion selectAiRobotDetailWithVersion(@Param("aiRobotId") String aiRobotId);

    /**
     * 根据状态查询机器人ID和名称列表
     *
     * @return 机器人基础信息列表（仅包含id和name字段）
     */
    List<AiRobotSimpleVo> selectActiveRobot();

    /**
     * 查詢机器人ID和名称列表
     *
     * @return 机器人基础信息列表（仅包含id和name字段）
     */
    List<AiRobotSimpleVo> selectAllRobot();


    /**
     * 检查机器人名称在指定租户下是否已存在
     *
     * @param name 机器人名称
     * @return 存在的记录数
     */
    @Select("SELECT COUNT(1) FROM ai_robot_base_info " +
            "WHERE name = #{name} ")
    int countByName(@Param("name") String name);


    /**
     * 查询机器人版本复制详情
     *
     * @param aiRobotId 机器人唯一ID
     * @param version 版本号
     * @return 机器人复制详情
     */
    AiRobotManageResp selectCopyDetailByAiRobotId(
            @Param("aiRobotId") String aiRobotId,
            @Param("version") Integer version
    );

    /**
     * 查询机器人复制详情
     *
     * @param aiRobotId 机器人唯一ID
     * @return 机器人复制详情
     */
    AiRobotManageResp selectCopyRobotDetailByAiRobotId(
            @Param("aiRobotId") String aiRobotId
    );

    /**
     * 根据 ai_robot_id 更新状态
     *
     * @param aiRobotId 机器人唯一ID
     * @param status 新状态值
     * @param updatedBy 更新人
     * @return 更新的记录数
     */
    int updateStatusByAiRobotId(
            @Param("aiRobotId") String aiRobotId,
            @Param("status") Integer status,
            @Param("updatedBy") String updatedBy
    );


    /**
     * 根据 ai_robot_id 软删除
     *
     * @param aiRobotId 机器人唯一ID
     * @param updatedBy 更新人
     * @return 删除的记录数
     */
    int softDeleteByAiRobotId(
            @Param("aiRobotId") String aiRobotId,
            @Param("updatedBy") String updatedBy
    );

    /**
     * 根据AI机器人ID查询机器人详细信息（包含生效版本和最新版本）
     *
     * @param aiRobotId AI机器人ID，不能为null
     * @return 机器人详细信息（包含版本信息），如果不存在或已删除则返回null
     */
    AiRobotManageVersionInfoResp selectAiRobotVersionByAiRobotIdAndVersion(@Param("aiRobotId") String aiRobotId, @Param("version") Integer version);

    /**
     * 根据状态查询机器人ID和名称列表
     *
     * @return 机器人基础信息列表（仅包含id和name字段）
     */
    List<AiRobotSimpleVo> selectActiveRobotByTenant(@Param("tenant") String tenant);

    /**
     * 根据租户和场景查询机器人基础信息
     *
     * @param tenant 租户
     * @param scene 场景
     * @return 机器人基础信息列表
     */
    List<AiRobotBaseInfo> selectByTenantAndScene(@Param("tenant") String tenant, @Param("scene") Integer scene);
}
