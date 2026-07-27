package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.DataFromSource;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Date: 2020-04-30
 * @Description: 排班管理 排班列表导出返回类
 */
@Data
public class UserSchedulingExportModel {
    @ApiModelProperty("用户名")
    @ExcelAnno(cellName = "用户名")
    @ExcelProperty(value = "用户名",index = 0)
    private String userName;

    @ApiModelProperty("排班日期")
    @ExcelAnno(cellName = "排班日期")
    @ExcelProperty(value = "排班日期",index = 1)
    private String schedulingDate ;

    @ApiModelProperty("是否参与分案")
    @ExcelAnno(cellName = "是否参与分案")
    @ExcelProperty(value = "是否参与分案",index = 2)
    private String partScheduling;

    @ApiModelProperty("班")
    @ExcelAnno(cellName = "班")
    @ExcelProperty(value = "班",index = 3)
    private String scheduling;

    @ApiModelProperty("休")
    @ExcelAnno(cellName = "休")
    @ExcelProperty(value = "休",index = 4)
    private String schedulingRest;

    @ApiModelProperty("年假")
    @ExcelAnno(cellName = "年假")
    @ExcelProperty(value = "年假",index = 5)
    private String annualLeave;

    @ApiModelProperty("事假")
    @ExcelAnno(cellName = "事假")
    @ExcelProperty(value = "事假",index = 6)
    private String compassionateLeave;

    @ApiModelProperty("病假")
    @ExcelAnno(cellName = "病假")
    @ExcelProperty(value = "病假",index = 7)
    private String sickLeave;

    @ApiModelProperty("其他")
    @ExcelAnno(cellName = "其他")
    @ExcelProperty(value = "其他",index = 8)
    private String schedulingOther;

    @ApiModelProperty("备注")
    @ExcelAnno(cellName = "备注")
    @ExcelProperty(value = "备注",index = 9)
    private String remake;

}
