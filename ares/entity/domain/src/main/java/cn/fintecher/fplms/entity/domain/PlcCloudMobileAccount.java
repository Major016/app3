package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * PlcCloudMobileAccount
 * @Author: wangtianqi
 * @Date: 2024/11/19 15:36
 * @Project: ares
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "plc_cloud_mobile_account")
@org.hibernate.annotations.Table(appliesTo = "plc_cloud_mobile_account",comment = "云手机手机账号表")
public class PlcCloudMobileAccount implements Serializable {

    private static final long serialVersionUID = 3139610335358838285L;

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 员工用户名
     */
    @ApiModelProperty("员工用户名")
    private String staffUserName;
    /**
     * 手机账号
     */
    @ApiModelProperty("手机账号")
    private String mobileAccount;
    /**
     * 是否删除
     */
    @ApiModelProperty("是否删除")
    private Integer isDeleted;
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String createdBy;
    /**
     * 更新人
     */
    @ApiModelProperty("更新人")
    private String updatedBy;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'" , updatable = false,insertable = false)
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;
}
