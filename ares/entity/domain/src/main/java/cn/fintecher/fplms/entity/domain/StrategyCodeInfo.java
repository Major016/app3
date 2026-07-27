package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author wdy
 * @date 2021-12-24
 */
@Data
@Entity
@Table(name = "plc_strategy_code_info")
@org.hibernate.annotations.Table(appliesTo = "plc_strategy_code_info", comment = "决策码变更日志表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyCodeInfo implements Serializable {

    private static final long serialVersionUID = -720303348493864091L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @Column(name = "uid", columnDefinition = "varchar(100) COMMENT '用户ID'")
    @ApiModelProperty(notes = "用户ID")
    private String uid;

    @Column(name = "case_number", columnDefinition = "varchar(100) COMMENT '客户号'")
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @Column(name = "current_strategy_code", columnDefinition = "varchar(50) COMMENT '当前决策码'")
    @ApiModelProperty(notes = "当前决策码")
    private String currentStrategyCode;

    @Column(name = "before_strategy_code", columnDefinition = "varchar(50) COMMENT '前一决策码'")
    @ApiModelProperty(notes = "前一决策码")
    private String beforeStrategyCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
