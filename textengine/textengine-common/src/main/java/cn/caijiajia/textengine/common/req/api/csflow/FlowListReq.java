package cn.caijiajia.textengine.common.req.api.csflow;

import cn.caijiajia.textengine.common.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;

/**
 * 查询流程列表请求
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "FlowListReq", description = "查询流程列表请求")
@SuperBuilder
public class FlowListReq extends PageReq {

    @ApiModelProperty(value = "租户编码", required = true)
    private String tenantCode;

    @ApiModelProperty(value = "关键字模糊搜索，同时匹配flowCode和flowName")
    private String keyword;

    @ApiModelProperty(value = "流程级别：SMART-智能,EXCLUSIVE-专属")
    private String flowLevel;

    @ApiModelProperty(value = "业务域，精确匹配")
    private String bizDomain;

    @ApiModelProperty(value = "启停状态：INITIALIZED-初始化,ENABLED-启用,DISABLED-停用")
    private String enableStatus;

    @ApiModelProperty(value = "流程类型：MAIN-主流程,SUB-子流程")
    private String flowType;
}
