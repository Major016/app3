package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.dto.req.law.CompanyAssignedSubjectInfoUpdateReq;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectInfoResp;
import cn.caijiajia.themis.dto.resp.law.CompanyAssignedSubjectSimpleInfoResp;
import cn.caijiajia.themis.dto.resp.law.CompanyCoprRepmtAccResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyAssignedSubjectInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyCoprRepmtAcctInfo;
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
public interface CompanyCoprRepmtAcctInfoConverter {


    /**
     * toAssignedSubjectInfoResp
     *
     * @param companyAssignedSubjectInfo companyAssignedSubjectInfo
     * @return List<CompanyCoprRepmtAccResp> list
     */
    List<CompanyCoprRepmtAccResp> toSimpleCompanyCoprRepmtAcctInfo(List<CompanyCoprRepmtAcctInfo> companyAssignedSubjectInfo);

    /**
     * 将更新请求转换为公司法人报告账户响应信息
     * 此方法用于处理从更新请求到公司法人报告账户响应的转换过程，主要用于数据的映射和转换
     *
     * @param companyCoprRepmtAccResp 公司法人报告账户响应对象列表，代表了待处理的更新请求数据
     * @return 返回一个转换后的公司法人报告账户信息列表，用于进一步的处理或响应
     */
    List<CompanyCoprRepmtAcctInfo> updateReq2companyCoprRepmtAccResp(List<CompanyCoprRepmtAccResp> companyCoprRepmtAccResp);


}
