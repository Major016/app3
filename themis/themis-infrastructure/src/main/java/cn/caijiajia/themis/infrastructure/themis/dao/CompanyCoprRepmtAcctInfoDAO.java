package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.CompanyAssignedSubjectInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.CompanyCoprRepmtAcctInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyAssignedSubjectInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyCoprRepmtAcctInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * CompanyAssignedSubjectInfoDAO
 *
 * @author shijianpeng
 */
public interface CompanyCoprRepmtAcctInfoDAO extends CompanyCoprRepmtAcctInfoMapper {
    /**
     * 根据公司Code查询
     *
     * @param companyCode 公司Code
     * @return List<CompanyCoprRepmtAcctInfo>
     */
    List<CompanyCoprRepmtAcctInfo> selectByCompanyCode(@Param("companyCode") String companyCode);


}