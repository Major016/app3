package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "plc_call_center")
@org.hibernate.annotations.Table(appliesTo = "plc_call_center",comment = "呼叫中心表")
public class CallCenter extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(50) comment '通话ID'")
    private String callId;

    @ApiModelProperty(value = "案件记录ID")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_followup_record_id", columnDefinition = "bigint(20) comment '案件记录ID'", foreignKey = @ForeignKey(name = "null"))
    private CaseFollowupRecord caseFollowupRecord;

    @ApiModelProperty(value = "呼叫类型 0呼入,1呼出,2转接")
    @Column(columnDefinition = "varchar(2) comment '呼叫类型 0呼入,1呼出,2转接'")
    private String callType;

    @ApiModelProperty(value = "主叫号码")
    @Column(columnDefinition = "varchar(20) comment '主叫号码'")
    private String sendAccount;

    @ApiModelProperty(value = "被叫号码")
    @Column(columnDefinition = "varchar(20) comment '被叫号码'")
    private String acceptedAccount;

    @ApiModelProperty(value = "坐席分机")
    @Column(columnDefinition = "varchar(20) comment '坐席分机'")
    private String agentExt;

    @ApiModelProperty(value = "开始时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '开始时间YYYYMMDDHHMMSS'")
    private String startTime;

    @ApiModelProperty(value = "排队开始时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '排队开始时间YYYYMMDDHHMMSS'")
    private String inqueueStarttime;

    @ApiModelProperty(value = "排队结束时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '排队结束时间YYYYMMDDHHMMSS'")
    private String inqueueEndtime;

    @ApiModelProperty(value = "振铃时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '振铃时间YYYYMMDDHHMMSS'")
    private String ringTime;

    @ApiModelProperty(value = "应答时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '应答时间YYYYMMDDHHMMSS'")
    private String answerTime;

    @ApiModelProperty(value = "结束时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "varchar(20) comment '结束时间YYYYMMDDHHMMSS'")
    private String endTime;

    @ApiModelProperty(value = "排队时长-秒")
    @Column(columnDefinition = "varchar(20) comment '排队时长-秒'")
    private String queueLength;

    @ApiModelProperty(value = "振铃时长-秒")
    @Column(columnDefinition = "varchar(20) comment '振铃时长-秒'")
    private String ringLength;

    @ApiModelProperty(value = "通话时长-秒")
    @Column(columnDefinition = "varchar(20) comment '通话时长-秒'")
    private String talkLength;

    @ApiModelProperty(value = "是否转出：1有转出 0无")
    @Column(columnDefinition = "varchar(20) comment '是否转出：1有转出 0无'")
    private String isTrans;

    @ApiModelProperty(value = "坐席工号")
    @Column(columnDefinition = "varchar(20) comment '坐席工号'")
    private String agentId;

    @ApiModelProperty(value = "呼损结束原因 0挂机（默认）、1用户挂机、2平台挂机")
    @Column(columnDefinition = "varchar(20) comment '呼损结束原因 0挂机（默认）、1用户挂机、2平台挂机'")
    private String callStatus;

    @ApiModelProperty(value = "录音文件")
    @Column(columnDefinition = "varchar(255) comment '录音文件'")
    private String recordFile;

}
