package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.req.MeasureReportAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureReportResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReport;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 *详单pojo转换器
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasureReportConverter {
    /**
     * 把MeasureReportAddOrUpdateReq 转换成 MeasureReport
     * @param req MeasureReportAddOrUpdateReq
     * @return MeasureReport
     */
    MeasureReport addReqToMeasureReport(MeasureReportAddOrUpdateReq req);

    /**
     * 把MeasureReport 转换成 MeasureReportResp
     * @param measureReport measureReport
     * @return MeasureReportResp
     */
    MeasureReportResp measureReportToResp(MeasureReport measureReport);
}
