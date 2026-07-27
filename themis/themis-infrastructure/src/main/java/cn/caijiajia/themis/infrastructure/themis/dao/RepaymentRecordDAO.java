package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.RepaymentRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.RepaymentRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * The interface Repayment record dao.
 *
 * @author andone1024
 */
public interface RepaymentRecordDAO extends RepaymentRecordMapper {


    /**
     * Select repay no repayment record.
     *
     * @param repayNo the repay no
     * @return the repayment record
     */
    @Select({
            "select",
            "`id`, `repay_no`, `batch_no`, `company_code`, `company_short_name`, `order_no`, ",
            "`uid`, `repay_date`, `repay_amt`, `government_fee`, `paid_off_flag`, `status`, ",
            "`delete_flag`, `created_by`, `updated_by`, `created_at`, `updated_at`",
            "from `repayment_record`",
            "where `repay_no` = #{repayNo,jdbcType=VARCHAR}"
    })
    @ResultMap("BaseResultMap")
    RepaymentRecord selectRepayNo(@Param("repayNo") String repayNo);

    /**
     * Batch insert selective.
     *
     * @param list the list
     */
    void batchInsertSelective(@Param("list") List<RepaymentRecord> list);

}