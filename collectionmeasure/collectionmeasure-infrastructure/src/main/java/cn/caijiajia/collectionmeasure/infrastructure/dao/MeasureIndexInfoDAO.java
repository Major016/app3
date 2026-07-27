package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureIndexInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Vinson
 * @description: 指标的自定义DAO持久化接口
 * @date 2023/7/20 15:27
 */

public interface MeasureIndexInfoDAO extends MeasureIndexInfoMapper {

    /**
     * 根据指标Code查询
     *
     * @param indexCode indexCode
     * @return MeasureIndexInfo
     */
    MeasureIndexInfo selectByIndexCode(@Param("indexCode") String indexCode);

    /**
     * 根据指标Code统计
     *
     * @param indexCode indexCode
     * @return int
     */
    int countByIndexCode(@Param("indexCode") String indexCode);

    /**
     * 根据指标Code查询
     *
     * @param indexCodeList indexCodeList
     * @return List<MeasureIndexInfo>
     */
    List<MeasureIndexInfo> selectByIndexCodeList(@Param("indexCodeList") List<String> indexCodeList);

    /**
     * 查询依赖的所有父级指标
     *
     * @param indexCode indexCode
     * @param status    status
     * @return List<MeasureIndexInfo>
     */
    List<MeasureIndexInfo> selectInSubIndexCodesByCode(@Param("indexCode") String indexCode, @Param("status") String status);
}
