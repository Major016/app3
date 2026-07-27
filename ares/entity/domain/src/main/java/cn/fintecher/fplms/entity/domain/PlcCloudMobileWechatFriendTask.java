package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * PlcCloudMobileWechatFriendTask
 * @Author tzl
 * @Date 2021/6/17 14:41
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_cloud_mobile_wechat_friend_task")
@org.hibernate.annotations.Table(appliesTo = "plc_cloud_mobile_wechat_friend_task",comment = "云手机微信好友列表")
public class PlcCloudMobileWechatFriendTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;



    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(32) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "类型:ADD添加，移除REMOVE")
    @Column(columnDefinition = "String(20) comment '类型'")
    private String type;


    @ApiModelProperty(value = "状态 0:未处理,1:已处理,2:失败")
    @Column(columnDefinition = "int(2) comment '状态'")
    private Integer status;



    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
