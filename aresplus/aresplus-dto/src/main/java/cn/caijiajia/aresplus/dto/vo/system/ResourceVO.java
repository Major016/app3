package cn.caijiajia.aresplus.dto.vo.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 权限资源
 *
 * @author shijianpeng
 */
@Data
public class ResourceVO implements Serializable {
    private static final long serialVersionUID = 7315251312282145853L;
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
