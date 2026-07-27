package cn.caijiajia.collectionmeasure.domain.measure;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 指标值
 *
 * @author shijianpeng
 */
@Data
public class MeasureIndexValue implements Serializable {
    private static final long serialVersionUID = 1778471041387963953L;
    /**
     * 出勤日期
     */
    private Date attendanceDate;
    /**
     * 工号
     */
    private String employeeNumber;
    /**
     * 是否成功：true 成功 false 否
     */
    private Boolean success;
    /**
     * 指标Code
     */
    private String fieldKey;
    /**
     * 指标值
     */
    private String fieldValue;
}
