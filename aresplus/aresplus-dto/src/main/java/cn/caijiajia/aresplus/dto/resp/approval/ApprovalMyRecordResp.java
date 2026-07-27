package cn.caijiajia.aresplus.dto.resp.approval;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 我的申请
 *
 * @author shijianpeng
 */
@Data
public class ApprovalMyRecordResp implements Serializable {
    private static final long serialVersionUID = 7608296914271105591L;
    @ApiModelProperty("申请号")
    private String applyNo;
    @ApiModelProperty("批次号")
    private String  batchNumber;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("申请类型")
    private String applyCategory;
    @ApiModelProperty("申请人姓名")
    private String applyRealName;
    @ApiModelProperty("申请人动态部门名称（可能记录的是一级或二级或三级部门名称）")
    private String applyUserDynamicDeptName;
    @ApiModelProperty("申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty("审核状态")
    private String applyStatus;
    @ApiModelProperty("工单编号")
    private String bpmNo;
}
