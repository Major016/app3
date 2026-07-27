package cn.fintecher.fplms.service.converter;

import cn.caijiajia.cdr.domain.call.CallRecordBo;
import cn.caijiajia.cdr.dto.resp.record.CallRecordQueryResponse;
import cn.fintecher.fplms.common.bo.HeccCallResultReturnBo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 话务数据转换
 *
 * @ClassName HeccCallResultReturnConverter
 * @Author liuyafei
 * @Date 2025/7/7 20:49
 * @Version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface HeccCallResultReturnConverter {
    /**
     * 话务数据消息转换bo
     *
     * @param callRecordBo callRecordBo
     * @return CallResultReturnBo
     */
    HeccCallResultReturnBo callRecordBo2ResultBo(CallRecordBo callRecordBo);

    /**
     * 话务数据接口转换bo
     *
     * @param callRecordQueryResponse callRecordQueryResponse
     * @return CallResultReturnBo
     */
    HeccCallResultReturnBo callRecordQueryResponse2ResultBo(cn.caijiajia.cdr.dto.resp.record.CallRecordBo callRecordQueryResponse);
}
