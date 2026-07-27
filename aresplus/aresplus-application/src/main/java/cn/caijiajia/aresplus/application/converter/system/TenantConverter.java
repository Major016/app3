package cn.caijiajia.aresplus.application.converter.system;

import cn.caijiajia.aresplus.dto.req.system.TenantAddReq;
import cn.caijiajia.aresplus.dto.req.system.TenantUpdateReq;
import cn.caijiajia.aresplus.dto.resp.system.TenantGetResp;
import cn.caijiajia.aresplus.dto.resp.system.TenantListResp;
import cn.caijiajia.aresplus.dto.resp.system.TenantResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcTenant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * TenantConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TenantConverter {

    /**
     * toPlcTenant
     *
     * @param req req
     * @return PlcTenant
     */
    PlcTenant toPlcTenant(TenantAddReq req);

    /**
     * toPlcTenant
     *
     * @param req req
     * @return PlcTenant
     */
    PlcTenant toPlcTenant(TenantUpdateReq req);

    /**
     * toTenantListResp
     *
     * @param plcTenants plcTenants
     * @return TenantListResp
     */
    TenantListResp toTenantListResp(PlcTenant plcTenants);

    /**
     * toTenantResp
     *
     * @param plcTenantList plcTenantList
     * @return List<TenantResp>
     */
    List<TenantResp> toTenantResp(List<PlcTenant> plcTenantList);

    /**
     * toTenantGetResp
     *
     * @param plcTenant plcTenant
     * @return TenantGetResp
     */
    TenantGetResp toTenantGetResp(PlcTenant plcTenant);

}