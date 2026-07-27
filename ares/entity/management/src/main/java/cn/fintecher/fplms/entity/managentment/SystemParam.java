package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UpdateEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Author : SunHao
 * @Description : 系统参数
 * @Date : 2018/9/5.
 */

@Data
@Entity
@Table(name = "plc_system_param")
@org.hibernate.annotations.Table(appliesTo = "plc_system_param",comment = "系统参数表")
@ApiModel(value = "SystemParam", description = "系统参数")
public class SystemParam extends UpdateEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("公司Code码")
    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
    private String companyCode;

    @ApiModelProperty(notes = "参数名称")
    @Column(columnDefinition = "varchar(100) comment '参数名称'")
    private String paramName;

    @ApiModelProperty(notes = "参数值")
    @Column(columnDefinition = "varchar(200) comment '参数值'")
    private String paramValue;

    @ApiModelProperty(notes = "参数Code")
    @Column(columnDefinition = "varchar(100) comment '参数Code'")
    private String paramCode;

    @ApiModelProperty(notes = "参数状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '参数状态'")
    private CommonState paramStatus;

    @ApiModelProperty(notes = "参数是否可修改")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '参数是否可修改'")
    private CommonState paramSign;

    @ApiModelProperty(notes = "参数说明")
    @Column(columnDefinition = "varchar(500) comment '参数说明'")
    private String description;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人code")
    @Column(columnDefinition = "varchar(30) comment '操作人code'")
    private String operatorCode;
}
