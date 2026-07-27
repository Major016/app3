package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * The type Repayment record page resp.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "RepaymentRecordPageResp",description = "还款流水分页数据响应实体")
public class RepaymentRecordPageResp {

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

    @ApiModelProperty("还款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date repayDate;

    @ApiModelProperty("还款金额")
    private BigDecimal repayAmt;

    @ApiModelProperty("官费金额")
    private BigDecimal governmentFee;

    @ApiModelProperty("是否结清（Y:是 N:否）")
    private String paidOffFlag;

    @ApiModelProperty("状态（TO_BE_VERIFIED-待核对、VERIFIED_FAIL-核对不通过、VERIFIED_SUCCESS-核对通过）")
    private String status;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private String updatedBy;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;



}
