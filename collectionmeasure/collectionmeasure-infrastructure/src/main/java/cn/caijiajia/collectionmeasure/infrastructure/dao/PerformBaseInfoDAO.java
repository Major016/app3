package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformBaseInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseInfo;

import java.util.List;

/**
 * PerformBaseInfoDAO
 *
 * @author shijianpeng
 */
public interface PerformBaseInfoDAO extends PerformBaseInfoMapper {

    /**
     * 批量插入
     *
     * @param performBaseInfoList performBaseInfoList
     * @return int
     */
    int batchInsert(List<PerformBaseInfo> performBaseInfoList);

    /**
     * 根据Id查询
     *
     * @param ids ids
     * @return List<PerformBaseInfo>
     */
    List<PerformBaseInfo> selectByIds(List<Long> ids);
}
