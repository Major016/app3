package cn.caijiajia.aresplus.application.converter;



import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 委外转换
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OutSourceConverter {

    /**
     * 将基础外包案例池请求转换为外包查询视图对象。
     *
     * @param casePoolRequest 基础外包案例池请求对象，包含对外包案例池查询的参数信息。
     * @return OutsourceQueryVo 外包查询视图对象，封装了根据请求查询到的外包案例池的数据信息。
     */
    @Mapping(target = "overdueStatus", ignore = true)
    @Mapping(target = "batchNoList", ignore = true)
    OutsourceQueryVo toOutsourceQueryVo(BaseOutSourceCasePoolRequest casePoolRequest);


}
