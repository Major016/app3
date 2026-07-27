package cn.caijiajia.themis.dto.req.law;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * The type Law batch entrust req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/7
 */
@Data
@ApiModel(value = "LawBatchEntrustReq",description = "批次委案请求")
public class LawBatchEntrustReq {
    @ApiModelProperty("批次号")
    @NotBlank(message = "批次号不为空")
    private String batchNo;

    @ApiModelProperty("受让主体-统一社会信用代码")
    private String assignedSubject;

    @ApiModelProperty("业务模式")
    @NotBlank(message = "业务模式不为空")
    private String lawsuitMode;

    @ApiModelProperty("委案到期日")
    @NotNull(message = "委案到期日不为空")
    @DateTimeFormat("yyyy-MM-dd")
    private Date entrustDate;

    @ApiModelProperty("备注")
    private String remark;
}
