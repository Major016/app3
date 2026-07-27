package cn.fintecher.fplms.service.model;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 减免月度数据
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReductionMonthDataModel implements Serializable {
    private static final long serialVersionUID = 6455707601644486127L;
    /**
     * 队列名
     */
    @ExcelProperty(index = 1)
    private String queueName;
    /**
     * 规则码
     */
    @ExcelProperty(index = 2)
    private String ruleCode;
    /**
     * 息费额度金额(单位：元)
     */
    @ExcelProperty(index = 3)
    private String canAdjustAmount;
    /**
     * 息费额度人头
     */
    @ExcelProperty(index = 4)
    private String canAdjustNum;
    /**
     * 月度Key
     */
    @ExcelProperty(index = 5)
    private String monthKey;
}
