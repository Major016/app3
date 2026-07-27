package cn.caijiajia.textengine.common.req.api.csflow;

import cn.caijiajia.textengine.common.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 服务列表请求
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ServiceListReq", description = "服务列表请求")
public class ServiceListReq extends PageReq {

    @ApiModelProperty(value = "搜索关键词（服务名称/描述/应用名称）")
    private String keyword;

    @ApiModelProperty(value = "业务域")
    private String bizDomain;
}
