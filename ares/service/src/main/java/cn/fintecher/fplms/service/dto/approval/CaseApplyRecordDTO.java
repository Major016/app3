package cn.fintecher.fplms.service.dto.approval;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 审批申请记录
 *
 * @author shijianpeng
 */
@Data
public class CaseApplyRecordDTO implements Serializable {
    private static final long serialVersionUID = 6709691318245347291L;
    private Long id;
    /**
     * 申请号
     */
    private String applyNo;
    /**
     * 批次号
     */
    private String batchNumber;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 申请类型
     */
    private ApplyCategory applyCategory;
    /**
     * 申请人ID
     */
    private Long applyUserId;
    /**
     * 申请人姓名
     */
    private String applyRealName;
    /**
     * 申请人动态部门名称（可能记录的是一级或二级或三级部门名称）
     */
    private String applyUserDynamicDeptName;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 审核状态
     */
    private ApplyStatus applyStatus;
    /**
     * 申请说明
     */
    private String applyDescription;
    /**
     * 审核时间
     */
    private Date checkTime;
    /**
     * bpm单号
     */
    private String bpmNo;
    /**
     * 备注
     */
    private String remark;
    /**
     * 当前步数
     */
    private Integer step;
    /**
     * 审批流Code
     */
    private String taskCode;
}
