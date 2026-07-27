package cn.caijiajia.collectionengine.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
//@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Shift {

    @EqualsAndHashCode.Include
    private Long id;

    private Date scheduleDate;//排班日期

    private int sourceCount;//应排班人数

    /*
    * 预估排班人数
    * */
    private int preScheduleCount;

    /**
     * 新增字段： 判断是否属于（10-30）的后30天，前10天只做参数，不参与调配
     */
    private boolean shouldShift;

    private Map<String,Collector> shiftAssignments;

    //出勤率
    private Double attendanceRate;
}
