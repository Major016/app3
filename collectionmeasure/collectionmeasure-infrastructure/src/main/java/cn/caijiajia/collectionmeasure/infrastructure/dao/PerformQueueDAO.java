package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformQueueMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueue;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PerformQueueDAO
 *
 * @author shijianpeng
 */
public interface PerformQueueDAO extends PerformQueueMapper {

    /**
     * 查询队列名称
     *
     * @param isDeleted 是否删除
     * @param tenantCode 业务线
     * @return List<String>
     */
    List<String> selectQueueName(@Param("isDeleted") Integer isDeleted, @Param("tenantCode") String tenantCode);

    /**
     * 查询简单的信息
     *
     * @param isDeleted 是否删除
     * @return List<PerformQueue>
     */
    List<PerformQueue> selectSimpleByIsDeleted(@Param("isDeleted") Integer isDeleted);

    /**
     * 批量查询
     *
     * @param isDeleted 是否删除
     * @param tenantCode 业务线
     * @return List<PerformQueue>
     */
    List<PerformQueue> selectSimpleByIsDeletedAndTenantCode(@Param("isDeleted")Integer isDeleted, @Param("tenantCode")String tenantCode);
}
