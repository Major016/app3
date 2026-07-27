package cn.caijiajia.aresplus.domain.bo.approval;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 我的申请
 *
 * @author shijianpeng
 */
@Data
public class ApprovalMyRecordBo implements Serializable {
    private static final long serialVersionUID = 6418029643105482892L;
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
    private String applyCategory;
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
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    /**
     * 审核状态
     */
    private String applyStatus;
    /**
     * 工单编号
     */
    private String bpmNo;
}
