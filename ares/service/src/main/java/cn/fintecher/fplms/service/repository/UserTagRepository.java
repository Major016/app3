package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.UserTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 9:21 上午 2020/11/18
 */
public interface UserTagRepository extends JpaRepository<UserTag, Long>, QuerydslPredicateExecutor<UserTag> {

    @Query(value = "select * from plc_user_tag where tag_source = ?1 and tag_status = ?2", nativeQuery = true)
    List<UserTag> findTagsByTagSourceAndTagStatus(String tagSource, String tagStatus);

    /**
     * 根据caseNumber查询客户标签
     *
     * @param caseNumber 客户号
     * @param tagStatus 标签状态
     * @return List<UserTag> 客户标签
     */
    @Query(value = "select put.* \n" +
            "from plc_user_tag put\n" +
            "left join plc_case_tag pct on pct.tag_id = put.id \n" +
            "where put.tag_status = ?2\n" +
            "and pct.case_id = (select id from plc_case_info pci where pci.case_number = ?1 limit 0,1)",
            nativeQuery = true)
    List<UserTag> findByCaseNumberAndStatus(String caseNumber, String tagStatus);

    /**
     * 根据caseNumber查询客户标签
     *
     * @param caseId 客户Id
     * @return List<UserTag> 客户标签
     */
    @Query(value = "select put.* \n" +
            "from plc_user_tag put\n" +
            "left join plc_case_tag pct on pct.tag_id = put.id \n" +
            "where pct.case_id = ?1",
            nativeQuery = true)
    Set<UserTag> findUserTagSetByCaseId(Long caseId);

    /**
     * 根据caseNumber、tagCode查询客户标签
     *
     * @param caseId  客户Id
     * @param tagCode 标签Code
     * @return List<UserTag> 客户标签
     */
    @Query(value = "select count(*) \n" +
            "from plc_user_tag put\n" +
            "left join plc_case_tag pct on pct.tag_id = put.id \n" +
            "where pct.case_id = ?1" +
            "      and put.code = ?2",
            nativeQuery = true)
    int countByCaseIdAndTagCode(Long caseId, String tagCode);

}
