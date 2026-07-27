package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

/**
 * @author admin
 * @Description 规则码实体
 * @Date 2020/11/18 10:11
 **/
@Data
@Entity
@Table(name = "plc_rule_code")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_code",comment = "规则码")
public class RuleCode implements Serializable{
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("规则代码")
    @Column(columnDefinition = "varchar(128) comment '队列代码'")
    private String ruleCode;

    @ApiModelProperty("规则名称")
    @Column(columnDefinition = "varchar(64) comment '队列名称'")
    private String ruleName;

    @ApiModelProperty(notes = "催收方式")
    @Column(columnDefinition = "varchar(32) comment '催收方式: TEL表示电催；OUTER表示外包；ROBOT表示机器人'")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "启用状态")
    @Column(columnDefinition = "varchar(32) comment '启用标识:ENABLED表是开启；DISABLED表示停用'")
    @Enumerated(EnumType.STRING)
    private CommonState status;

    @ApiModelProperty("催收资源清空日期")
    @Column(columnDefinition = "datetime comment '启催收资源清空日期'")
    private Date emptyTheDate;

    @ApiModelProperty(notes = "留案到期类型")
    @Column(columnDefinition = "varchar(32) comment '留案到期类型'")
    @Enumerated(EnumType.STRING)
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "到期日期")
    @Column(columnDefinition = "datetime comment '到期日期'")
    private Date expireDate;

    @Column(columnDefinition = "int(4) comment '锁定月'")
    @ApiModelProperty("锁定月")
    private Integer expireMonth;

    @Column(columnDefinition = "int(4) comment '锁定日'")
    @ApiModelProperty("锁定日")
    private Integer expireDay;

    @ApiModelProperty(notes = "资源填充方式")
    @Column(columnDefinition = "varchar(32) comment '资源填充方式：NUMBER_AVERAGE表示户数均分；NUMBER_WATER表示户数注水；INJECTION_ALGORITHM表示注水线算法 '")
    @Enumerated(EnumType.STRING)
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "规则码描述")
    @Column(columnDefinition = "varchar(500) comment '规则码描述'")
    private String ruleRemark;

    @ApiModelProperty("经办")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "ruleId")
    private Set<Handle> handleSet;

    @ApiModelProperty(notes = "委外方式")
    @Column(columnDefinition = "varchar(64) comment '委外方式'")
    @Enumerated(EnumType.STRING)
    private OutSourceWay outSourceWay;

    @ApiModelProperty("创建人ID")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    private String createdRealName;

    @ApiModelProperty("修改人ID")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    private String updatedRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(notes = "注水线维度")
    @Column(columnDefinition = "varchar(64) comment '注水线维度'")
    @Enumerated(EnumType.STRING)
    private InjectionType injectionType;

    @ApiModelProperty(notes = "承诺还款留存天数")
    @Column(columnDefinition = "int(4) comment '承诺还款留存天数'")
    private Integer ptpRetainedDays;

    @ApiModelProperty(notes = "委外公司id")
    @Column(columnDefinition = "bigint(20) comment '委外公司id'")
    private Long outCompanyId;

    @ApiModelProperty("委外公司机构id")
    @Column(columnDefinition = "bigint comment '委外公司机构id'")
    private Long deptId;

    @ApiModelProperty(notes = "委外批次手别")
    @Column(columnDefinition = "varchar(64) comment '委外批次手别'")
    private String handLevel;

    @ApiModelProperty(notes = "ai供应商码值")
    @Column(columnDefinition = "varchar(64) comment 'ai供应商码值'")
    private String aiSupplierCode;

    @ApiModelProperty(notes = "ai转人工阈值")
    @Column(columnDefinition = "bigint(20) comment 'ai转人工阈值'")
    private Long aiTransferManualLimit;

    @ApiModelProperty(notes = "催收资源清空方式")
    @Column(columnDefinition = "varchar(50) comment '催收资源清空方式'")
    @Enumerated(EnumType.STRING)
    private EmptyType emptyType;

    @Column(columnDefinition = "int(4) comment '几月几号中的几号'")
    @ApiModelProperty("几月几号中的几号")
    private Integer dateNumber;

    @Column(columnDefinition = "varchar(20) comment '月度累计分案金额清空：TRUE or FALSE'")
    @ApiModelProperty("月度累计分案金额清空：TRUE or FALSE")
    private Boolean middleMonthClear;

    @Column(columnDefinition = "varchar(128) comment '规则码案件分配模式'")
    @ApiModelProperty("规则码案件分配模式")
    private String codeDistributeType;

    @Column(columnDefinition = "varchar(512) comment '规则码案件分配模式参数'")
    @ApiModelProperty("规则码案件分配模式参数")
    private String codeDistributeParam;

    @ApiModelProperty("渠道code")
    @Column(columnDefinition = "varchar(50) comment '渠道code'")
    private String tenantCode;
}
