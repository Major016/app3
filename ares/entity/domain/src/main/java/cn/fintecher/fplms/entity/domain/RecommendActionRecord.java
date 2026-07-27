package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RecommendActionRecord
 *
 * @author: feiyang.duan
 * @date: 2022/12/12 10:22 AM
 * @description: 智能推荐用户动作记录表
 */
@Data
@Entity
@Table(name = "plc_recommend_action_record")
@org.hibernate.annotations.Table(appliesTo = "plc_recommend_action_record", comment = "智能推荐用户动作记录表")
public class RecommendActionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("ares用户id")
    @Column(columnDefinition = "BIGINT(20) comment 'ares用户id'")
    private Long userId;

    @ApiModelProperty("客户uid")
    @Column(columnDefinition = "varchar(350) comment '客户uid'")
    private String cusUid;

    @ApiModelProperty("案件号")
    @Column(columnDefinition = "varchar(350) comment '案件号'")
    private String caseNumber;

    @ApiModelProperty("客户联系人id")
    @Column(columnDefinition = "BIGINT(20) comment '客户联系人id'")
    private Long contId;

    @ApiModelProperty("案件规则码")
    @Column(columnDefinition = "varchar(128) comment '案件规则码'")
    private String ruleCode;

    @ApiModelProperty("动作")
    @Column(columnDefinition = "varchar(64) comment '动作'")
    private String action;

    @ApiModelProperty("动作开始时间")
    @Column(columnDefinition = "datetime comment '动作开始时间'")
    private Date startTime;

    @ApiModelProperty("动作结束时间")
    @Column(columnDefinition = "datetime comment '动作结束时间'")
    private Date endTime;

    @ApiModelProperty("动作或页面的持续时长")
    @Column(columnDefinition = "INT(11) comment '动作或页面的持续时长'")
    private Integer duration;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
