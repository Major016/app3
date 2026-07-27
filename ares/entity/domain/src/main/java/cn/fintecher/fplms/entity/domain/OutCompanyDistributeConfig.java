package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author feiyang.duan
 * @Description 委外公司分案配置表
 * @Date 2022年08月23日17:45:27
 **/
@Data
@Entity
@Table(name = "plc_out_company_distribute_config")
@org.hibernate.annotations.Table(appliesTo = "plc_out_company_distribute_config",comment = "规则码算法配置表")
public class OutCompanyDistributeConfig implements Serializable{

    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String ruleCode;

    @ApiModelProperty("委外公司id")
    @Column(columnDefinition = "bigint(20) comment '委外公司id'")
    private Long companyId;

    @ApiModelProperty("机构id")
    @Column(columnDefinition = "bigint(20) comment '机构id'")
    private Long deptId;

    @ApiModelProperty("排序权重")
    @Column(columnDefinition = "int(11) comment '排序权重'")
    private Integer sort;

    @ApiModelProperty("分配值")
    @Column(columnDefinition = "int(11) comment '分配值,目前存千分比'")
    private Integer distributeScore;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人id'")
    private Long creator;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
