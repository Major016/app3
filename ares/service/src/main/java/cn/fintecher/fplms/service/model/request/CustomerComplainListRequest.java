package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class CustomerComplainListRequest {
    @ApiModelProperty("客户号")
    private String custNo;

    @ApiModelProperty("客户姓名")
    private String custName;

    @ApiModelProperty(notes = "投诉人类型")
    @Enumerated(EnumType.STRING)
    private ComplainPersonType complainPersonType;

    @ApiModelProperty("投诉人姓名")
    private String complainPersonName;

    @ApiModelProperty("联系电话")
    private String contractPhone;

    @ApiModelProperty(notes = "投诉来源")
    @Enumerated(EnumType.STRING)
    private ComplainSource complainSource;

    @ApiModelProperty(notes = "投诉类型")
    @Enumerated(EnumType.STRING)
    private ComplainType complainType;

    @ApiModelProperty(notes = "投诉模块")
    @Enumerated(EnumType.STRING)
    private ComplainModule complainModule;

    @ApiModelProperty("被投诉人员")
    private String complainedPerson;

    @ApiModelProperty(notes = "处理状态")
    @Enumerated(EnumType.STRING)
    private ComplainStatus complainStatus;

    @ApiModelProperty("创建起始时间")
    private Date createBeginTime;

    @ApiModelProperty("创建结束时间")
    private Date createEndTime;

    @ApiModelProperty("最近处理人代号")
    private Long latestHandleNo;

    @ApiModelProperty("最近处理起始时间")
    private Date handleBeginTime;

    @ApiModelProperty("最近处理结束时间")
    private Date handleEndTime;

    @ApiModelProperty("流水号")
    private String serialNo;
}
