package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * The type Law batch info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/6
 */
@Data
@ApiModel(value = "LawBatchInfoResp",description = "批次信息查询响应实体")
public class LawBatchInfoResp {
    private Long id;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("业务模式")
    private String lawsuitMode;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("客户数")
    private Long customerCount;

    @ApiModelProperty("案件笔数")
    private Long caseCount;

    @ApiModelProperty("案件总额（元）")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("委案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date entrustTime;

    @ApiModelProperty("委案到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("批次状态")
    private String batchStatus;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("是否发送短信回执")
    private Integer sendSmsReceipt;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("债转协议状态")
    private String debtContractStatus;

    @ApiModelProperty("推送文件状态")
    private Integer pushFileStatus;
}
