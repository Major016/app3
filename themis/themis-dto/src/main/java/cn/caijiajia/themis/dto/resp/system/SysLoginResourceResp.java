package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * SysLoginResourceResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysLoginResourceResp", description = "登录资源响应")
@Data
public class SysLoginResourceResp implements Serializable {
    private static final long serialVersionUID = 8778818371498276632L;
    @ApiModelProperty(notes = "资源名称")
    private List<SysResourceResp> menuResourceResponses;
    @ApiModelProperty(notes = "按钮名称")
    private List<SysResourceResp> controlResourceResponses;
}
