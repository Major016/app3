package cn.caijiajia.collectionengine.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.optaplanner.core.api.domain.entity.PlanningEntity;
import org.optaplanner.core.api.domain.variable.PlanningVariable;

/**
 * 排班信息表
 */
@Data
@PlanningEntity
//@EqualsAndHashCode(onlyExplicitlyIncluded = true)
//@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignment {

    private ShiftAssignment(){

    }

    public ShiftAssignment(Shift shift, Collector collector) {
        this.shift = shift;
        this.collector = collector;
    }

    /**
     * 排班日期
     */
    @EqualsAndHashCode.Include
    private Shift shift;
    
    @EqualsAndHashCode.Include
    @PlanningVariable(valueRangeProviderRefs = "collectorRange")
    private Collector collector;
    private ShiftStatus status;
}
