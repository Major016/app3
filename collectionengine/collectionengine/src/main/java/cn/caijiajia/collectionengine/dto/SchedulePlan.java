package cn.caijiajia.collectionengine.dto;

import lombok.Data;

import java.util.List;

@Data
public class SchedulePlan {

    String scheduleQueue;
    Integer queueTotalCount;
    Integer standardPerCapacity;
    Double normalRate;
    Integer actualPerMonth;
    Integer estimatePerMonth;
    List<SchedulePlanDetail> schedulePlanDetailList;
}
