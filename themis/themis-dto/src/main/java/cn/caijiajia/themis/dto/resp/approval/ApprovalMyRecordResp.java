package cn.caijiajia.themis.dto.resp.approval;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 我的申请
 *
 * @author shijianpeng
 */
@ApiModel(description = "我的申请响应")
@Data
public class ApprovalMyRecordResp implements Serializable {
    private static final long serialVersionUID = -8897163504483297470L;
    @ApiModelProperty("申请号")
    private String applyNo;
    @ApiModelProperty("申请类型")
    private String applyCategoryDesc;
    @ApiModelProperty("申请人姓名")
    private String applyRealName;
    @ApiModelProperty("申请人动态部门名称（可能记录的是一级或二级或三级部门名称）")
    private String applyUserDynamicDeptName;
    @ApiModelProperty("申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty("审核状态")
    private String applyStatusDesc;
    @ApiModelProperty("工单编号")
    private String bpmNo;
}
