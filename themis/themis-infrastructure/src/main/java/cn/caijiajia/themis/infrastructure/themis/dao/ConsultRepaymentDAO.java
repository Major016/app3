package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.ConsultRepaymentMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.ConsultRepayment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * The interface Consult repayment dao.
 *
 * @author andone1024
 */
public interface ConsultRepaymentDAO extends ConsultRepaymentMapper {


    /**
     * Select by order no list.
     *
     * @param orderNo the order no
     * @return the list
     */
    @Select({
            "select",
            "`id`, `approval_no`, `batch_no`, `company_code`, `company_short_name`, `uid`, ",
            "`order_no`, `total_amount_owed`, `consult_total_amt`, `exemption_amt`, `lft_rep_prc`, ",
            "`consult_amt_proportion`, `consult_date`, `consult_total_periods`, `first_repay_date`, ",
            "`repay_status`, `created_by`, `updated_by`, `created_at`, `updated_at`",
            "from `consult_repayment`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR} order by created_at desc"
    })
    @ResultMap("BaseResultMap")
    List<ConsultRepayment> selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * Select by approval no consult repayment.
     *
     * @param approvalNo the approval no
     * @return the consult repayment
     */
    @Select({
            "select",
            "`id`, `approval_no`, `batch_no`, `company_code`, `company_short_name`, `uid`, ",
            "`order_no`, `total_amount_owed`, `consult_total_amt`, `exemption_amt`, `lft_rep_prc`, ",
            "`consult_amt_proportion`, `consult_date`, `consult_total_periods`, `first_repay_date`, ",
            "`repay_status`, `created_by`, `updated_by`, `created_at`, `updated_at`",
            "from `consult_repayment`",
            "where `approval_no` = #{approvalNo,jdbcType=VARCHAR}"
    })
    @ResultMap("BaseResultMap")
    ConsultRepayment selectByApprovalNo(@Param("approvalNo") String approvalNo);
}