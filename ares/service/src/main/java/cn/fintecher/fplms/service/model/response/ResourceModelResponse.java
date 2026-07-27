package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ResourceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ResourceModelResponse
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/12/19 13:05
 **/

@Data
public class ResourceModelResponse implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "资源名称")
    private String name;
    @ApiModelProperty("类型")
    private ResourceType type;
    @ApiModelProperty("地址")
    private String url;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty("排序")
    private Integer resoSort;
    @ApiModelProperty("父节点")
    private Long parentId;
    @ApiModelProperty("ID")
    private Long id;
    @ApiModelProperty("父节点名称")
    private String parentName;

}
