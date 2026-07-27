package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-14 18:39
 * @Description:
 */
@Data
public class MenuResourceResponse implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("菜单")
    private List<ResourceResponse> menuResourceResponses;

    @ApiModelProperty("资源权限")
    private List<ResourceResponse> controlResourceResponses;

}
