package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * The type Law repayment record resp.
 *
 * @author shijianpeng
 */
@ApiModel("还款流水Resp")
@Data
public class LawRepaymentRecordResp implements Serializable {
    private static final long serialVersionUID = -8731027869049490482L;
    @ApiModelProperty("还款流水号")
    private String repayNo;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("还款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date repayDate;
    @ApiModelProperty("还款金额")
    @NumberFormat("##.00")
    private double repayAmt;
    @ApiModelProperty("是否结清（Y:是 N:否）")
    private String paidOffFlag;
    @ApiModelProperty("是否结清")
    private String paidOffFlagDesc;
    @ApiModelProperty("状态（TO_BE_VERIFIED-待核对、VERIFIED_FAIL-核对不通过、VERIFIED_SUCCESS-核对通过）")
    private String status;
    @ApiModelProperty("状态")
    private String statusDesc;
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
