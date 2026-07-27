package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.CompanyAssignedSubjectInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyAssignedSubjectInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * CompanyAssignedSubjectInfoDAO
 *
 * @author shijianpeng
 */
public interface CompanyAssignedSubjectInfoDAO extends CompanyAssignedSubjectInfoMapper {
    /**
     * 根据公司Code查询
     *
     * @param companyCode 公司Code
     * @return List<CompanyAssignedSubjectInfo>
     */
    List<CompanyAssignedSubjectInfo> selectByCompanyCode(@Param("companyCode") String companyCode);

    /**
     * 根据公司Code查询
     *
     * @param companyCode 公司Code
     * @return CompanyAssignedSubjectInfo
     */
    CompanyAssignedSubjectInfo selectByCompanyCodeAndFullName(@Param("companyCode") String companyCode);

    /**
     * 根据统一社会信用代码统计
     *
     * @param excludeCompanyCode excludeCompanyCode
     * @param socialCreditCode   socialCreditCode
     * @return int
     */
    int countBySocialCreditCode(@Param("excludeCompanyCode") String excludeCompanyCode, @Param("socialCreditCode") String socialCreditCode);

    /**
     * 根据统一社会信用代码查询
     *
     * @param socialCreditCode socialCreditCode
     * @return CompanyAssignedSubjectInfo
     */
    CompanyAssignedSubjectInfo selectBySocialCreditCode(@Param("socialCreditCode") String socialCreditCode);
}