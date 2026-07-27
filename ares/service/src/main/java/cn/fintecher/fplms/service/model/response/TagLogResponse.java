package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: TagLogResponse
 *
 * @author: feiyang.duan
 * @date: 2022/11/14 3:17 PM
 * @description:
 */
@Data
public class TagLogResponse {
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "客户号")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "手机号")
    private String phoneNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "标签级别")
    private TagLevel tagLevel;

    @ApiModelProperty(value = "申请经办ID")
    private Long agentId;

    @ApiModelProperty(value = "申请经办代号")
    private String agentCode;

    @ApiModelProperty(value = "申请经办姓名")
    private String agentName;

    @ApiModelProperty(value = "前一次AT")
    private String lastAt;

    @ApiModelProperty(value = "前一次CT")
    private String lastCt;

    @ApiModelProperty(value = "前一次maxAT")
    private String lastMaxAt;

    @ApiModelProperty(value = "前一次maxCT")
    private String lastMaxCt;

    @ApiModelProperty(value = "本次AT")
    private String currentAt;

    @ApiModelProperty(value = "本次CT")
    private String currentCt;

    @ApiModelProperty(value = "本次maxAT")
    private String currentMaxAt;

    @ApiModelProperty(value = "本次maxCT")
    private String currentMaxCt;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date updatedAt;
}
