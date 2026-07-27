package cn.caijiajia.collectionmeasure.domain.measure.input;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * MeasureReaderInput
 *
 * @author shijianpeng
 */
@Data
public class MeasureReaderInput implements Serializable {
    private static final long serialVersionUID = -8014178322188314006L;
    // 任务信息
    /**
     * Task
     */
    private MeasureTask measureTask;
    // 指标信息
    /**
     * 指标Code
     */
    private String indexCode;
    /**
     * 指标来源
     */
    private String indexSource;
    // 限制
    /**
     * 日期类型-限制数据
     */
    private String dateRangeLimit;
    /**
     * 出勤日期开始-限制数据（计算可得）
     */
    private Date dateRangeStart;
    /**
     * 出勤日期结束-限制数据（计算可得）
     */
    private Date dateRangeEnd;
    // 限制圈人
    /**
     * 员工号-限制人
     */
    private List<String> employeeNumbers;
    /**
     * 出勤日期-限制人
     */
    private Date attendanceDateLimit;
    /**
     * 队列-限制圈人
     */
    private Set<String> queueNamesLimit;
    /**
     * 作业标签-限制圈人
     */
    private Set<String> jobLabelsLimit;
    /**
     * 职场-限制圈人
     */
    private Set<String> jobMarketsLimit;
    /**
     * 绩效标识-限制圈人
     */
    private Set<String> specialTagsLimit;
}
