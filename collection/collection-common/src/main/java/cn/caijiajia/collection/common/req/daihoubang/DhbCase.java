package cn.caijiajia.collection.common.req.daihoubang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DhbCase {
    /**
     * 甲方案件号(注：该字段为交互唯一标示，长度必须在8-50之间)
     */
    @NotBlank(message = "originCaseId不能为空")
    private String originCaseId;

    /**
     * 甲方客户号
     */
    private String originCustomerId;

    /**
     * 债务人姓名
     */
    @NotBlank(message = "debtorName不能为空")
    private String debtorName;

    /**
     * 债务人电话
     */
    @NotBlank(message = "debtorPhone不能为空")
    private String debtorPhone;

    /**
     * 债务人身份证
     */
    @NotBlank(message = "debtorCid不能为空")
    private String debtorCid;

    /**
     * 逾期级别 算式："M" + (OverdueDays / 30 + 1)
     */
    @NotBlank(message = "overdueLevel不能为空")
    private String overdueLevel;

    /**
     * 委外手别，默认为“一手”
     */
    private String outsourceStatus = "1";

    /**
     * 合同金额，客户合同时间内应还总额
     */
    @NotNull(message = "contractAmount不能为空")
    private Double contractAmount;

    /**
     * 委外金额，需要催还的金额
     */
    @NotNull(message = "outsourceAmount不能为空")
    private Double outsourceAmount;

    /**
     * 已返金额，客户已经还款的金额
     */
    private Double paidAmount;

    /**
     * 逾期本金
     */
    private Double overduePrincipal;

    /**
     * 逾期天数
     */
    @NotNull(message = "不能为空")
    private Integer overdueDays;

    /**
     * 家庭电话
     */
    private String homePhone;

    /**
     * 公司电话
     */
    private String companyPhone;

    /**
     * 补充信息
     * 说明：补充信息中，key为补充信息标题，value为补充信息内容
     * （注：如果内容为时间，格式固定为“yyyy-MM-dd”）
     */
    private List<Map<String,Object>> auxInfo;

    /**
     * 回收时间
     */
    private Date deadline;
}
