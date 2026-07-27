package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanDAO extends MeasurePlanMapper {

    /**
     * 根据方案Code查询
     *
     * @param planCode  planCode
     * @param isDeleted isDeleted
     * @return MeasurePlan
     */
    MeasurePlan selectByPlanCode(@Param("planCode") String planCode, @Param("isDeleted") Integer isDeleted);

    /**
     * 根据方案Code查询
     *
     * @param planCodes 方案Code
     * @param status    状态
     * @param isDeleted isDeleted
     * @return List<MeasurePlan>
     */
    List<MeasurePlan> selectByPlanCodes(@Param("planCodes") List<String> planCodes,
                                        @Param("status") String status,
                                        @Param("isDeleted") Integer isDeleted);

    /**
     * 重写insert方法，calculationDay，calculateType不判断null值
     * @param record MeasurePlan
     * @return int
     */
    int insertSelectiveNew(MeasurePlan record);

    /**
     * 重写update方法，calculationDay，calculateType不判断null值
     * @param record MeasurePlan
     * @return int
     */
    int updateByPrimaryKeySelectiveNew(MeasurePlan record);

}