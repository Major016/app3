package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.CompanyExtraInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyExtraInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * CompanyExtraInfoDAO
 *
 * @author shijianpeng
 */
public interface CompanyExtraInfoDAO extends CompanyExtraInfoMapper {
    /**
     * 根据公司Code获取公司扩展信息
     *
     * @param companyCode companyCode
     * @return Long
     */
    Long selectIdByCompanyCode(@Param("companyCode") String companyCode);

    /**
     * 根据公司Code获取公司扩展信息
     *
     * @param companyCode companyCode
     * @return CompanyExtraInfo
     */
    CompanyExtraInfo selectByCompanyCode(@Param("companyCode") String companyCode);

    /**
     * 根据公司Code获取公司扩展信息
     *
     * @param companyCodeList companyCodeList
     * @return List<CompanyExtraInfo>
     */
    List<CompanyExtraInfo> selectByCompanyCodeList(@Param("companyCodeList") List<String> companyCodeList);

    /**
     * 根据统一社会信用代码统计
     *
     * @param excludeCompanyCode excludeCompanyCode
     * @param socialCreditCode   socialCreditCode
     * @return int
     */
    int countBySocialCreditCode(@Param("excludeCompanyCode") String excludeCompanyCode, @Param("socialCreditCode") String socialCreditCode);

    /**
     * 根据类型，获取公司Code
     *
     * @param type 类型
     * @return List<String>
     */
    List<String> selectCompanyCodeByType(@Param("type") String type);
}