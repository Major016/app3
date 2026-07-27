package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**  催收资源明细
 * @Author: chenyuhu
 * @Date: 2021/6/15 15:25
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_collection_detail")
@org.hibernate.annotations.Table(appliesTo = "plc_collection_detail",comment = "催收资源明细")
public class CollectionDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("用户ID")
    @Column(columnDefinition = "bigint(20)  comment '用户ID'")
    private Long userId;

    @ApiModelProperty("用户名")
    @Column(columnDefinition = "varchar(100) comment '用户名'")
    private String realName;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '分案开关'")
    private SwitchState caseSwitch;

    @ApiModelProperty("分案任务ID")
    @Column(columnDefinition = "bigint(20) comment '分案任务ID'")
    private Long taskId;

    @ApiModelProperty("分案系数")
    @Column(columnDefinition = "decimal(19,2) comment '分案系数'")
    private BigDecimal proportion;

    @ApiModelProperty("规则码code")
    @Column(columnDefinition = "varchar(64) comment '规则码code'")
    private String ruleCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
