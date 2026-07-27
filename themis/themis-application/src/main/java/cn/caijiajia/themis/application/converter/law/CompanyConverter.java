package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyListRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.themis.dto.req.law.CompanyListReq;
import cn.caijiajia.themis.dto.req.law.CompanyUpdateReq;
import cn.caijiajia.themis.dto.resp.law.CompanyConfigResp;
import cn.caijiajia.themis.dto.resp.law.CompanyListResp;
import cn.caijiajia.themis.dto.resp.law.CompanyResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyExtraInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

/**
 * CompanyConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CompanyConverter {
    /**
     * companyListReq2OutSourceCompanyListReq
     *
     * @param req req
     * @return OutSourceCompanyListRequest
     */
    @Mappings({
            @Mapping(source = "pageNum", target = "page"),
            @Mapping(source = "pageSize", target = "size"),
            @Mapping(source = "shortName", target = "companyName"),
            @Mapping(target = "handLevelLike", ignore = true),
            @Mapping(target = "companyCodeList", ignore = true)
    })
    OutSourceCompanyListRequest companyListReq2OutSourceCompanyListReq(CompanyListReq req);

    /**
     * companyList2OutSourceCompanyList
     *
     * @param outSourceCompanyResponse outSourceCompanyResponse
     * @return CompanyListResp
     */
    @Mappings({
            @Mapping(source = "companyName", target = "shortName"),
            @Mapping(source = "companyStatus", target = "status"),
            @Mapping(target = "fullName", ignore = true),
            @Mapping(target = "type", ignore = true),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "updatedBy", ignore = true)
    })
    CompanyListResp outSourceCompanyResponse2CompanyListResp(OutSourceCompanyResponse outSourceCompanyResponse);

    /**
     * outSourceCompanyResponse2CompanyResp
     *
     * @param outSourceCompanyResponse outSourceCompanyResponse
     * @return CompanyResp
     */
    @Mappings({
            @Mapping(source = "companyName", target = "shortName"),
            @Mapping(source = "companyStatus", target = "status"),
            @Mapping(target = "address", ignore = true),
            @Mapping(target = "assignedSubjectInfo", ignore = true),
            @Mapping(target = "dept", ignore = true),
            @Mapping(target = "fullName", ignore = true),
            @Mapping(target = "lawsuitMode", ignore = true),
            @Mapping(target = "legalRepresentative", ignore = true),
            @Mapping(target = "socialCreditCode", ignore = true),
            @Mapping(target = "type", ignore = true),
            @Mapping(target = "assignedSubjectType", ignore = true)
    })
    CompanyResp outSourceCompanyResponse2CompanyResp(OutSourceCompanyResponse outSourceCompanyResponse);

    /**
     * outSourceCompanyResponse2CompanyConfigResp
     *
     * @param  outSourceCompanyResponse outSourceCompanyResponse
     * @return CompanyConfigResp
     */
    @Mappings({
            @Mapping(source = "companyName", target = "shortName"),
            @Mapping(target = "sftpFileConfig", ignore = true)
    })
    CompanyConfigResp outSourceCompanyResponse2CompanyConfigResp(OutSourceCompanyResponse outSourceCompanyResponse);

    /**
     * companyUpdateReq2CompanyExtraInfo
     *
     * @param req req
     * @return CompanyExtraInfo
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "lawsuitMode", ignore = true),
            @Mapping(target = "assignedSubjectType", ignore = true),
            @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedBy", ignore = true),
            @Mapping(target = "updatedAt", ignore = true)
    })
    CompanyExtraInfo companyUpdateReq2CompanyExtraInfo(CompanyUpdateReq req);

    /**
     * companyExtraInfo2CompanyResp
     *
     * @param companyExtraInfo companyExtraInfo
     * @return CompanyResp
     */
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "startWork", ignore = true)
    @Mapping(target = "shortName", ignore = true)
    @Mapping(target = "dept", ignore = true)
    @Mapping(target = "contactPhone", ignore = true)
    @Mapping(target = "contactName", ignore = true)
    @Mapping(target = "contactEmail", ignore = true)
    @Mapping(target = "assignedSubjectInfo", ignore = true)
    @Mapping(target = "lawsuitMode", ignore = true)
    @Mapping(target = "assignedSubjectType", ignore = true)
    CompanyResp companyExtraInfo2CompanyResp(CompanyExtraInfo companyExtraInfo);
}
