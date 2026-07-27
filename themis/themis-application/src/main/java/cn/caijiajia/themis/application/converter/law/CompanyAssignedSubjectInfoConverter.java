package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.dto.req.law.CompanyAssignedSubjectInfoUpdateReq;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectInfoResp;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectSimpleInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyAssignedSubjectInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Company assigned subject info converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/13
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CompanyAssignedSubjectInfoConverter {

    /**
     * 受让主体DB数据转为响应体
     *
     * @param companyAssignedSubjectInfo companyAssignedSubjectInfo
     * @return CompanyAssignedSubjectInfoResp company assigned subject info resp
     */
    CompanyAssignedSubjectInfoResp toAssignedSubjectInfoResp(CompanyAssignedSubjectInfo companyAssignedSubjectInfo);

    /**
     * 受让主体DB数据转为响应体
     *
     * @param companyAssignedSubjectInfo companyAssignedSubjectInfo
     * @return CompanyAssignedSubjectInfoResp company assigned subject simple info resp
     */
    CompanyAssignedSubjectSimpleInfoResp toSimpleAssignedSubjectInfoResp(CompanyAssignedSubjectInfo companyAssignedSubjectInfo);

    /**
     * toAssignedSubjectInfoResp
     *
     * @param companyAssignedSubjectInfo companyAssignedSubjectInfo
     * @return List<CompanyAssignedSubjectSimpleInfoResp> list
     */
    List<CompanyAssignedSubjectSimpleInfoResp> toSimpleAssignedSubjectInfoResp(List<CompanyAssignedSubjectInfo> companyAssignedSubjectInfo);

    /**
     * assignedSubjectInfoResp2assignedSubjectInfo
     *
     * @param assignedSubjectInfoUpdateReqList assignedSubjectInfoUpdateReqList
     * @return List<CompanyAssignedSubjectInfo> list
     */
    List<CompanyAssignedSubjectInfo> assignedSubjectInfoUpdateReq2assignedSubjectInfo(List<CompanyAssignedSubjectInfoUpdateReq> assignedSubjectInfoUpdateReqList);
}
