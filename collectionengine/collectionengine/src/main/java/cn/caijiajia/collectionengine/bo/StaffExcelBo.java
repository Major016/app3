package cn.caijiajia.collectionengine.bo;

import cn.caijiajia.collectionengine.entity.ImportModel;
import cn.caijiajia.collectionengine.solve.ExcelBaseData;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class StaffExcelBo extends ImportModel {
    @ExcelProperty("用户名")
    private String userName;

    @ExcelProperty("队列名称")
    private String queueName;

    @ExcelProperty("出勤分案情况")
    private String queueDistributeType;

    @ExcelProperty("姓名")
    private String realName;

    @ExcelProperty("所属行政组")
    private String fromGroup;

    //队列ID
    @ExcelIgnore
    private Long queueId;

    // 出勤分案情况
    @ExcelIgnore
    private Integer queueDistributeTypeCode;
}
