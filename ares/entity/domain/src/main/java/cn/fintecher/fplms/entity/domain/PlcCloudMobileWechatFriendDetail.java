package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * PlcCloudMobileWechatFriendDetail
 */
@Data
@Entity
@Table(name = "plc_cloud_mobile_wechat_friend_detail")
@org.hibernate.annotations.Table(appliesTo = "plc_cloud_mobile_wechat_friend_detail",comment = "云手机微信好友明细")
public class PlcCloudMobileWechatFriendDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;



    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(64) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "uid")
    @Column(columnDefinition = "varchar(64) comment 'uid'")
    private String uid;

    @ApiModelProperty(value = "uid")
    @Column(columnDefinition = "varchar(64) comment 'uid'")
    private String phoneSha256;

    @ApiModelProperty(value = "提示信息")
    @Column(columnDefinition = "String(50) comment '提示信息'")
    private String msg;


    @ApiModelProperty(value = "状态 0:成功,1:失败")
    @Column(columnDefinition = "int(2) comment '状态'")
    private String status;



    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
