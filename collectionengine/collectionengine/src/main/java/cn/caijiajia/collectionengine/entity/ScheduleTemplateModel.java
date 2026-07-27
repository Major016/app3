package cn.caijiajia.collectionengine.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

/**
 * 自动排班导入模板模型
 */
@Data
@ContentRowHeight(10)
@HeadRowHeight(20)
@ColumnWidth(20)
public class ScheduleTemplateModel extends ImportModel{

    /**
     * 排班任务名称
     */
    @ExcelProperty(value = "排班任务名称")
    private String scheduleName;

    /**
     * 排班年份
     */
    @ExcelProperty(value = "排班年份")
    private String scheduleYear;

    /**
     * 排班月份
     */
    @ExcelProperty(value = "排班月份")
    private String scheduleMonth;

    /**
     * 逾期阶段
     */
    @ExcelProperty("逾期阶段")
    private String overdueStage;

    /**
     * 天数范围
     */
    @ExcelProperty("天数范围")
    private String daysRange;

    /**
     * 催收类型
     */
    @ExcelProperty("催收类型")
    private String collectionType;

    /**
     * 排班队列
     */
    @ExcelProperty("排班队列")
    private String scheduleQueue;

    /**
     * 配置类型
     */
    @ExcelProperty("配置类型")
    private String configType;





}
