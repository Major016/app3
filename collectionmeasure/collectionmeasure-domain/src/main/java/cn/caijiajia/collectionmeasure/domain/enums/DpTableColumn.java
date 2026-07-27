package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * DP表列定义
 *
 * @author shijianpeng
 */
public enum DpTableColumn {
    /**
     * 批次号,年月日001
     */
    batchNo,
    /**
     * 批次状态，默认为1
     */
    batchStatus,
    /**
     * 产出表标识
     *
     * @see cn.caijiajia.collectionmeasure.domain.enums.DpFlagTableId
     */
    tableId,
    /**
     * 跑数时间
     */
    rcdTim,

    /**
     * 出勤日期
     */
    attendanceDate,
    /**
     * 工号
     */
    employeeNumber,
    /**
     * 队列
     */
    queueName,
    /**
     * 使用场景
     */
    scene,

    /**
     * 队列目标值
     */
    targetValue,

    /**
     * 指标key
     */
    fieldKey,
    /**
     * 指标Value
     */
    fieldValue,
    /**
     * 业务线
     */
    tenantCode
}
