package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseTagAdjustApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 3:11 下午 2020/11/21
 */
public interface CaseTagAdjustApplyRepository extends JpaRepository<CaseTagAdjustApply, Long>, QuerydslPredicateExecutor<CaseTagAdjustApply> {

    /**
     * 插入SQL
     */
    String INSERT_SQL = "insert into plc_case_tag_adjust_apply" +
            "(add_tag_ids, add_tag_names, agent_code, agent_id, agent_name, apply_no, apply_status, case_number, " +
            "created_at, customer_name, del_tag_ids, del_tag_names, id_card, is_upload, maintain_date, note, personal_id, " +
            "phone_no, reviewer_code, reviewer_date, reviewer_id, reviewer_name, updated_at, tenant_code) " +
            "values ";
    String INSERT_VALUES_SQL = "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /**
     * 更新案件标签调整的申请状态
     * @param status
     * @param applyNo
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_case_tag_adjust_apply set apply_status =?1,updated_at =now() where apply_no=?2",nativeQuery = true)
    void updatedApplyStatus(String status,String applyNo);
}
