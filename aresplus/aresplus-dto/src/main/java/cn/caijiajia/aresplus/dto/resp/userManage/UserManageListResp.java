package cn.caijiajia.aresplus.dto.resp.userManage;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 获取用户列表响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户列表响应")
@Data
public class UserManageListResp implements Serializable {
    private static final long serialVersionUID = 4143906304379002616L;
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "组织机构")
    private String deptName;
    @ApiModelProperty(value = "邮箱【脱敏】")
    private String userEmail;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "用户名")
    private String userName;
    @ApiModelProperty(value = "状态描述")
    private String userStatusDesc;
    @ApiModelProperty(value = "模块描述")
    private String moduleDesc;
    @ApiModelProperty(value = "分案开关描述")
    private String caseSwitchDesc;
    @ApiModelProperty(value = "分案系数")
    private BigDecimal proportion;
    @ApiModelProperty(value = "是否挂网描述")
    private String hangingNetFlagDesc;
    @ApiModelProperty(value = "是否有证件照：1-是，0-否")
    private String idPhotoIdFlag;
    @ApiModelProperty(value = "是否有证件照描述")
    private String idPhotoIdFlagDesc;
    @ApiModelProperty(value = "操作人")
    private String operatorRealName;
    @ApiModelProperty(value = "入职日期：yyyy-MM-dd")
    @JSONField(format = "yyyy-MM-dd")
    private Date entryTime;
    @ApiModelProperty(value = "更新时间：yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
