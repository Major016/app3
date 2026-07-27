package cn.caijiajia.textengine.common.req.api.csflow;

import cn.caijiajia.textengine.common.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;

/**
 * 列出版本请求
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "VersionListReq", description = "列出版本请求")
@SuperBuilder
public class VersionListReq extends PageReq {

    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;
}
