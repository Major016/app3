package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.domain.bo.QueueConfigBo;
import cn.caijiajia.aresplus.dto.req.system.ConstantAddRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * ConstantConfigConverter
 * @desc
 * @author Vinson
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConstantConfigConverter {

    /**
     * 将常量配置列表转换为常量配置响应列表。
     *
     * @param constantConfigs 原始的常量配置列表，包含一系列的常量配置信息。
     * @return 转换后的常量配置响应列表，每个响应包含一个常量配置的信息。
     */
    List<ConstantConfigResponse> toConstantConfigResponse(List<ConstantConfig> constantConfigs);

    /**
     * toConstantConfig
     *
     * @param req req
     * @return ConstantConfig
     */
    ConstantConfig toConstantConfig(ConstantAddRequest req);

    /**
     * toConstantConfig
     *
     * @param req req
     * @return ConstantConfig
     */
    ConstantConfig toConstantConfig(ConstantUpdateRequest req);

}