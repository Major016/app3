package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/4 20:36
 * @Desc
 */
@Data
@Entity
public class PlcCallNoAnswerRecordExt {

    @Id
    private Long id;

    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(64) comment '通话ID'")
    private String callId;

    @ApiModelProperty(value = "客户号")
    @Column
    private String caseNumber;

    @ApiModelProperty(value = "uid")
    @Column
    private String uid;

    @ApiModelProperty(value = "主叫号码")
    @Column
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    @Column
    private String dnis;

    @ApiModelProperty(value = "易迅业务流水id")
    @Column
    private String connId;

    @ApiModelProperty(value = "客户联系人表id")
    @Column
    private Long contactId;

    @ApiModelProperty(value = "联系人姓名")
    @Column
    private String contactName;

    @ApiModelProperty(value = "呼叫类型")
    @Column
    private Integer callType;

    @ApiModelProperty("创建时间")
    @Column
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column
    private Date updatedAt;

    @ApiModelProperty("客户姓名")
    @Column
    private String customerName;

    @ApiModelProperty("业务场景code")
    @Column
    private String businessCode;


    @ApiModelProperty("应处理人")
    @Column
    private Long responsibleId;

}


