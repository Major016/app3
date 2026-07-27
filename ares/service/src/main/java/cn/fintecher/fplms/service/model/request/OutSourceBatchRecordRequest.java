package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 委外批次列表页面提交对象
 * @Author: gufeng
 * @Date: 2022/1/07 16:37
 * @Description:
 */
@Data
public class OutSourceBatchRecordRequest {

    private Long id;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("申请号")
    private String applyNo;

    @ApiModelProperty("公司ID")
    private Long companyId;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("公司名称")
    private String companyCode;

    @ApiModelProperty("批次状态")
    private ApplyStatus status;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("案件数量")
    private Integer caseAmount;

    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("欠款总金额")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("委外开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustStartDate;

    @ApiModelProperty("委外到期日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("人工标识")
    private String manualFlag;

    @ApiModelProperty("审批时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date approvalAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("生成委外文件状态")
    private String fileStatus;


}
