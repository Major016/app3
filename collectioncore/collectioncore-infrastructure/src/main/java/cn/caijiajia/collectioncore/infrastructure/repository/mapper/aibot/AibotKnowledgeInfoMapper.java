package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotKnowledgeInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 机器人知识信息 Mapper
 *
 * @author system
 */
@Component
public interface AibotKnowledgeInfoMapper extends BaseMapper<AibotKnowledgeInfo> {

    /**
     * 根据机器人ID查询知识列表
     *
     * @param aiRobotId 机器人ID
     * @return 知识列表
     */
    List<AibotKnowledgeInfo> selectByAiRobotId(@Param("aiRobotId") String aiRobotId);

    /**
     * 根据机器人ID和知识code查询
     *
     * @param aiRobotId 机器人ID
     * @param knowledgeCode 知识code
     * @return 知识信息
     */
    AibotKnowledgeInfo selectByAiRobotIdAndKnowledgeCode(
            @Param("aiRobotId") String aiRobotId,
            @Param("knowledgeCode") String knowledgeCode
    );

    /**
     * 根据知识code查询关联的机器人列表
     *
     * @param knowledgeCode 知识code
     * @return 机器人知识关联列表
     */
    List<AibotKnowledgeInfo> selectByKnowledgeCode(@Param("knowledgeCode") String knowledgeCode);

    /**
     * 批量删除机器人的知识关联
     *
     * @param aiRobotId 机器人ID
     * @param knowledgeCodes 知识code列表
     * @return 删除的记录数
     */
    int batchDeleteByAiRobotIdAndKnowledgeCodes(
            @Param("aiRobotId") String aiRobotId,
            @Param("knowledgeCodes") List<String> knowledgeCodes
    );
}
