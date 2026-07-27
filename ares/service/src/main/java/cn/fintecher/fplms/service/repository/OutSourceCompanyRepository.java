package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/19 15:28
 * @Description:
 */
public interface OutSourceCompanyRepository extends JpaRepository<OutSourceCompany,Long>, QuerydslPredicateExecutor<OutSourceCompany> {

    OutSourceCompany findByCompanyNameAndArchive(String companyName,Integer archive);

    OutSourceCompany findByCompanyCodeAndArchive(String companyCode,Integer archive);

    @Modifying
    @Transactional(rollbackFor = Exception.class)
    @Query(value = "update plc_out_source_company set company_status =?1,updated_id=?2,updated_real_name=?3,archive=1,updated_at =now() where company_code =?4",nativeQuery = true)
    void deleteCompany(String companyStatus,Long updatedId,String updatedRealName,String companyCode);

//    /**
//     * 根据机构ID查询
//     * @param deptId
//     * @return
//     */
//    OutSourceCompany findByDeptIdAndArchive(Long deptId,Integer archive);


}
