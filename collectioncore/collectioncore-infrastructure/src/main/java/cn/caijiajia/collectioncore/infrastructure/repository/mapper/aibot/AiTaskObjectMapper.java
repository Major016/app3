package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskObject;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Title: AiTaskObjectMapper
 * Description: AiTaskObjectMapper
 * Copyright: 数禾科技 Copyright(c) 2025-10-22
 *
 * @author sukailiang
 */
@Component
public interface AiTaskObjectMapper extends BaseMapper<AiTaskObject> {
    List<AiTaskObject> queryAiTaskObjectByCondition(@Param("taskNo") String taskNo, @Param("pageSize") Integer pageSize, @Param("offset") Integer offset);
}
