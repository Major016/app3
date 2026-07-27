package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
@Repository
public interface PersonManagementTaskExtMapper {

    /**
     * 分片查询需要调度任务
     * @param shardingTotal
     * @param shardingItem
     * @return List<PersonManagementTask>
     */
    List<PersonManagementTask> findNeedExecuteTasksSharding(@Param("shardingTotal")Integer shardingTotal,
                                                            @Param("shardingItem")Integer shardingItem);

}
