package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.dto.req.IndexInfoAddReq;
import cn.caijiajia.collectionmeasure.dto.req.IndexInfoModifyReq;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 指标转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MeasureIndexInfoConverter {

    /**
     * 指标DB转化为查询结果
     *
     * @param req MeasureIndexInfo
     * @return MeasureIndexInfoResp
     */
    MeasureIndexInfoResp toIndexInfoResp(MeasureIndexInfo req);

    /**
     * 指标DB转化为详情结果
     *
     * @param req MeasureIndexInfo
     * @return MeasureIndexDetailResp
     */
    MeasureIndexDetailResp toIndexDetailResp(MeasureIndexInfo req);

    /**
     * 新增REQ转化为DB
     * @param req IndexInfoAddReq
     * @return MeasureIndexInfo
     */
    MeasureIndexInfo toAddIndexInfo(IndexInfoAddReq req);

    /**
     * 修改REQ转化为DB
     * @param req IndexInfoModifyReq
     * @return MeasureIndexInfo
     */
    MeasureIndexInfo toModifyIndexInfo(IndexInfoModifyReq req);

    /**
     * 指标DB转化为指标VO
     *
     * @param req MeasureIndexInfo
     * @return MeasureIndexTreeVo
     */
    MeasureIndexTreeVo toIndexTreeVo(MeasureIndexInfo req);
}