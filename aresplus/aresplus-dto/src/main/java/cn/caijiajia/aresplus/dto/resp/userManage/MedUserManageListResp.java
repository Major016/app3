package cn.caijiajia.aresplus.dto.resp.userManage;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 获取调解用户列表响应
 *
 * @author qiumingli
 */
@ApiModel(description = "获取调解用户列表响应")
@Data
public class MedUserManageListResp implements Serializable {
    private static final long serialVersionUID = 4143906304379002616L;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "模块描述")
    private String moduleDesc;
    @ApiModelProperty(value = "分案开关描述")
    private String caseSwitchDesc;
    @ApiModelProperty(value = "是否挂网描述")
    private String hangingNetFlagDesc;
    @ApiModelProperty(value = "状态描述")
    private String userStatusDesc;
    @ApiModelProperty(value = "分案系数")
    private BigDecimal proportion;
    @ApiModelProperty(value = "主键")
    private Long id;
}
