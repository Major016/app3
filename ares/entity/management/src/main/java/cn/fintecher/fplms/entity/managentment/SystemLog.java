package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:04
 * @Description: 系统日志实体
 */

@Data
@Entity
@Table(name = "plc_system_log")
@org.hibernate.annotations.Table(appliesTo = "plc_system_log",comment = "系统日志表")
public class SystemLog extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "客户端IP")
    @Column(columnDefinition = "varchar(100) comment '客户端IP'")
    private String clientIp;

    @ApiModelProperty(notes = "操作人")
    @Column(columnDefinition = "varchar(100) comment '操作人'")
    private String operator;

    @ApiModelProperty(notes = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date operateTime;

    @ApiModelProperty(notes = "描述")
    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String remark;

    @ApiModelProperty(notes = "请求执行时间")
    @Column(columnDefinition = "varchar(50) comment '请求执行时间'")
    private String exeTime;

    @ApiModelProperty(notes = "执行方法")
    @Column(columnDefinition = "varchar(1000) comment '执行方法'")
    private String exeMethod;

    @ApiModelProperty(notes = "操作类型")
    @Column(columnDefinition = "varchar(50) comment '操作类型'")
    private String exeType;

    @ApiModelProperty(notes = "备用字段")
    @Column(columnDefinition = "varchar(200) comment '备用字段'")
    private String field;

    @ApiModelProperty(notes = "公司code码")
    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
    private String companyCode;

}
