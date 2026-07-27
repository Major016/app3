package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Author: qijigui
 * @Date: 2018-09-03 11:01
 * @Description: 公司实体
 */

@Data
@Entity
@Table(name = "plc_company")
@org.hibernate.annotations.Table(appliesTo = "plc_company",comment = "公司表")
public class Company extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("公司名字")
    @Column(columnDefinition = "varchar(100) comment '公司名字'")
    private String companyName;

    @ApiModelProperty("公司Code码")
    @Column(columnDefinition = "varchar(20) comment '公司CODE'")
    private String companyCode;

    @ApiModelProperty("公司地址")
    @Column(columnDefinition = "varchar(200) comment '公司地址'")
    private String companyAddress;

    @ApiModelProperty("公司电话")
    @Column(columnDefinition = "varchar(50) comment '公司电话'")
    private String companyPhone;

    @ApiModelProperty("公司状态")
    @Column(columnDefinition = "varchar(50) comment '公司状态'")
    @Enumerated(EnumType.STRING)
    private CommonState companyStatus;

    @ApiModelProperty("备用字段")
    @Column(columnDefinition = "varchar(50) comment '备用字段'")
    private String companyField;

}
