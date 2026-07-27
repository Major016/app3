package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 获取服务详情响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ServiceGetResp", description = "获取服务详情响应")
public class ServiceGetResp {

    @ApiModelProperty(value = "服务编码")
    private String serviceCode;

    @ApiModelProperty(value = "服务名称")
    private String serviceName;

    @ApiModelProperty(value = "服务描述")
    private String serviceDesc;

    @ApiModelProperty(value = "业务域")
    private String bizDomain;

    @ApiModelProperty(value = "请求方法")
    private String method;

    @ApiModelProperty(value = "服务URL")
    private String url;

    @ApiModelProperty(value = "服务配置内容（YAML格式）")
    private String configContent;

    @ApiModelProperty(value = "关联流程列表")
    private List<RelatedFlowResp> relatedFlows;

    @ApiModelProperty(value = "最近操作人")
    private String updatedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;
}
