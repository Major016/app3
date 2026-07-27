package cn.caijiajia.themis.dto.vo.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * The type Debt contract case info vo.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/7
 */
@Data
public class DebtContractCaseInfoVo {
    @ApiModelProperty("序号")
    private Integer id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户姓名")
    private String userName;

    @ApiModelProperty("身份证号")
    private String idNo;

    @ApiModelProperty("剩余总额")
    private String unpaidAmt;

    @ApiModelProperty("利息及从属权力")
    private String remark;

}
