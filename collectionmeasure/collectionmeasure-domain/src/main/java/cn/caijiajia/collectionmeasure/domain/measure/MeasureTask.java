package cn.caijiajia.collectionmeasure.domain.measure;

import cn.caijiajia.collectionmeasure.domain.enums.MeasureSubjectType;
import cn.caijiajia.collectionmeasure.domain.enums.MeasureType;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * MeasureTask
 *
 * @author shijianpeng
 */
@Data
public class MeasureTask implements Serializable {
    private static final long serialVersionUID = 1219898861223602973L;
    /**
     * 任务主体
     */
    private String subject;
    /**
     * 任务主体类型
     */
    private MeasureSubjectType subjectType;
    // 通用
    /**
     * 任务Id
     */
    private String taskId;
    /**
     * 目标数据日期：方案/试算，传入需要计算的日期
     */
    private Date measureDate;
    /**
     * 测算类型
     */
    private MeasureType measureType;
    /**
     * 表达式
     */
    private String expression;
    // 不通用
    /**
     * 详单月份
     */
    private Date reportDate;

    /**
     * 业务线
     */
    private String tenantCode;
}
