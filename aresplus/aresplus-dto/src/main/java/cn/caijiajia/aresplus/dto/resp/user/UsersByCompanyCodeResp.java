package cn.caijiajia.aresplus.dto.resp.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 根据公司code分页查询用户响应
 *
 * @author zengfan
 */
@ApiModel(description = "根据公司code分页查询用户响应")
@Data
public class UsersByCompanyCodeResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("姓名")
    private String realName;

    @ApiModelProperty("工号")
    private String employeeNumber;

    @ApiModelProperty("模块描述")
    private String moduleDesc;

    @ApiModelProperty("分案开关描述")
    private String caseSwitchDesc;

    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("状态描述")
    private String userStatusDesc;
}
