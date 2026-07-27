package cn.fintecher.fplms.service.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户操作excel模板
 *
 * @author lzw
 * @version 1.0
 * @date 2021-6-21
 **/

@Data
public class UserSchedulingExcelModel {
    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误消息
     */
    @ExcelIgnore
    private String errorMsg;

    @ApiModelProperty(notes = "id")
    private Long id;

    @ApiModelProperty("用户名—登录名(登录账号)")
    @ExcelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty("排班日期-展示")
    @ExcelProperty(value = "排班日期")
    private String schedulingDate;

    @ApiModelProperty("参与分案")
    @ExcelProperty(value = "参与分案")
    private String partScheduling;

    @ApiModelProperty("班")
    @ExcelProperty(value = "班")
    private String scheduling;

    @ApiModelProperty("休")
    @ExcelProperty(value = "休")
    private String schedulingRest;

    @ApiModelProperty("年假")
    @ExcelProperty(value = "年假")
    private String annualLeave;

    @ApiModelProperty("事假")
    @ExcelProperty(value = "事假")
    private String compassionateLeave;

    @ApiModelProperty("病假")
    @ExcelProperty(value = "病假")
    private String sickLeave;

    @ApiModelProperty("其他")
    @ExcelProperty(value = "其他")
    private String schedulingOther;

    @ApiModelProperty("备注")
    @ExcelProperty(value = "备注")
    private String remake;
}