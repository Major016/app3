package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SysResourceResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysResourceResp", description = "资源响应")
@Data
public class SysResourceResp implements Serializable {
    private static final long serialVersionUID = 756581160657192102L;
    @ApiModelProperty("ID")
    private Long id;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty(notes = "资源名称")
    private String name;
    @ApiModelProperty("地址")
    private String url;
    @ApiModelProperty("父节点")
    private Long parent;
    @ApiModelProperty("排序")
    private Integer resoSort;
    @ApiModelProperty("类型")
    private String type;
}
