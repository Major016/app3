package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import java.io.Serializable;
import java.util.Date;

/**
 * 云手机管理页面查询逻辑
 * @Author: wangtianqi
 * @Date: 2024/11/27 17:49
 * @Project: ares
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlcCloudMobileAccountQueryInfo implements Serializable {

    private static final long serialVersionUID = 1742236165855820515L;

    @ApiModelProperty("姓名")
    private String realName;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("部门id")
    private Long deptId;

    @ApiModelProperty("部门名称")
    private String deptName;

    @ApiModelProperty("云手机账户")
    private String mobileAccount;

    @ApiModelProperty("云手机账户创建时间")
    private Date createdAtDate;

    @ApiModelProperty("云手机账户创建时间- yy-mm-dd hh:mm:ss")
    private String createdAt;

    @ApiModelProperty("操作人")
    private String createdBy;

}
