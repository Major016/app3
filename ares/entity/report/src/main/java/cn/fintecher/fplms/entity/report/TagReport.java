package cn.fintecher.fplms.entity.report;

import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.TagLevel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 标签报表实体
 * @Date: 3:44 下午 2020/12/3
 */

@Data
@Entity
@Table(name = "plc_tag_report")
@org.hibernate.annotations.Table(appliesTo = "plc_tag_report",comment = "标签报表")
public class TagReport {
    @Id
    @ApiModelProperty(value = "主键ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "委案批次号")
    @Column(name = "batch_number", columnDefinition = "varchar(100) comment '委案批次号'")
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @Column(name = "month", columnDefinition = "varchar(20) comment '委案月'")
    private String month;

    @ApiModelProperty(value = "客户号")
    @Column(name = "personal_no", columnDefinition = "varchar(100) comment '客户号'")
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @Column(name = "entity_no", columnDefinition = "varchar(100) comment '实体号'")
    private String entityNo;

    @ApiModelProperty(value = "账户号")
    @Column(name = "case_number", columnDefinition = "varchar(100) comment '账户号'")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @Column(name = "personal_name", columnDefinition = "varchar(100) comment '客户姓名'")
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @Column(name = "id_type", columnDefinition = "varchar(20) comment '证件类型'")
    @Enumerated(EnumType.STRING)
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @Column(name = "id_card", columnDefinition = "varchar(50) comment '证件号码'")
    private String idCard;

    @ApiModelProperty(value = "日期")
    @Column(name = "date", columnDefinition = "date comment '日期'")
    private Date date;

    @ApiModelProperty(value = "标签类型")
    @Column(name = "tag_level", columnDefinition = "varchar(20) comment '标签类型'")
    @Enumerated(EnumType.STRING)
    private TagLevel tagLevel;

    @ApiModelProperty(value = "标签代码")
    @Column(name = "code", columnDefinition = "varchar(20) comment '标签代码'")
    private String code;

    @ApiModelProperty(value = "标签描述")
    @Column(name = "description", columnDefinition = "varchar(100) comment '标签描述'")
    private String description;

    @ApiModelProperty(value = "生效时间")
    @Column(name = "effect_date", columnDefinition = "date comment '生效时间'")
    private Date effectDate;

    @ApiModelProperty(value = "失效时间")
    @Column(name = "invalid_date", columnDefinition = "date comment '失效时间'")
    private Date invalidDate;

    @ApiModelProperty(value = "变更时间")
    @Column(name = "operate_time", columnDefinition = "date comment '变更时间'")
    private Date operateTime;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "time_created", columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "time_modified", columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
