package cn.caijiajia.collectionengine.dto;

import lombok.Data;

@Data
public class SchedulePlanDetail {

    private String scheduleDate;

    /**
     * 预估案件量
     */
    private Integer estimateCaseCount;

    /**
     * 实际排班人数
     */
    private Integer schedulePerCount;

    /**
     * 预估排班人数
     */
    private Integer preScheduleCount;

    /**
     * 出勤率
     */
    private Double attendanceRate;

    /**
     * 预估人均负荷量
     */
    private Integer estimatePerCapacity;

    private String scheduleCode;
}
