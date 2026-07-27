package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.TagRequestLogMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.TagRequestLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * TagRequestLogDAO
 *
 * @author shijianpeng
 */
public interface TagRequestLogDAO extends TagRequestLogMapper {

    /**
     * 根据场景，状态查询
     *
     * @param sceneKey   场景key
     * @param sceneValue 场景值
     * @param status     状态
     * @return int
     */
    int countBySceneKeyAndSceneValueAndStatus(@Param("sceneKey") String sceneKey, @Param("sceneValue") String sceneValue,
                                              @Param("status") String status);

    /**
     * 根据请求号查询
     *
     * @param requestSerial 请求号
     * @return TagRequestLog
     */
    TagRequestLog selectByRequestSerial(@Param("requestSerial") String requestSerial);

    /**
     * 根据状态，分配以及限制条数查询
     *
     * @param status        状态
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @param batchSize     大小
     * @return List<String>
     */
    List<String> selectByStatusSharding(@Param("status") String status,
                                        @Param("shardingTotal") Integer shardingTotal,
                                        @Param("shardingItem") Integer shardingItem,
                                        @Param("batchSize") Integer batchSize
    );
}
