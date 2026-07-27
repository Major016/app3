package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author system
 */
@Component
public interface AiRobotVersionInfoMapper extends BaseMapper<AiRobotVersionInfo> {

    /**
     * 查詢機械人版本
     * @param aiRobotId
     * @return List
     */
    List<AiRobotVersionInfo> selectVersionListByAiRobotId(String aiRobotId);

    /**
     * 查詢生效中的機械人版本
     * @param aiRobotId
     * @return AiRobotVersionInfo
     */
    AiRobotVersionInfo selectEffectiveVersionByAiRobotId(String aiRobotId);

    /**
     * 查詢最新機械人版本
     * @param aiRobotId
     * @return AiRobotVersionInfo
     */
    AiRobotVersionInfo selectLatestVersionByAiRobotId(String aiRobotId);

    /**
     * 根据 ai_robot_id 和 version 软删除指定版本
     *
     * @param aiRobotId 机器人唯一ID
     * @param version 版本号
     * @param updatedBy 更新人
     * @return 删除的记录数（0 或 1）
     */
    int softDeleteByAiRobotIdAndVersion(
            @Param("aiRobotId") String aiRobotId,
            @Param("version") Integer version,
            @Param("updatedBy") String updatedBy,
            @Param("updaterName") String updaterName
    );

    int updatePromptInfoByAiRobotIdAndVersion(
            @Param("aiRobotId") String aiRobotId,
            @Param("version") Integer version,
            @Param("userPromptInfo") String userPromptInfo,
            @Param("systemPromptInfo") String systemPromptInfo,
            @Param("userData") String userData,
            @Param("updatedBy") String updatedBy,
            @Param("updaterName") String updaterName
    );

    /**
     * 查询机器人版本（ 5=生效中，7=灰度中）
     * @param aiRobotId
     * @return List
     */
    List<AiRobotVersionInfo> selectActiveVersions(String aiRobotId);
}