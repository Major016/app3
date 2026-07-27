package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinalStatementPageReq extends PageRequest{
    private static final long serialVersionUID = -1904614093378222114L;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("供应商简称")
    private String supplierShortName;

    @ApiModelProperty("费用类型名称")
    private String feeName;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("结算单编号")
    private String settleAccountCode;

    @ApiModelProperty("结算周期开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date settleBeginTime;

    @ApiModelProperty("结算周期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date settleEndTime;

    @ApiModelProperty("最大结算生成时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxSettleGenerateTime;

    @ApiModelProperty("最小结算生成时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minSettleGenerateTime;

    @ApiModelProperty("最大提交结算时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxStatementTime;

    @ApiModelProperty("最小提交结算时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minStatementTime;

    @ApiModelProperty("关联业务事项")
    private String businessItem;

    @ApiModelProperty("供应商类型")
    private String supplierType;
}
