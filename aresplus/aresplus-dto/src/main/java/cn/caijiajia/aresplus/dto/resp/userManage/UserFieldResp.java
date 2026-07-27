package cn.caijiajia.aresplus.dto.resp.userManage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户属性响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "用户属性响应")
@Data
public class UserFieldResp implements Serializable {
    private static final long serialVersionUID = -3007534354510108397L;
    @ApiModelProperty("字段名称")
    private String fieldName;
    @ApiModelProperty("字段code")
    private String fieldCode;
    @ApiModelProperty("字段value")
    private String fieldValue;
    @ApiModelProperty("字段value描述")
    private String fieldValueDesc;
    @ApiModelProperty("字段所在页面")
    private String page;
    @ApiModelProperty("字段所在页面排序")
    private Integer sort;
}
