package cn.caijiajia.collectionengine.solve;

import cn.caijiajia.collectionengine.entity.*;
import org.apache.commons.math3.stat.descriptive.moment.Variance;
import org.optaplanner.core.api.score.buildin.hardmediumsoft.HardMediumSoftScore;
import org.optaplanner.core.api.score.calculator.EasyScoreCalculator;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ShiftScoreCalculator implements EasyScoreCalculator<ShiftTable, HardMediumSoftScore> {
    @Override
    public HardMediumSoftScore calculateScore(ShiftTable shiftTable) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // hardScore: 连续上班天数和连续休假天数，触发则扣分
        AtomicInteger hardScore = new AtomicInteger(0);
        shiftTable.getCollectors().forEach(collector -> {
            int maxWorkDays = 0;
            int maxFreeDays = 0;
            for (Shift shift : shiftTable.getShiftList()) {
                ShiftStatus status = shift.getShiftAssignments().entrySet().stream()
                        .filter(i -> i.getKey().substring(0,10).equals(sdf.format(shift.getScheduleDate())) && i.getValue() == collector)
                        .map(k -> ShiftStatus.valueOf(k.getKey().substring(k.getKey().lastIndexOf("|")+1)))
                        .findFirst()
                        .orElse(ShiftStatus.FREE);
                if (status == ShiftStatus.WORK) {
                    maxFreeDays = 0;
                    maxWorkDays++;
                } else {
                    maxFreeDays++;
                    maxWorkDays = 0;
                }
                // 一旦扣分就直接退出，不符合条件没必要再算了
                if (maxWorkDays >= shiftTable.getWorkDaysLimit()) {
                    hardScore.decrementAndGet();
                    return;
                }
                if (maxFreeDays >= shiftTable.getRestDaysLimit()) {
                    hardScore.decrementAndGet();
                    return;
                }
            }
        });
        // 如果为负分则不符合条件，直接返回
        if (hardScore.get() < 0) {
            return HardMediumSoftScore.of(hardScore.get(), 0, 0);
        }
        
        // mediumScore: 保证周末平均得分
        List<Double> weekends = new ArrayList<>();
        shiftTable.getCollectors().forEach(collector -> {
            int workInWeekendDays = 0;
            for (Shift shift : shiftTable.getShiftList()) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(shift.getScheduleDate());
                int week = cal.get(Calendar.DAY_OF_WEEK);
                if ((week == 6 || week == 0)
                        && ((shift.getShiftAssignments().containsKey(shift.getScheduleDate()+"|"+collector.getName()+ShiftStatus.WORK))
                            ||(shift.getShiftAssignments().containsKey(shift.getScheduleDate()+"|"+collector.getName()+ShiftStatus.FREE)))) {
                    workInWeekendDays++;
                }
            }
            weekends.add((double) workInWeekendDays);
        });
        // 计算周末工作员工的平均程度(方差)
        double weekendVariance = new Variance().evaluate(weekends.stream().mapToDouble(i -> i).toArray());
        int mediumScore = (int) -(weekendVariance * 100);

        
        List<Double> attendanceList = new ArrayList<>();
        // 每组总人数
//        Map<Option<String>, Long> groupCountMap = shiftTable.getCollectors().stream()
//                .collect(Collectors.groupingBy(Collector::getGroup, Collectors.counting()));
        Map<Optional<String>, Long> groupCountMap = shiftTable.getCollectors().stream()
                .collect(Collectors.groupingBy(a -> Optional.ofNullable(a.getGroup()), Collectors.counting()));
        for (Shift shift : shiftTable.getShiftList()) {
            // 当天每组出勤人数
//            Map<String, Long> groupDayCountMap =
            Map<Optional<String>, Long> groupDayCountMap = shift.getShiftAssignments().entrySet().stream().collect(Collectors.groupingBy(a -> Optional.ofNullable(a.getValue().getGroup()), Collectors.counting()));
            groupDayCountMap.forEach((g, c) -> {
                Long totalCount = Objects.requireNonNull(groupCountMap.get(g));
                attendanceList.add(c.doubleValue() / totalCount.doubleValue());
            });
        }
        // 每组每天出勤率方差
        double attendanceVariance = new Variance().evaluate(attendanceList.stream().mapToDouble(i -> i).toArray());
        // 保证出勤率平均得分
        int softScore = (int) -(attendanceVariance * 100);
        
        return HardMediumSoftScore.of(0, mediumScore, softScore);
    }
}
