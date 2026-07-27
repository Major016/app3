package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 流程详情响应
 *
 * @author wuyongle
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FlowDetailResp", description = "流程详情响应")
public class FlowDetailResp {

    @ApiModelProperty(value = "租户编码")
    private String tenantCode;

    @ApiModelProperty(value = "流程编码")
    private String flowCode;

    @ApiModelProperty(value = "流程名称")
    private String flowName;

    @ApiModelProperty(value = "流程类型：MAIN-主流程,SUB-子流程")
    private String flowType;

    @ApiModelProperty(value = "流程级别：INTELLIGENT-智能客服，EXCLUSIVE-专属客服")
    private String flowLevel;

    @ApiModelProperty(value = "业务域编码")
    private String bizDomain;

    @ApiModelProperty(value = "流程描述")
    private String description;

    @ApiModelProperty(value = "启停状态：INITIALIZED-初始化,ENABLED-启用,DISABLED-停用")
    private String enableStatus;

    @ApiModelProperty(value = "当前生效版本号")
    private Integer effectiveVersion;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "最后操作人")
    private String updatedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "最后修改时间")
    private Date updatedAt;

    @ApiModelProperty(value = "关联主流程数（仅SUB类型有意义）")
    private Integer relatedMainFlowCount;
}
