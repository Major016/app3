package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.domain.perform.PerformComparisonRatioDetail;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformRatioDetailMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PerformRatioDetailDAO
 *
 * @author shijianpeng
 */
public interface PerformRatioDetailDAO extends PerformRatioDetailMapper {

    /**
     * 根据comparisonCode、ratioCode查询
     *
     * @param comparisonCode comparisonCode
     * @param ratioCode      ratioCode
     * @return List<PerformComparisonRatioDetail>
     */
    List<PerformComparisonRatioDetail> selectByComparisonCodeAndRatioCode(@Param("comparisonCode") String comparisonCode, @Param("ratioCode") String ratioCode);

}
