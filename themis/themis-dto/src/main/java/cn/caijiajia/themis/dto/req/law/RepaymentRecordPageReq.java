package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Date;


/**
 * The type Repayment record page req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "RepaymentRecordPageReq",description = "还款流水列表查询请求")
public class RepaymentRecordPageReq {

    @ApiModelProperty(value = "页码", required = true)
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码至少从1开始")
    private int pageNum;
    @ApiModelProperty(value = "每页大小", required = true)
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小至少从1开始")
    private int pageSize;


    private static final long serialVersionUID = -2670438931687165819L;

    @ApiModelProperty("还款流水号")
    private String repayNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("状态（TO_BE_VERIFIED-待核对、VERIFIED_FAIL-核对不通过、VERIFIED_SUCCESS-核对通过）")
    private String status;


    @ApiModelProperty("还款日期开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date repayDateBegin;

    @ApiModelProperty("还款日期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date repayDateEnd;

    @ApiModelProperty("创建时间开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtBegin;

    @ApiModelProperty("创建时间结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}
