package cn.fintecher.fplms.service.model.response;


import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/2 16:44
 * @Description:
 */
@Data
public class TryRunCollectionDetail {

    @ApiModelProperty("用户ID")
    @ExcelProperty("催收员ID")
    private Long userId;

    @ApiModelProperty("用户姓名")
    @ExcelProperty("用户姓名")
    private String realName;

    @ApiModelProperty("分案开关")
    @ExcelProperty("分案开关")
    private String caseSwitch;

    @ApiModelProperty("分案系数")
    @ExcelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("规则code")
    @ExcelProperty("规则code")
    private String ruleCode;

}
