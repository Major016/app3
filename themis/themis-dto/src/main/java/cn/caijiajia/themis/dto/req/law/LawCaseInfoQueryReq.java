package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * The type Law case info query req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/14
 */
@Data
@ApiModel(value = "LawCaseQueryReq",description = "案件池查询请求")
public class LawCaseInfoQueryReq extends PageReq {

    private static final long serialVersionUID = -8487198425746563966L;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户uid")
    private List<String> uid;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("案件进展")
    private String caseProcess;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("委案到期日筛选开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date entrustStartTime;

    @ApiModelProperty("委案到期日筛选结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date entrustEndTime;

    @ApiModelProperty("打标状态")
    private String tagStatus;

    @ApiModelProperty("备注")
    private String remarkLike;

    @ApiModelProperty("跟进人")
    private String operatorName;

    @ApiModelProperty("分配状态:已分配-ALLOT,未分配-UNALLOT")
    private String allotStatus;

    @ApiModelProperty("分配时间筛选开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date allotStartDate;

    @ApiModelProperty("分配时间筛选结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date allotEndDate;
}
