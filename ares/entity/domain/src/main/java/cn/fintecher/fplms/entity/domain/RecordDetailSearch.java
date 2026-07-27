package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:20 2020/12/18
 */

@Data
@Entity
@Table(name = "plc_record_detail_search")
@org.hibernate.annotations.Table(appliesTo = "plc_record_detail_search",comment = "剔除日志表")
public class RecordDetailSearch extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "委案批次号")
    @Column(columnDefinition = "varchar(100) comment '委案批次号'")
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @Column(columnDefinition = "varchar(100) comment '委案月'")
    private String month;

    @ApiModelProperty(notes = "客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String personalNo;

    @ApiModelProperty("账户号")
    @Column(columnDefinition = "varchar(100) comment '账户号'")
    private String caseNumber;

    @ApiModelProperty(value = "实体号")
    @Column(columnDefinition = "varchar(100) comment '实体号'")
    private String entityNo;

    @ApiModelProperty("委托方")
    @Column(columnDefinition = "varchar(100) comment '委托方'")
    private String principalName;

    @ApiModelProperty("剔除类型")
    @Column(columnDefinition = "varchar(100) comment '剔除类型'")
    @Enumerated(value = EnumType.STRING)
    private EliminateType eliminateType;

    @ApiModelProperty("策略剔除类型")
    @Column(columnDefinition = "varchar(64) comment '策略剔除类型'")
    @Enumerated(value = EnumType.STRING)
    private StrategyEliminateType strategyEliminateType;

    @ApiModelProperty("策略代码")
    @Column(columnDefinition = "varchar(100) comment '策略代码'")
    private String strategyNo;

    @ApiModelProperty("剔除渠道")
    @Column(columnDefinition = "varchar(100) comment '剔除渠道'")
    @Enumerated(EnumType.STRING)
    private ChannelType eliminateChannel;

    @ApiModelProperty("客户姓名")
    @Column(columnDefinition = "varchar(100) comment '客户姓名'")
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @Column(columnDefinition = "varchar(20) comment '证件类型'")
    @Enumerated(EnumType.STRING)
    private PersonalIdType idType;

    @ApiModelProperty(value = "身份证号")
    @Column(columnDefinition = "varchar(20) comment '身份证号'")
    private String idNumber;

    @ApiModelProperty(value = "手机号")
    @Column(columnDefinition = "varchar(20) comment '手机号'")
    private String mobileNo;

    @ApiModelProperty(notes = "产品类型枚举")
    @Column(columnDefinition = "varchar(20) comment '产品类型枚举'")
    @Enumerated(EnumType.STRING)
    private OverdueProductType overdueProductType;

    @ApiModelProperty("应还金额")
    @Column(columnDefinition = "decimal(20,5) comment '应还金额'")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "总剩余金额")
    @Column(columnDefinition = "decimal(20,5) comment '应还金额'")
    private BigDecimal caseMoney;

    @ApiModelProperty("还款日")
    @Column(columnDefinition = "datetime comment '还款日'")
    private Date payDate;

    @ApiModelProperty("逾期期数")
    @Column(columnDefinition = "varchar(20) comment '逾期期数'")
    private Integer overduePeriod;

    @ApiModelProperty("生效日期")
    @Column(columnDefinition = "datetime comment '生效日期'")
    private Date effectiveDate;

    @ApiModelProperty("失效日期")
    @Column(columnDefinition = "datetime comment '失效日期'")
    private Date expirationDate;

    @ApiModelProperty(value = "运行日志")
    @OneToOne(cascade = CascadeType.ALL,fetch = FetchType.EAGER)
    private StrategyRecordSearch strategyRecordSearch;
}
