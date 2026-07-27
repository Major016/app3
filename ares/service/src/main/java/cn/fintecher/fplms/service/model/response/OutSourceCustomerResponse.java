package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.OutCustomerStatus;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 13:40
 * @Description:
 */
@Data
public class OutSourceCustomerResponse extends CaseInfoResponse{

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("申请号")
    private String applyNo;

    @ApiModelProperty("公司ID")
    private Long companyId;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("订单笔数")
    private Integer orderCount;

    @ApiModelProperty("实际回收时间")
    private Date realityRecycleDate;

    @ApiModelProperty("委外开始时间")
    private Date entrustStartDate;

    @ApiModelProperty("委外到期时间")
    private Date entrustEndDate;

    @ApiModelProperty("审批日期")
    private Date approvalAt;

    @ApiModelProperty(notes = "客户状态")
    @Enumerated(EnumType.STRING)
    private OutCustomerStatus customerStatus;

    @ApiModelProperty("修改人姓名")
    private String updatedRealName;

    @ApiModelProperty("更新时间")
    private Date updatedAt;



}
