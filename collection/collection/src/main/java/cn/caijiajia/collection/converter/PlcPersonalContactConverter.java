package cn.caijiajia.collection.converter;

import cn.caijiajia.collection.ares.domain.PlcPersonalContact;
import cn.caijiajia.collection.dto.PlcPersonalContactResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2024/1/24
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlcPersonalContactConverter {
    /**
     * plcPersonalContact2PlcPersonalContactResp
     * @param plcPersonalContact
     * @return PlcPersonalContactResp
     */
    PlcPersonalContactResp plcPersonalContact2PlcPersonalContactResp(PlcPersonalContact plcPersonalContact);
}
