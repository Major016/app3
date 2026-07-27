package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_case_apply_agent_history")
@org.hibernate.annotations.Table(appliesTo = "plc_case_apply_agent_history", comment = "案件代办人记录登记表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseApplyAgentHistoryDto {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "case_number", columnDefinition = "VARCHAR(100) UNIQUE NOT NULL COMMENT '案件编号'")
    @ApiModelProperty(notes = "案件编号")
    private String caseNumber;

    @Column(name = "case_category", columnDefinition = "VARCHAR(50) NOT NULL COMMENT '案件类型'")
    @ApiModelProperty(notes = "案件类型")
    private ApplyCategory applyCategory;

    @Column(name = "case_description", columnDefinition = "VARCHAR(50) NOT NULL COMMENT '申请原因'")
    @ApiModelProperty(notes = "申请原因")
    private String applyDescription;

    @Column(name = "handler_code", columnDefinition = "VARCHAR(100) NOT NULL COMMENT '经办人号'")
    @ApiModelProperty(notes = "经办人号")
    private String handlerCode;

    @Column(name = "handler_name", columnDefinition = "VARCHAR(200) NOT NULL COMMENT '经办人姓名'")
    @ApiModelProperty(notes = "经办人姓名")
    private String handlerName;

    @Column(name = "current_agent_code", columnDefinition = "VARCHAR(100) NOT NULL COMMENT '代理经办人号'")
    @ApiModelProperty(notes = "代理经办人号")
    private String currentAgentCode;

    @Column(name = "current_agent_name", columnDefinition = "VARCHAR(200) NOT NULL COMMENT '代理经办人姓名'")
    @ApiModelProperty(notes = "代理经办人姓名")
    private String currentAgentName;

    @Column(name = "leave_due_date", columnDefinition = "DATETIME NOT NULL COMMENT '代办截止时间'")
    @ApiModelProperty(notes = "代办截止时间")
    private Date leaveDueDate;

    @Column(name = "apply_status", columnDefinition = "VARCHAR(50) NOT NULL COMMENT '审核状态'")
    @ApiModelProperty(notes = "审核状态")
    private ApplyStatus applyStatus;

    @Column(name = "approval_opinion", columnDefinition = "VARCHAR(200) NOT NULL COMMENT '审核意见'")
    @ApiModelProperty(notes = "审核意见")
    private String approvalOpinion;

    @ApiModelProperty("创建时间")
    @Column(name = "created_time", columnDefinition = "datetime(0) NOT NULL COMMENT '创建时间'")
    private Date timeCreated;

    @ApiModelProperty("修改时间")
    @Column(name = "modified_time", columnDefinition = " TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间'")
    private Date timeModified;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    @Column(columnDefinition = "varchar(30) comment '操作人代号'")
    private String operatorCode;


}
