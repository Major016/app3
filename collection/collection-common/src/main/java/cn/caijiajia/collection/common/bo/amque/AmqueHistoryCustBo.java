package cn.caijiajia.collection.common.bo.amque;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AmqueHistoryCustBo {

    @ApiModelProperty("客户号")
    private String customerCode;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("客户姓名")
    private String name;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("逾期天数")
    private String overdueDays;

    @ApiModelProperty("逾期总金额")
    private String debtSum;

    @ApiModelProperty("总欠款金额（欠款总额）")
    private String totalLoanAmount;

}
