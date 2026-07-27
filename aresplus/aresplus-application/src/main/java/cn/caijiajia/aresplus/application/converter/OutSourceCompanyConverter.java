package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCompany;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * OutSourceCompanyConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OutSourceCompanyConverter {

    /**
     * plcOutSourceCompany2Response
     *
     * @param plcOutSourceCompany plcOutSourceCompany
     * @return OutSourceCompanyResponse
     */
    OutSourceCompanyResponse plcOutSourceCompany2Response(PlcOutSourceCompany plcOutSourceCompany);

    /**
     * plcOutSourceCompany2Response
     *
     * @param plcOutSourceCompanyList plcOutSourceCompanyList
     * @return List<OutSourceCompanyResponse>
     */
    List<OutSourceCompanyResponse> plcOutSourceCompany2Response(List<PlcOutSourceCompany> plcOutSourceCompanyList);
}
