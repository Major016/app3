package cn.caijiajia.collectionengine.entity;

import lombok.*;

import java.util.Date;


@Getter
@Setter
//@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
public class Collector {
    @EqualsAndHashCode.Include
    private Long id ;
    private String name;
    private String group;// 工作组
    private int restDays;//连续休息天数限制
    private int workDays;//连续排班天数限制
    private Date workDate;//工作日期
    private Date restDate;//休息日期
    private int workDaysTotal;//工作天数总计
    private Integer queueDistributeType; //队列类型
    //本月周末还剩天数
    private Integer WeekendDaysTotal;
    //本月还剩总工作天数
    private Integer WorkingDaysLeft;
    //用于半月模式。记录上半月的还剩总工作天数
    private Integer halfMonthWorkingDaysLeft;
}
