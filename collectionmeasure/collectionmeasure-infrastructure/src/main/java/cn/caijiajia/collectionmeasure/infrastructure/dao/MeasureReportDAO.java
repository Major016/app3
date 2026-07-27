package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.MeasureReportPageReq;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureReportPageResp;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureReportMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 绩效详单数据操作层
 * @author qiumingli
 */
public interface MeasureReportDAO extends MeasureReportMapper {
    /**
     * 分页查询
     * @param req MeasureReportPageReq
     * @return List<MeasureReportPageResp>
     */
    List<MeasureReportPageResp> page(@Param("data") MeasureReportPageReq req);
}
