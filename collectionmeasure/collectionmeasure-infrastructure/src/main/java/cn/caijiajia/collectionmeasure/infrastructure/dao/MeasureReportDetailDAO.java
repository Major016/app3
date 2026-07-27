package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureReportDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 *绩效详单明细数据操作层
 * @author admin
 */
public interface MeasureReportDetailDAO extends MeasureReportDetailMapper {
    void batchInsert(@Param("measureReportDetails") List<MeasureReportDetail> measureReportDetails);
}
