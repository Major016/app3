package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.ResourceType;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @author
 * Created by ChenChang on 2017/12/13.
 * 资源表实体
 */
@Data
@Entity
@Table(name = "plc_resource")
@org.hibernate.annotations.Table(appliesTo = "plc_resource",comment = "资源表")
public class Resource extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "资源名称")
    @Column(columnDefinition = "varchar(50) comment '资源名称'")
    private String name;
    @ApiModelProperty("类型")
    @Column(columnDefinition = "varchar(50) comment '类型'")
    @Enumerated(EnumType.STRING)
    private ResourceType type;
    @ApiModelProperty("地址")
    @Column(columnDefinition = "varchar(100) comment '地址'")
    private String url;
    @ApiModelProperty("图标")
    @Column(columnDefinition = "varchar(50) comment '图标'")
    private String icon;
    @ApiModelProperty("父功能ID")
    @Column(columnDefinition = "bigint(20) comment '父功能ID'")
    private Long parent;
    @ApiModelProperty("排序")
    @Column(columnDefinition = "int(10) comment '排序'")
    private Integer resoSort;
    @ApiModelProperty("备用字段")
    @Column(columnDefinition = "varchar(200) comment '备用字段'")
    private String remark;
    @ApiModelProperty("接口URL")
    @Column(columnDefinition = "varchar(200) comment '接口URL'")
    private String restUrl;
    @ApiModelProperty("接口方式")
    @Column(columnDefinition = "varchar(10) comment '接口方式'")
    private String restMethod;
    @ApiModelProperty("是否需要验证")
    @Column(columnDefinition = "varchar(3) comment '是否需要验证'")
    private String isAuthentication;
    @ApiModelProperty("资源编码")
    @Column(columnDefinition = "varchar(50) comment '资源编码'")
    private String code;
    @ApiModelProperty("依赖的权限")
    @Column(columnDefinition = "varchar(500) comment '依赖的权限'")
    private String dependencies;
    @ApiModelProperty("是否有子项")
    @Column(columnDefinition = "varchar(3) comment '是否有子项'")
    private String isMore;
    @ApiModelProperty("是否显示")
    @Column(columnDefinition = "varchar(3) comment '是否显示'")
    private String isShow;
}
