package cn.caijiajia.aresplus.dto.resp.userManage;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 北森信息响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "北森信息响应")
@Data
public class InnerssoUserResp implements Serializable {
    private static final long serialVersionUID = -4184921666595762411L;
    @ApiModelProperty("userUid")
    private String userUid;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("姓名")
    private String fullName;
    @ApiModelProperty("工号")
    private String empNo;
    @ApiModelProperty("性别")
    private String sex;
    @ApiModelProperty("性别描述")
    private String sexDesc;
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("城市")
    private String city;
    @ApiModelProperty("状态")
    private Byte active;
    @ApiModelProperty("状态描述")
    private String activeDesc;
    @ApiModelProperty("入职时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date entryTime;
    @ApiModelProperty("部门")
    private String dept;
    @ApiModelProperty("是否二次入职")
    private Integer secondEntry;
    @ApiModelProperty("是否二次入职描述")
    private String secondEntryDesc;
    @ApiModelProperty("离职时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date resignationTime;
}
