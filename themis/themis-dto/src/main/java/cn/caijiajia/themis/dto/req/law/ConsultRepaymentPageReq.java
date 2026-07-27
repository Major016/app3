package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


/**
 * The type Consult repayment page req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "LawCaseConsultListReq",description = "协商还款列表查询请求")
public class ConsultRepaymentPageReq extends PageReq {

    private static final long serialVersionUID = 3252584347657119451L;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("状态")
    private String repayStatus;

    @ApiModelProperty("协商日期开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date consultDateBegin;

    @ApiModelProperty("协商日期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date consultDateEnd;

    @ApiModelProperty("创建时间开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtBegin;

    @ApiModelProperty("创建时间结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}
