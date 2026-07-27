package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformCityBaseMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformCityBase;

import java.util.List;

/**
 * PerformCityBaseDAO
 *
 * @author shijianpeng
 */
public interface PerformCityBaseDAO extends PerformCityBaseMapper {

    /**
     * 批量插入
     *
     * @param performCityBases performCityBases
     * @return int
     */
    int batchInsert(List<PerformCityBase> performCityBases);

    /**
     * 批量更新
     *
     * @param performCityBases performCityBases
     * @return int
     */
    int batchUpdate(List<PerformCityBase> performCityBases);

}
