package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * The type Law batch info query req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Data
@ApiModel(value = "LawBatchInfoQueryReq",description = "批次信息查询请求")
public class LawBatchInfoQueryReq extends PageReq {

    private static final long serialVersionUID = 7133882487206584978L;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("批次状态")
    private String batchStatus;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("创建开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("创建结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

}
