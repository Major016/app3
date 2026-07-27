package cn.caijiajia.collection.bo.outsourcing;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TencentRecordsResultBo {

    @ExcelProperty(index = 1)
    private String custNo;

    @ExcelProperty(index = 2)
    private String caller;

    @ExcelProperty(index = 3)
    private Date collectionAt;

    @ExcelProperty(index = 4)
    private String memo;

    @ExcelProperty(index = 5)
    private String callTime;

    @ExcelProperty(index = 6)
    private String recordAdr;

}