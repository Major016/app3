package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.TagLevel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 标签日志实体
 * @Date: 9:23 上午 2020/12/1
 */

@Data
@Entity
@Table(name = "plc_tag_log")
@org.hibernate.annotations.Table(appliesTo = "plc_tag_log",comment = "标签日志表")
public class TagLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(value = "主键ID")
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("客户号")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "case_number", columnDefinition = "varchar(100) comment '客户号'",referencedColumnName = "case_number")
    private CaseInfo caseInfo;

    @ApiModelProperty(value = "案件ID")
    @Column(name = "case_id", columnDefinition = "bigint(20) comment '案件ID'")
    private Long caseId;

    @ApiModelProperty(value = "客户号")
    @Column(name = "personal_id", columnDefinition = "varchar(100) comment '客户号'")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    @Column(name = "customer_name", columnDefinition = "varchar(350) comment '客户姓名'")
    private String customerName;

    @ApiModelProperty(value = "手机号")
    @Column(name = "phone_no", columnDefinition = "varchar(20) comment '手机号'")
    private String phoneNo;

    @ApiModelProperty(value = "身份证号")
    @Column(name = "id_card", columnDefinition = "varchar(20) comment '身份证号'")
    private String idCard;

    @ApiModelProperty(value = "标签级别")
    @Column(name = "tag_level", columnDefinition = "varchar(20) comment '标签类型：AT表示at；CT表示ct'")
    @Enumerated(value = EnumType.STRING)
    private TagLevel tagLevel;

    @ApiModelProperty(value = "申请经办ID")
    @Column(name = "agent_id", nullable = false, columnDefinition = "bigint(20) comment '申请经办ID'")
    private Long agentId;

    @ApiModelProperty(value = "申请经办代号")
    @Column(name = "agent_code", columnDefinition = "varchar(100) comment '申请经办代号'")
    private String agentCode;

    @ApiModelProperty(value = "申请经办姓名")
    @Column(name = "agent_name", columnDefinition = "varchar(100) comment '申请经办姓名'")
    private String agentName;

    @ApiModelProperty(value = "前一次AT")
    @Column(name = "last_at", columnDefinition = "varchar(1000) comment '前一次AT'")
    private String lastAt;

    @ApiModelProperty(value = "前一次CT")
    @Column(name = "last_ct", columnDefinition = "varchar(1000) comment '前一次CT'")
    private String lastCt;

    @ApiModelProperty(value = "前一次maxAT")
    @Column(name = "last_max_at", columnDefinition = "varchar(20) comment '前一次maxAT'")
    private String lastMaxAt;

    @ApiModelProperty(value = "前一次maxCT")
    @Column(name = "last_max_ct", columnDefinition = "varchar(20) comment '前一次maxCT'")
    private String lastMaxCt;

    @ApiModelProperty(value = "本次AT")
    @Column(name = "current_at", columnDefinition = "varchar(1000) comment '本次AT'")
    private String currentAt;

    @ApiModelProperty(value = "本次CT")
    @Column(name = "current_ct", columnDefinition = "varchar(1000) comment '本次CT'")
    private String currentCt;

    @ApiModelProperty(value = "本次maxAT")
    @Column(name = "current_max_at", columnDefinition = "varchar(20) comment '本次maxAT'")
    private String currentMaxAt;

    @ApiModelProperty(value = "本次maxCT")
    @Column(name = "current_max_ct", columnDefinition = "varchar(20) comment '本次maxCT'")
    private String currentMaxCt;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "created_at", columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "updated_at", columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
