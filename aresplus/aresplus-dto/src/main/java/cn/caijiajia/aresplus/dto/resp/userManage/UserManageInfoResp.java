package cn.caijiajia.aresplus.dto.resp.userManage;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 获取用户管理详情响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户管理详情响应")
@Data
public class UserManageInfoResp implements Serializable {
    private static final long serialVersionUID = 6317337888098721918L;
    @ApiModelProperty("用户Id")
    private Long id;
    // 基本信息
    @ApiModelProperty("机构名称")
    private String deptName;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("姓名")
    private String realName;
    @ApiModelProperty("工号")
    private String employeeNumber;
    @ApiModelProperty("职场")
    private String jobMarket;
    @ApiModelProperty("邮箱")
    private String userEmail;
    @ApiModelProperty("是否管理员")
    private Integer isAdmin;
    @ApiModelProperty("是否管理员描述")
    private String isAdminDesc;
    @ApiModelProperty("坐席辅助类型")
    private String callAssistType;
    @ApiModelProperty("坐席辅助类型描述")
    private String callAssistTypeDesc;
    @ApiModelProperty("用户状态")
    private String userStatus;
    @ApiModelProperty("用户状态描述")
    private String userStatusDesc;
    @ApiModelProperty("人员类型")
    private String userType;
    @ApiModelProperty("人员类型描述")
    private String userTypeDesc;
    @ApiModelProperty("部门")
    private String dept;
    @ApiModelProperty("入职时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date entryTime;
    @ApiModelProperty("是否挂网：1-是、0-否")
    private String hangingNetFlag;
    @ApiModelProperty("是否挂网描述")
    private String hangingNetFlagDesc;
    @ApiModelProperty("证件照文件Id")
    private Long idPhotoId;
    @ApiModelProperty("业务类型:MEDIATION-调解、COLLECTION-催收")
    private String businessType;
    @ApiModelProperty("业务类型描述")
    private String businessTypeDesc;
    @ApiModelProperty("擅长领域:选项来自于常量expertise_areas")
    private String expertiseAreas;
    @ApiModelProperty("擅长领域描述")
    private String expertiseAreasDesc;
    // 北森信息
    @ApiModelProperty("北森信息")
    private InnerssoUserResp innerssoUser;
    // 生命周期、特征信息
    @ApiModelProperty("生命周期、特征信息")
    private List<UserFieldResp> userFields;
    @ApiModelProperty("作业标签")
    private String jobLabel;
    @ApiModelProperty("作业标签")
    private String jobLabelDesc;
    // 分案信息
    @ApiModelProperty("分案开关")
    private String caseSwitch;
    @ApiModelProperty("分案开关描述")
    private String caseSwitchDesc;
    @ApiModelProperty("分案系数")
    private BigDecimal proportion;
    @ApiModelProperty("分案情况")
    private String caseDiscount;
    @ApiModelProperty("分案情况")
    private String caseDiscountDesc;
}
