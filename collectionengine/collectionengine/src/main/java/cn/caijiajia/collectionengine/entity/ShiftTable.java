package cn.caijiajia.collectionengine.entity;


import lombok.Data;
import org.optaplanner.core.api.domain.solution.*;
import org.optaplanner.core.api.domain.valuerange.ValueRangeProvider;
import org.optaplanner.core.api.score.buildin.hardmediumsoft.HardMediumSoftScore;

import java.util.List;

@Data
@PlanningSolution
public class ShiftTable {

    @ValueRangeProvider(id ="collectorRange")
    @ProblemFactCollectionProperty
    List<Collector> collectors;

    @PlanningEntityCollectionProperty
    private List<ShiftAssignment> shiftAssignmentList;

    @ProblemFactProperty
    private int restDaysLimit;//连续休息天数限制
    @ProblemFactProperty
    private int workDaysLimit;//连续排班天数限制

    @ProblemFactCollectionProperty
    private List<Shift> shiftList;

    private String scheduleYear;
    private String scheduleMonth;
    private String scheduleCode;


    @PlanningScore
    private HardMediumSoftScore score;

    private ShiftTable() {
    }


    public ShiftTable(List<Collector> collectors, List<ShiftAssignment> shiftAssignmentList ,int restDaysLimit, int workDaysLimit, List<Shift> shiftList, String scheduleYear, String scheduleMonth, String scheduleCode) {
        this.collectors = collectors;
        this.shiftAssignmentList = shiftAssignmentList;
        this.restDaysLimit = restDaysLimit;
        this.workDaysLimit = workDaysLimit;
        this.shiftList = shiftList;
        this.scheduleYear = scheduleYear;
        this.scheduleMonth = scheduleMonth;
        this.scheduleCode = scheduleCode;
//        this.score = score;
    }
}
