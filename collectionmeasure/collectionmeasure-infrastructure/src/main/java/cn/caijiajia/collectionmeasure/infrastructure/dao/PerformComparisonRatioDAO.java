package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.domain.perform.PerformComparisonRatio;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformComparisonRatioMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PerformComparisonRatioDAO
 *
 * @author shijianpeng
 */
public interface PerformComparisonRatioDAO extends PerformComparisonRatioMapper {

    /**
     * 根据comparisonCode查询
     *
     * @param comparisonCode comparisonCode
     * @return List<PerformComparisonRatio>
     */
    List<PerformComparisonRatio> selectByComparisonCode(@Param("comparisonCode") String comparisonCode);

}
