package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseApplyRecordDistribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;
import java.util.Set;

/**
 * 审批申请分发
 *
 * @author shijianpeng
 */
public interface CaseApplyRecordDistributeRepository extends JpaRepository<CaseApplyRecordDistribute, Long>, QuerydslPredicateExecutor<CaseApplyRecordDistribute> {

    /**
     * 根据审批号查询
     *
     * @param applyNo 审批号
     * @return List<CaseApplyRecordDistribute>
     */
    @Query(value = "select * from plc_case_apply_record_distribute where apply_no = ?1",
            nativeQuery = true)
    List<CaseApplyRecordDistribute> queryByApplyNo(String applyNo);

    /**
     * 根据审批号、当前步数查询
     *
     * @param applyNo 审批号
     * @param step 当前步数
     * @return List<CaseApplyRecordDistribute>
     */
    @Query(value = "select * from plc_case_apply_record_distribute where apply_no = ?1 and step = ?2",
            nativeQuery = true)
    List<CaseApplyRecordDistribute> queryByApplyNoAndStep(String applyNo, Integer step);

    /**
     * 根据审批号、角色Id查询Step
     *
     * @param applyNo applyNo
     * @param roleId roleId
     * @return List<Integer>
     */
    @Query(value = "select distinct step from plc_case_apply_record_distribute where apply_no = ?1 and role_id in ?2",
            nativeQuery = true)
    List<Integer> queryByApplyNoAndRoleId(String applyNo, Set<Long> roleId);

    /**
     * 根据审批号查询最大Step
     *
     * @param applyNo applyNo
     * @return Integer
     */
    @Query(value = "select max(step) from plc_case_apply_record_distribute where apply_no = ?1",
            nativeQuery = true)
    int queryMaxStepByApplyNo(String applyNo);

    /**
     * 根据审批号、是否是当前进度查询
     *
     * @param applyNo 审批号
     * @param isCurrent 是否是当前进度
     * @return List<CaseApplyRecordDistribute>
     */
    @Query(value = "select * from plc_case_apply_record_distribute where apply_no = ?1 and is_current = ?2",
            nativeQuery = true)
    List<CaseApplyRecordDistribute> queryByApplyNoAndIsCurrent(String applyNo, String isCurrent);

}
