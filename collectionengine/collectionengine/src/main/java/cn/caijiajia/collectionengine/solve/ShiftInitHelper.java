package cn.caijiajia.collectionengine.solve;

import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.*;
import cn.caijiajia.collectionengine.entity.*;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleQueueMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleStaffMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.OutSourceScheduleDetailMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ShiftInitHelper {

    /**
     *
     */
    @Autowired
    private CollectionScheduleQueueMapper queueMapper;

    /**
     *
     */
    @Autowired
    private CollectionScheduleStaffMapper staffMapper;

    /**
     *
     */
    @Resource
    public OutSourceScheduleDetailMapper outSourceScheduleDetailMapper;

    /**
     *
     */
    @Autowired
    private Configs configs;

    /**
     *
     */
    public static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    /**
     *
     */ //初始化方案
    public ShiftTable doOptaInitSolve(OutSourceScheduleConfig configDto) throws Exception {
        log.debug("初始化人员分配策略");

        //根据队列名查询到所有队列id
        List<String> queueNameList = Arrays.asList(configDto.getScheduleQueue() != null ? configDto.getScheduleQueue().split("[,]") : null);
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.createCriteria().andQueueNameIn(queueNameList).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queues = queueMapper.selectByExample(example);
        //queues中的模式必须一致
        Map<Integer, List<CollectionScheduleQueue>> collect = queues.stream().collect(Collectors.groupingBy(CollectionScheduleQueue::getSchedulingMode));
        if(collect.keySet().size() > 1){
            log.warn("队列模式不一致，queueNameList：{}", queueNameList);
            throw new CjjClientException(ErrorResponseEnum.QUEUE_MODE_ERROR.getCode(), ErrorResponseEnum.QUEUE_MODE_ERROR.getMessage());
        }

        Map<Long, Integer> queueDistributeTypeMap = queues.stream().collect(Collectors.toMap(CollectionScheduleQueue::getId, CollectionScheduleQueue::getQueueDistributeType));
        //查询队列下所有经办名单
        List<Long> queueIdList = queues.stream().map(CollectionScheduleQueue::getId).collect(Collectors.toList());
        CollectionScheduleStaffExample staffExample = new CollectionScheduleStaffExample();
        staffExample.setOrderByClause("schedule_user_name asc");
        staffExample.createCriteria().andQueueIdIn(queueIdList).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleStaff> staffList = staffMapper.selectByExample(staffExample);
        List<Collector> collectors = staffList.stream().map(staff -> {
            Collector collector = new Collector();
            collector.setName(staff.getScheduleUserName());
            collector.setGroup(staff.getFromGroup());
            collector.setQueueDistributeType(queueDistributeTypeMap.get(staff.getQueueId()));
            return collector;
        }).collect(Collectors.toList());

        OutSourceScheduleDetailExample detailExample = new OutSourceScheduleDetailExample();
        detailExample.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode()).andDeletedFlagEqualTo(0);
        List<OutSourceScheduleDetail> outSourceScheduleDetails = outSourceScheduleDetailMapper.selectByExample(detailExample);
        List<Shift> shiftList = outSourceScheduleDetails.stream().map(object -> {
            Shift shift = new Shift();
            shift.setScheduleDate(DateUtils.getAssignDate(object.getScheduleDate()));
            shift.setSourceCount(object.getSchedulePerCount());
            shift.setPreScheduleCount(object.getPreScheduleCount());
            shift.setAttendanceRate(object.getAttendanceRate());
            return shift;
        }).collect(Collectors.toList());
        //按照年月分配每天排班计划

        Collections.sort(shiftList, new Comparator<Shift>() {
            @Override
            public int compare(Shift o1, Shift o2) {
                return o1.getScheduleDate().before(o2.getScheduleDate()) ? -1 : 1;
            }
        });

        List<ShiftAssignment> shiftAssignmentList = new ArrayList<>();

//        initRandomShift(configDto.getScheduleCode(), shiftList, collectors, shiftAssignmentList, map);
        //要先判断是全月还是半月的
        preInitRandomShift(configDto.getScheduleCode(), shiftList, collectors, shiftAssignmentList, queues.get(0).getSchedulingMode());

        ShiftTable shiftTable = new ShiftTable(collectors, shiftAssignmentList, 2, 10
                , shiftList, configDto.getScheduleYear(), configDto.getScheduleMonths(), configDto.getScheduleCode());
        return shiftTable;
    }

    /**
     * 预初始化随机排班
     * @param scheduleCode          scheduleCode
     * @param shiftList             shiftList
     * @param collectors            collectors
     * @param shiftAssignmentList   shiftAssignmentList
     * @param schedulingMode        schedulingMode
     */
    private void preInitRandomShift(String scheduleCode, List<Shift> shiftList, List<Collector> collectors, List<ShiftAssignment> shiftAssignmentList, Integer schedulingMode){

        //判断是全月还是半月
        if(schedulingMode == 1){
            boolean success = false;
            int count = 0;
            while (!success){
                if(count > 3){
                    break;
                }
                //全月
                Map<String, List<Integer>> assignCollectorMap = new HashMap<>();
                shiftAssignmentList.clear();
                shiftList.forEach(shift -> {
                    if (CollectionUtil.isNotEmpty(shift.getShiftAssignments())) {
                        shift.getShiftAssignments().clear();
                    }
                });

                Map<Integer, Pair<Integer, Integer>> scheduleCountMap = buildScheduleCountMap(shiftList);
                success = newInitRandomShift( shiftList, collectors, shiftAssignmentList, count, assignCollectorMap, null, scheduleCountMap);
                count++;
            }
            //如果然后还没成功就抛出异常
            if(!success){
                log.warn("全月排班失败，scheduleCode：" + scheduleCode);
                throw new CjjClientException(ErrorResponseEnum.SCHEDULE_AUTO_ERROR.getCode(),
                        ErrorResponseEnum.SCHEDULE_AUTO_ERROR.getMessage());
            }
        } else {
            boolean success = false;
            int count = 1;

            //先拆分 上半月1-15， 16-月底
            List<Shift> firstHalf = new ArrayList<>(shiftList.subList(0, 15));
            List<Shift> secondHalf = new ArrayList<>(shiftList.subList(15, shiftList.size()));
            while (!success){
                if(count > 3){
                    break;
                }
                //上半月
                Map<String, List<Integer>> assignCollectorMap = new HashMap<>();
                shiftAssignmentList.clear();
                firstHalf.forEach(shift -> {
                    if (CollectionUtil.isNotEmpty(shift.getShiftAssignments())) {
                        shift.getShiftAssignments().clear();
                    }
                });
                collectors.forEach(collector -> {collector.setHalfMonthWorkingDaysLeft(0);});
                Map<Integer, Pair<Integer, Integer>> scheduleCountMap = buildScheduleCountMap(shiftList);
                boolean firstSuccess = newInitRandomShift(firstHalf, collectors, shiftAssignmentList, count, assignCollectorMap, null, scheduleCountMap);
                int originalSize = shiftAssignmentList.size();
                if(firstSuccess){
                    //把上半月剩余工作日保留
                    collectors.forEach(collector -> {collector.setHalfMonthWorkingDaysLeft(collector.getWorkingDaysLeft());});
                    //下半月
                    //清除shiftAssignmentList
                    shiftAssignmentList.subList(0, originalSize);
                    secondHalf.forEach(shift -> {
                        if (CollectionUtil.isNotEmpty(shift.getShiftAssignments())) {
                            shift.getShiftAssignments().clear();
                        }
                    });
                    boolean secondSuccess = newInitRandomShift(secondHalf, collectors, shiftAssignmentList, count, assignCollectorMap, shiftList, scheduleCountMap);
                    //存在一个特殊情况，就是上半月补数的人和下半月补数的人是同一个，所以需要修改

                    if (secondSuccess){
                        success = true;
                    }
                }
                count++;
            }
            //如果然后还没成功就抛出异常
            if(!success){
                log.warn("半月排班失败，scheduleCode：" + scheduleCode);
                throw new CjjClientException(ErrorResponseEnum.SCHEDULE_AUTO_ERROR.getCode(),
                        ErrorResponseEnum.SCHEDULE_AUTO_ERROR.getMessage());
            }
        }
    }

    /**
     * @param shiftList 排班日期 - 列表
     */ //蛇形排班
    private void initShift(List<Shift> shiftList, List<Collector> collectors, List<ShiftAssignment> shiftAssignmentList) {
//        int start =0;
        int end = 0;
        int size = collectors.size();
        List<Collector> freeCollectorList = new ArrayList<>();
        for (Shift shift : shiftList) {
            List<Collector> avaCollectorList = new ArrayList<>();
            Map<String, Collector> assignMap = new HashMap<>();
            int sourceCount = shift.getSourceCount();
            //获取可排班人员
            avaCollectorList.addAll(freeCollectorList);
            int avaCount = freeCollectorList.size();//上轮可排班人数
            int remainCount = sourceCount - avaCount;//剩余须排班人数
//            end = !avaCollectorList.isEmpty() ? collectors.indexOf(avaCollectorList.get(avaCollectorList.size() -1)) : 0;//获取可排班队列的最后一位地址
            if (remainCount > 0) {//剩余须排班人数超出上轮可排班人数
                if (end + remainCount >= size) {//上轮可排班结束位 +剩余须排班人数超过
                    if (end == size - 1) {
                        avaCollectorList.addAll(collectors.subList(0, remainCount));
                        end = remainCount;
                    } else {
                        avaCollectorList.addAll(collectors.subList(end, size));
                        avaCollectorList.addAll(collectors.subList(0, remainCount));
                        end = remainCount;
                    }
                } else {
//                    end = !avaCollectorList.isEmpty() ? collectors.indexOf(avaCollectorList.get(avaCollectorList.size() -1)) : 0;
//                    if(end +remainCount >= size ){//上轮可排班结束位 +剩余须排班人数超过
//                        if(end == size -1){
//                            avaCollectorList.addAll(collectors.subList(0, remainCount));
//                        }else{
//                            avaCollectorList.addAll(collectors.subList(end, size));
//                            avaCollectorList.addAll(collectors.subList(0, remainCount));
//                        }
//                    }else{
                    avaCollectorList.addAll(collectors.subList(end, end + remainCount));
                    end = !avaCollectorList.isEmpty() ? collectors.indexOf(avaCollectorList.get(avaCollectorList.size() - 1)) + 1 : 0;
//                    }
                }
                freeCollectorList = collectors.stream().filter(a -> !avaCollectorList.contains(a)).collect(Collectors.toList());
                for (Collector avaCollector : avaCollectorList) {
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, avaCollector);
                    shiftAssignment.setStatus(ShiftStatus.WORK);
                    shiftAssignmentList.add(shiftAssignment);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + avaCollector.getName() + "|" + ShiftStatus.WORK, avaCollector);
                }
                for (Collector collector : freeCollectorList) {
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.FREE);
                    shiftAssignmentList.add(shiftAssignment);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + collector.getName() + "|" + ShiftStatus.FREE, collector);
                }
            } else {//剩余须排班人数未超出上轮可排班人数
                List<Collector> collectorList = avaCollectorList.subList(0, sourceCount);
                end = !collectorList.isEmpty() ? collectors.indexOf(collectorList.get(collectorList.size() - 1)) + 1 : 0;
                freeCollectorList = collectors.stream().filter(a -> !collectorList.contains(a)).collect(Collectors.toList());
                for (Collector avaCollector : collectorList) {
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, avaCollector);
                    shiftAssignment.setStatus(ShiftStatus.WORK);
                    shiftAssignmentList.add(shiftAssignment);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + avaCollector.getName() + "|" + ShiftStatus.WORK, avaCollector);
                }
                for (Collector collector : freeCollectorList) {
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.FREE);
                    shiftAssignmentList.add(shiftAssignment);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + collector.getName() + "|" + ShiftStatus.FREE, collector);
                }
            }
            shift.setShiftAssignments(assignMap);
        }

    }

    /**
     * @param scheduleCode This field was generated by MyBatis Generator.
     * @param scheduleCode This field corresponds to the database column out_source_schedule_config.schedule_code
     * @param scheduleCode This field corresponds to the database column out_source_schedule_staff_detail.schedule_code
     * @param scheduleCode This field corresponds to the database column out_source_schedule_detail.schedule_code
     * @param shiftList 排班日期 - 列表
     */ //严格按照条件来约束初始化排班
    private void initRandomShift(String scheduleCode, List<Shift> shiftList, List<Collector> collectors, List<ShiftAssignment> shiftAssignmentList, Map<String, Collector> map) {
        //按组分类，获得每组的人员
        Map<String, List<Collector>> groups = collectors.stream().collect(Collectors.groupingBy(collector -> collector.getGroup()));
        int queueCount = collectors.size();
        if (queueCount < 1) {
            return;
        }
        //应工作天数限制：应工作天数=ROUND_UP(当月实际人天/队列总人数)
        int actualManDaysPerMonth = shiftList.stream().map(item -> item.getSourceCount()).reduce(Integer::sum).orElse(0);
        int shouldWorkDays = new BigDecimal(actualManDaysPerMonth).divide(new BigDecimal(queueCount), 0, BigDecimal.ROUND_UP).intValue();

        for (Shift shift : shiftList) {
            Date scheduleDate = shift.getScheduleDate();
            //当天已排班人员
            List<Collector> avaCollectors = new ArrayList<>();
            Map<String, Collector> assignMap = new HashMap<>();
            //按照已排工作量排序
            collectors = collectors.stream().sorted(new Comparator<Collector>() {
                @Override
                public int compare(Collector o1, Collector o2) {
                    if (o1 == null && o2 == null) {
                        return 0;
                    }
                    if (o1 == null) {
                        return -1;
                    }
                    if (o2 == null) {
                        return 1;
                    }
                    if (o1.getWorkDaysTotal() > o2.getWorkDaysTotal()) {
                        return 1;
                    }
                    if (o1.getWorkDaysTotal() < o2.getWorkDaysTotal()) {
                        return -1;
                    }
                    if (o1.getWorkDays() > o2.getWorkDays()) {
                        return 1;
                    }
                    if (o2.getWorkDays() > o1.getWorkDays()) {
                        return -1;
                    }
                    return 0;
                }
            }).collect(Collectors.toList());

            //计算每组每天应排班人数 a组人数为g(a) a组应排班人数 countMap(a) =  g(a)*schedulePerCount/(g(a)+g(b))
            Map<String, Integer> countMap = new HashMap<>();
            for (Map.Entry<String, List<Collector>> entry : groups.entrySet()) {
                int groupSize = entry.getValue().size();
                int groupSchedulePerCount = new BigDecimal(groupSize).multiply(new BigDecimal(shift.getSourceCount())).divide(new BigDecimal(queueCount), 0, BigDecimal.ROUND_UP).intValue();
                // 每组应排班人数不超过该组人数
                if (groupSchedulePerCount > groupSize) {
                    groupSchedulePerCount = groupSize;
                }
                countMap.put(entry.getKey(), groupSchedulePerCount);
            }

            for (Collector collector : collectors) {
                if (avaCollectors.size() >= shift.getSourceCount()) {
                    break;
                }
                //应排班天数限制
                if (collector.getWorkDaysTotal() >= shouldWorkDays) {
                    collector.setRestDate(scheduleDate);
                    collector.setWorkDays(0);
                    collector.setRestDays(collector.getRestDays() + 1);
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.FREE);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + collector.getName() + "|" + ShiftStatus.FREE, collector);
                } else {
                    collector.setWorkDate(scheduleDate);
                    collector.setWorkDays(collector.getWorkDays() + 1);
                    collector.setRestDays(0);
                    collector.setWorkDaysTotal(collector.getWorkDaysTotal() + 1);
                    avaCollectors.add(collector);
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.WORK);
                    shiftAssignmentList.add(shiftAssignment);
                    countMap.put(collector.getGroup(), countMap.get(collector.getGroup()) - 1);
                }
            }

            //排到的，状态为工作
            for (Collector avaCollector : avaCollectors) {
                assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + avaCollector.getName() + "|" + ShiftStatus.WORK, avaCollector);
            }
            //未排到的，状态为休息
            List<Collector> repCollectors = collectors.stream().filter(a -> (!avaCollectors.contains(a))).collect(Collectors.toList());
            for (Collector freeCollector : repCollectors) {
                freeCollector.setRestDate(scheduleDate);
                freeCollector.setWorkDays(0);
                freeCollector.setRestDays(freeCollector.getRestDays() + 1);
                assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + freeCollector.getName() + "|" + ShiftStatus.FREE, freeCollector);
            }
            shift.setShiftAssignments(assignMap);
        }
    }


    /**
     * 随机排班
     *
     * @param shiftList 排班日期 - 列表
     * @param collectors          collectors
     * @param shiftList           shiftList
     * @param version             version
     * @param shiftAssignmentList shiftAssignmentList
     */
    private boolean newInitRandomShift(List<Shift> shiftList, List<Collector> collectors, List<ShiftAssignment> shiftAssignmentList, int version,  Map<String, List<Integer>> assignCollectorMap, List<Shift> allShift, Map<Integer, Pair<Integer, Integer>> scheduleCountMap) {
        //按组分类，获得每组的人员
        Map<String, List<Collector>> groups = collectors.stream().collect(Collectors.groupingBy(Collector::getGroup));
        int queueCount = collectors.size();
        if (queueCount < 1) {
            return true;
        }
        //应工作天数限制：应工作天数=ROUND_UP(当月实际人天/队列总人数)
        int actualManDaysPerMonth = shiftList.stream().map(Shift::getSourceCount).reduce(Integer::sum).orElse(0);
        int workingDaysLeft = new BigDecimal(actualManDaysPerMonth).divide(new BigDecimal(queueCount), 0, BigDecimal.ROUND_UP).intValue();
        Map<String, Integer> autoScheduling = configs.getAutoScheduling();
        Integer shouldFreeDays = autoScheduling.get(Constants.SHOULD_FREE_DAYS);
        Integer shouldWorkDays = autoScheduling.get(Constants.SHOULD_WORK_DAYS);

        boolean haveWeekendDaysTotal = true;
        //因为可能排班不成功的情况，会多跑几次
        if(version == 1){
            haveWeekendDaysTotal = false;
        } else if(version == 2){
            haveWeekendDaysTotal = false;
            shouldWorkDays++;
        }

        //给所有的员工添加默认值
        collectors.forEach(collector -> {
            collector.setWeekendDaysTotal(8);
            collector.setWorkingDaysLeft(workingDaysLeft);
            collector.setRestDays(0);
            collector.setWorkDays(0);
        });
        shiftList.forEach(shift -> {
            if (shift.getShiftAssignments() != null){
                shift.getShiftAssignments().clear();
            }
        });

        //记录各个组是否多分配工作人员
        Map<String, BigDecimal> addPersonMap = new HashMap<>();
        BigDecimal remainder = BigDecimal.valueOf(0.00);

        for (Shift shift : shiftList) {
            //获取这天的出勤率
            BigDecimal divide = BigDecimal.valueOf(shift.getSourceCount()).divide(BigDecimal.valueOf(queueCount), 3, RoundingMode.HALF_UP);
            shift.setAttendanceRate(divide.doubleValue());

            Date scheduleDate = shift.getScheduleDate();
            //当天已排班人员
            List<Collector> avaCollectors = new ArrayList<>();
            Map<String, Collector> assignMap = new HashMap<>();
            //按照已排工作量排序
            //优先级：根据本月还剩工作天数倒排序，根据经办连续休息天数倒排序，再根据经办连续排班天数正排序(如果当天是节假日，还要再根据本人本月周末总天数正排序);
            boolean finalHaveWeekendDaysTotal = haveWeekendDaysTotal;
            collectors = collectors.stream().sorted(new Comparator<Collector>() {
                @Override
                public int compare(Collector o1, Collector o2) {
                    if (o1 == null && o2 == null) {
                        return 0;
                    }
                    if (o1 == null) {
                        return -1;
                    }
                    if (o2 == null) {
                        return 1;
                    }
                    if (o1.getWorkingDaysLeft() < o2.getWorkingDaysLeft()) {
                        return 1;
                    }
                    if (o1.getWorkingDaysLeft() > o2.getWorkingDaysLeft()) {
                        return -1;
                    }
                    if (o1.getWorkDays() > o2.getWorkDays()) {
                        return 1;
                    }
                    if (o1.getWorkDays() < o2.getWorkDays()) {
                        return -1;
                    }
                    if(finalHaveWeekendDaysTotal){
                        if(o1.getWeekendDaysTotal() > o2.getWeekendDaysTotal()){
                            return 1;
                        }
                        if(o1.getWeekendDaysTotal() < o2.getWeekendDaysTotal()){
                            return -1;
                        }
                    }
                    return 0;
                }
            }).collect(Collectors.toList());

            //计算每组每天应排班人数
            //然后计算每组每天应排班人数：组人数*出勤率;
            //因为会存在小数数据，导致计算出来的总人数是大于实际出勤人数，
            //所以要对含小数数据的组进行人数上的向上或者向下取整，
            //使用map记录被向上取整的组的count+1，用于后续的组人数取整的时候的动态平衡;
            Double attendanceRate = shift.getAttendanceRate();
            Map<String, Integer> countMap = new HashMap<>();
            for (Map.Entry<String, List<Collector>> entry : groups.entrySet()) {
                int groupAllPersonSize = entry.getValue().size();
                String groupName = entry.getKey();
                BigDecimal todayNeedPeoples =  new BigDecimal(groupAllPersonSize).multiply(BigDecimal.valueOf(attendanceRate)).setScale(1, RoundingMode.HALF_UP);
                // 获取整数部分
                BigDecimal integerPart = todayNeedPeoples.divideAndRemainder(BigDecimal.ONE)[0];

                // 获取小数部分
                BigDecimal decimalPart = todayNeedPeoples.divideAndRemainder(BigDecimal.ONE)[1];
                countMap.put(groupName, integerPart.intValue());
                //先记录小数部分，用于后续的组人数取整的时候的动态平衡 要先记为负数
                // 变为负数
                BigDecimal negativeNumber = decimalPart.negate();
                BigDecimal oldValue = addPersonMap.get(groupName);
                if (oldValue == null) {
                    oldValue = BigDecimal.ZERO;
                }
                addPersonMap.put(groupName, oldValue.add(negativeNumber));
                // 小数部分累加
                remainder = remainder.add(decimalPart);
            }
            //需要判断每次小数部分累加是否超出1，超过了需要把人分下去
            if (remainder.compareTo(BigDecimal.ONE) >= 0) {
                BigDecimal integerPart = remainder.divideAndRemainder(BigDecimal.ONE)[0];
                for (int i = 0; i < integerPart.intValue(); i++) {
                    // 找出 value 最小的 entry
                    Map.Entry<String, BigDecimal> minEntry = addPersonMap.entrySet()
                            .stream()
                            .min(Comparator.comparing(Map.Entry::getValue))
                            .orElse(null);
                    if (minEntry != null) {
                        String groupName = minEntry.getKey();
                        BigDecimal addResult =  minEntry.getValue().add(BigDecimal.ONE);
                        addPersonMap.put(groupName, addResult);
                        countMap.put(groupName, countMap.get(groupName) + 1);
                    } else {
                        //本质上不可能为空，因为即使没小数，也是为0
                    }
                }
                remainder = remainder.subtract(integerPart);
            }
            //把当天每个人的结果放到map中，1代表工作，0代表休息
            for (Collector collector : collectors) {
                String key = collector.getGroup() + ":" + collector.getName();
                List<Integer> allDays = assignCollectorMap.get(key);
                if(CollectionUtil.isEmpty(allDays)){
                    allDays = new ArrayList<>();
                }
                //判断这个人所属的组当天是否已经排满
                Integer todayGroupNum = countMap.get(collector.getGroup());
                //应排班天数限制 让先排的人工作
                if((collector.getRestDays() == shouldFreeDays || collector.getWorkDays() < shouldWorkDays) && (todayGroupNum > 0)){
                    collector.setWorkDate(scheduleDate);
                    collector.setWorkDays(collector.getWorkDays() + 1);
                    collector.setRestDays(0);
                    collector.setWorkingDaysLeft(collector.getWorkingDaysLeft() - 1);
                    avaCollectors.add(collector);
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.WORK);
                    shiftAssignmentList.add(shiftAssignment);
                    countMap.put(collector.getGroup(), todayGroupNum - 1);
                    allDays.add(1);
                    assignCollectorMap.put(key, allDays);
                } else {
                    ShiftAssignment shiftAssignment = new ShiftAssignment(shift, collector);
                    shiftAssignment.setStatus(ShiftStatus.FREE);
                    assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + collector.getName() + "|" + ShiftStatus.FREE, collector);
                    allDays.add(0);
                    assignCollectorMap.put(key, allDays);
                    //判断当天是否是周末
                    if(finalHaveWeekendDaysTotal){
                        // 转换为 LocalDate
                        LocalDate localDate = scheduleDate.toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate();
                        boolean weekend = DateUtils.isWeekend(localDate);
                        if (weekend) {
                            collector.setWeekendDaysTotal(collector.getWeekendDaysTotal() - 1);
                        }
                    }
                }
            }
            //当天排班结束，查看人数是否全部排完，所以值都必须为0
            Collection<Integer> values = countMap.values();
            // 判断是否全部为 0
            boolean allZero = values.stream().allMatch(v -> v != null && v == 0);

            if (!allZero) {
                log.info("第{}天排班人数不足，排班顺序：{}", sdf.format(shift.getScheduleDate()), assignCollectorMap);
               //说明有没排完的情况
                return false;
            }

            //排到的，状态为工作
            for (Collector avaCollector : avaCollectors) {
                assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + avaCollector.getName() + "|" + ShiftStatus.WORK, avaCollector);
            }
            //未排到的，状态为休息
            List<Collector> repCollectors = collectors.stream().filter(a -> (!avaCollectors.contains(a))).collect(Collectors.toList());
            for (Collector freeCollector : repCollectors) {
                freeCollector.setRestDate(scheduleDate);
                freeCollector.setWorkDays(0);
                freeCollector.setRestDays(freeCollector.getRestDays() + 1);
                assignMap.put(sdf.format(shift.getScheduleDate()) + "|" + freeCollector.getName() + "|" + ShiftStatus.FREE, freeCollector);
            }
            shift.setShiftAssignments(assignMap);
        }
        //适应半月模式
        if(collectors.get(0).getHalfMonthWorkingDaysLeft() != null){
            //说明是半月模式的下半月
            collectors.forEach(collector -> {collector.setWorkingDaysLeft(collector.getHalfMonthWorkingDaysLeft() + collector.getWorkingDaysLeft());});
        }
        if (CollectionUtil.isEmpty(allShift)) {
            return replaceWorkday(collectors, assignCollectorMap, shiftList, shouldFreeDays, shouldWorkDays, scheduleCountMap);
        } else {
            return replaceWorkday(collectors, assignCollectorMap, allShift, shouldFreeDays, shouldWorkDays, scheduleCountMap);
        }
    }

    /**
     * 替换工作日
     * @param collectors                collectors
     * @param assignCollectorMap        assignCollectorMap
     * @param shiftList                shiftList
     * @param shouldFreeDays            shouldFreeDays
     * @param shouldWorkDays            shouldWorkDays
     * @param scheduleCountMap          scheduleCountMap
     * @return boolean
     */
    private boolean replaceWorkday(List<Collector> collectors, Map<String, List<Integer>> assignCollectorMap, List<Shift> shiftList, Integer shouldFreeDays, Integer shouldWorkDays, Map<Integer, Pair<Integer, Integer>> scheduleCountMap) {

        //最后判断所有经办工作日的差值是否大于1
        Collector maxCollector =  collectors.stream().max(Comparator.comparing(Collector::getWorkingDaysLeft)).get();
        Collector minCollector =  collectors.stream().min(Comparator.comparing(Collector::getWorkingDaysLeft)).get();
        Integer maxDay = maxCollector.getWorkingDaysLeft();
        Integer minDay = minCollector.getWorkingDaysLeft();
        if (maxDay - minDay > 1) {
            //差值有多少就循环多少次
            List<Pair<String, String>> placeResult = new ArrayList<>();
            //需要调整，把多的补给少的
            List<Collector> maxCollectors = collectors.stream().filter(a -> Objects.equals(a.getWorkingDaysLeft(), maxDay)).collect(Collectors.toList());
            List<Collector> minCollectors = collectors.stream().filter(a -> Objects.equals(a.getWorkingDaysLeft(), minDay)).collect(Collectors.toList());

            int size1 = maxCollectors.size();
            int size2 = minCollectors.size();
            int min = Math.min(size1, size2);
            //需要调整
            for (int s = 0; s < min; s++) {
                Collector minData = minCollectors.get(s);
                String maxPlace = null;
                String minPlace = null;
                //获取排序规则
                String minKey = minData.getGroup() + ":" + minData.getName();
                List<Integer> allDaysByMinKey = assignCollectorMap.get(minKey);
                // 尝试替换一个 1 为 0，并验证是否满足条件
                boolean replaced = false;
                for (int i = 0; i < allDaysByMinKey.size(); i++) {
                    if (allDaysByMinKey.get(i) == 1) {
                        // 替换当前 1 为 0
                        allDaysByMinKey.set(i, 0);
                        //判断当天值班人数比实际值班人数的差值不能大于1
                        int daysDifference = checkDaysDifference(scheduleCountMap, i);
                        if(Math.abs(daysDifference) < 2) {
                            // 检查替换后的列表是否满足条件
                            if (isValid(allDaysByMinKey, shouldFreeDays, shouldWorkDays)) {
                                replaced = true;
                                int day = i;
                                minPlace = minKey + ":" + day;
                                minData.setWorkingDaysLeft(minData.getWorkingDaysLeft() + 1);

                                // 更新排班结果
                                Pair<Integer, Integer> integerIntegerPair = scheduleCountMap.get(day);
                                Integer sourceData = integerIntegerPair.getKey();
                                Integer realData = integerIntegerPair.getValue();
                                //是把工作换成休息
                                int newRealData = realData - 1;
                                int resData = sourceData - newRealData;
                                //再判断数据是否满足条件
                                if(Math.abs(resData) < 2) {
                                    scheduleCountMap.put(day, Pair.of(sourceData, newRealData));
                                    break;
                                } else {
                                    // 不满足条件，恢复原值
                                    allDaysByMinKey.set(i, 1);
                                }
                            } else {
                                // 不满足条件，恢复原值
                                allDaysByMinKey.set(i, 1);
                            }
                        }
                    }
                }
                //如果没替换成功算失败，重新计算
                if (!replaced) {
                    log.warn("replaceWorkday: {}无法替换日期，当前排期顺序: {}", minKey, assignCollectorMap);
                    return false;
                }
                //替换成功之后，要让min的工作日+1
                boolean maxReplaced = false;
                for (Collector maxData : maxCollectors) {
                    String maxKey = maxData.getGroup() + ":" + maxData.getName();
                    List<Integer> allDaysByMaxKey =  assignCollectorMap.get(maxKey);
                    for (int j = 0; j < allDaysByMaxKey.size(); j++) {
                        if (allDaysByMaxKey.get(j) == 0) {
                            // 替换当前 0 为 1
                            allDaysByMaxKey.set(j, 1);

                            //判断当天值班人数比实际值班人数的差值不能大于1
                            int daysDifference = checkDaysDifference(scheduleCountMap, j);
                            if(Math.abs(daysDifference) < 2) {
                                // 检查替换后的列表是否满足条件
                                if (isValid(allDaysByMaxKey, shouldFreeDays, shouldWorkDays)) {
                                    maxReplaced = true;
                                    int day = j;
                                    maxPlace = maxKey + ":" + day;
                                    maxData.setWorkingDaysLeft(maxData.getWorkingDaysLeft() - 1);

                                    // 更新排班结果
                                    Pair<Integer, Integer> integerIntegerPair = scheduleCountMap.get(day);
                                    Integer sourceData = integerIntegerPair.getKey();
                                    Integer realData = integerIntegerPair.getValue();
                                    //是把工作换成休息
                                    int newRealData = realData + 1;
                                    int resData = sourceData - newRealData;
                                    //再判断数据是否满足条件
                                    if(Math.abs(resData) < 2) {
                                        scheduleCountMap.put(day, Pair.of(sourceData, newRealData));
                                        break;
                                    } else {
                                        // 不满足条件，恢复原值
                                        allDaysByMaxKey.set(j, 0);
                                    }
                                } else {
                                    // 不满足条件，恢复原值
                                    allDaysByMaxKey.set(j, 0);
                                }
                            }
                        }
                    }
                    //如果替换成功，跳过循环
                    if (maxReplaced) {
                        break;
                    }
                }
                //还有一种情况：就是找不到替换的min，这种直接返回错误
                if (!maxReplaced) {
                    return false;
                }
                //说明替换成功
                placeResult.add(new Pair<>(minPlace, maxPlace));
            }
            //走到这里说明全部替换成功
            for (Pair<String, String> pair : placeResult) {
                //key的结构是group:name:day - 1
                String maxKey = pair.getValue();
                String[] maxSplit = maxKey.split(":");
                String maxName = maxSplit[1];
                int maxDays = Integer.parseInt(maxSplit[2]);
                String minKey = pair.getKey();
                String[] minSplit = minKey.split(":");
                String minName = minSplit[1];
                int minDays = Integer.parseInt(minSplit[2]);
                //获取当月第一天
                Date scheduleDate = shiftList.get(0).getScheduleDate();
                Date minScheduleDate = DateUtils.getTimeAtAddAay(scheduleDate, minDays);
                String maxShiftKey = sdf.format(minScheduleDate) + "|" + minName + "|" + ShiftStatus.WORK;
                Shift maxShift = shiftList.stream().filter(a -> Objects.equals(sdf.format(a.getScheduleDate()), sdf.format(minScheduleDate))).findFirst().get();
                Map<String, Collector> maxShiftAssignments = maxShift.getShiftAssignments();
                Collector oldMaxCollector = maxShiftAssignments.get(maxShiftKey);
                maxShiftAssignments.remove(maxShiftKey);
                maxShiftAssignments.put(sdf.format(minScheduleDate) + "|" + minName + "|" + ShiftStatus.FREE, oldMaxCollector);
                //替换min的那天
                Date maxScheduleDate = DateUtils.getTimeAtAddAay(scheduleDate, maxDays);
                String minShiftKey = sdf.format(maxScheduleDate) + "|" + maxName + "|" + ShiftStatus.FREE;
                Shift minShift = shiftList.stream().filter(a -> Objects.equals(sdf.format(a.getScheduleDate()), sdf.format(maxScheduleDate))).findFirst().get();
                Map<String, Collector> minShiftAssignments = minShift.getShiftAssignments();
                Collector oldMinCollector = minShiftAssignments.get(minShiftKey);
                minShiftAssignments.remove(minShiftKey);
                minShiftAssignments.put(sdf.format(maxScheduleDate) + "|" + maxName + "|" + ShiftStatus.WORK, oldMinCollector);
            }
        } else {
            return true;
        }
        return replaceWorkday(collectors, assignCollectorMap, shiftList, shouldFreeDays, shouldWorkDays, scheduleCountMap);
    }

    /**
     * 判断是否满足条件
     *
     * @return boolean
     * @param shouldFreeDays     shouldFreeDays
     * @param list list
     * @param shouldWorkDays     shouldWorkDays
     */
    public static boolean isValid(List<Integer> list, Integer shouldFreeDays, Integer shouldWorkDays) {
        int countOne = 0;
        int countZero = 0;

        for (Integer val : list) {
            if (val == 1) {
                countOne++;
                countZero = 0;
                if (countOne > shouldWorkDays) return false;
            } else {
                countZero++;
                countOne = 0;
                if (countZero > shouldFreeDays) return false;
            }
        }
        return true;
    }

    /**
     * 检查两个日期之间的天数差是否小于2天
     * @param map map
     * @param day day
     * @return int
     */
    public static int checkDaysDifference(Map<Integer, Pair<Integer, Integer>> map, int day){
        Pair<Integer, Integer> integerIntegerPair = map.get(day);
        if(Objects.isNull(integerIntegerPair)){
            return 100;
        }
        int res = integerIntegerPair.getKey() - integerIntegerPair.getValue();
        return Math.abs(res);
    }

    /**
     * 构建当月排班人数
     * @param shiftList shiftList
     * @return Map<Integer, Pair<Integer, Integer>>
     */
    public Map<Integer, Pair<Integer, Integer>>  buildScheduleCountMap(List<Shift> shiftList){
        //把每日的需要配置多少人上班保存下来，用于排班切换
        //keys shiftList的index 就是当月日期 - 1 value是Pair<预设多少人上班，实际上班人数>
        Map<Integer, Pair<Integer, Integer>> scheduleCountMap = new HashMap<>();
        for (int i = 0; i < shiftList.size(); i++) {
            scheduleCountMap.put(i, Pair.of(shiftList.get(i).getSourceCount(), shiftList.get(i).getSourceCount()));
        }
        return scheduleCountMap;
    }
}
