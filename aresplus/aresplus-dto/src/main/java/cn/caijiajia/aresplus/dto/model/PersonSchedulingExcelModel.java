package cn.caijiajia.aresplus.dto.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 人员管理自动化，班表调整场景
 * 包括：单人换班，多人换班
 * @author wudi
 */
@Data
public class PersonSchedulingExcelModel {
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

    @ApiModelProperty("人员1")
    @ExcelProperty(value = "人员1")
    private String firstPerson;

    @ApiModelProperty("日期1")
    @ExcelProperty(value = "日期1")
    private String firstSchedulingDate;

    @ApiModelProperty("上下半天1")
    @ExcelProperty(value = "上下半天1")
    private String firstHalfDay;

    @ApiModelProperty("人员2")
    @ExcelProperty(value = "人员2")
    private String secondPerson;

    @ApiModelProperty("日期2")
    @ExcelProperty(value = "日期2")
    private String secondSchedulingDate;

    @ApiModelProperty("上下半天2")
    @ExcelProperty(value = "上下半天2")
    private String secondHalfDay;

    @ApiModelProperty("排班状态")
    @ExcelProperty(value = "排班状态")
    private String secondScheduleStatus;

    @ApiModelProperty("是否参与分案")
    @ExcelProperty(value = "是否参与分案")
    private String secondPartScheduling;
}
