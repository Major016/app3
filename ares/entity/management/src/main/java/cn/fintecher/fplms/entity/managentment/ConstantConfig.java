package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:04
 * @Description: 系统日志实体
 */

@Data
@Entity
@Table(name = "plc_constant_config")
@org.hibernate.annotations.Table(appliesTo = "plc_constant_config",comment = "常量配置")
public class ConstantConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "常量代码")
    @Column(columnDefinition = "varchar(100) comment '常量代码'")
    private String paramCode;

    @ApiModelProperty(notes = "常量名称")
    @Column(columnDefinition = "varchar(100) comment '常量名称'")
    private String paramName;

    @ApiModelProperty(notes = "常量状态(0 删除 1 启用)")
    @Column(columnDefinition = "int(3) comment '常量状态'")
    private int paramStatus;

    @ApiModelProperty(notes = "常量值")
    @Column(columnDefinition = "varchar(100) comment '常量值'")
    private String paramValue;

    @ApiModelProperty(notes = "常量备注")
    @Column(columnDefinition = "varchar(500) comment '常量备注'")
    private String description;

    @ApiModelProperty(notes = "父级常量代码")
    @Column(columnDefinition = "varchar(100) comment '父级常量代码'")
    private String parentParamCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

}
