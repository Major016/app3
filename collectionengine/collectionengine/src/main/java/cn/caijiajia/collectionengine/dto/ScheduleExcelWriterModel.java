package cn.caijiajia.collectionengine.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/3/1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleExcelWriterModel implements Serializable {
    private static final long serialVersionUID = 1602341773222025686L;
    @ExcelProperty(index=0,value={"序号"})
    private String id;
    @ExcelProperty(index=1,value={"用户名"})
    private String name;
    @ExcelProperty(index=2,value={"排班日期"})
    private String scheduleDate;
    @ExcelProperty(index=3,value={"参与分案"})
    private String isDivision;
    @ExcelProperty(index=4,value={"班"})
    private String onDuty;
    @ExcelProperty(index=5,value={"休"})
    private String isRest;
    @ExcelProperty(index=6,value={"年假"})
    private String annualLeave;
    @ExcelProperty(index=7,value={"事假"})
    private String personalLeave;
    @ExcelProperty(index=8,value={"病假"})
    private String sickLeave;
    @ExcelProperty(index=9,value={"其他"})
    private String other;
    @ExcelProperty(index=10,value={"备注"})
    private String comment;
}
