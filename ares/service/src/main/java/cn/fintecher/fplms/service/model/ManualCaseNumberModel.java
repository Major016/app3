package cn.fintecher.fplms.service.model;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/23 10:35
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ManualCaseNumberModel {
    @ApiModelProperty(value = "rowIndex")
    private Integer rowIndex;
    @ExcelProperty(value = "客户号")
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ExcelProperty(value = "用户名")
    private String userName;
}
