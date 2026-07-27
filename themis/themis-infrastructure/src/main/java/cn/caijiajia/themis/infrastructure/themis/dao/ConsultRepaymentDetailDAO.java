package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.ConsultRepaymentDetailMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.ConsultRepaymentDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

/**
 * LawCaseInfoDAO
 *
 * @author shijianpeng
 */
public interface ConsultRepaymentDetailDAO extends ConsultRepaymentDetailMapper {

    /**
     * Batch update by primary key selective int.
     *
     * @param details the details
     * @return the int
     */
    int batchUpdateByPrimaryKeySelective(@Param("details") List<ConsultRepaymentDetail> details);

    /**
     * Batch insert selective.
     *
     * @param consultRepaymentDetails the consult repayment details
     */
    void batchInsertSelective(@Param("consultRepaymentDetails") List<ConsultRepaymentDetail> consultRepaymentDetails);

    /**
     * Select repaying ids list.
     *
     * @param consult_repayment_id the consult repayment id
     * @param maxConsultPeriods    the max consult periods
     * @return the list
     */
    @Select({
            "select",
            "`id`, `consult_repayment_id`, `order_no`, `consult_periods`, `consult_repay_date`, ",
            "`consult_amt`, `repay_status`, `repay_no`, `created_at`, `updated_at`",
            "from `consult_repayment_detail`",
            "where `consult_repayment_id` = #{consult_repayment_id,jdbcType=BIGINT} and `consult_periods` <= #{maxConsultPeriods,jdbcType=INTEGER} and `repay_status` ='REPAYMENT_IN_PROGRESS' order by id asc"
    })
    @ResultMap("BaseResultMap")
    List<ConsultRepaymentDetail> selectRepayingIds(@Param("consult_repayment_id") Long consult_repayment_id, @Param("maxConsultPeriods")Integer maxConsultPeriods);

    /**
     * 根据协商还款id查询
     *
     * @param consultRepaymentIdList consultRepaymentIdList
     * @return List<ConsultRepaymentDetail>
     */
    List<ConsultRepaymentDetail> selectSimpleByConsultRepaymentId(@Param("consultRepaymentIdList") Collection<Long> consultRepaymentIdList);
}