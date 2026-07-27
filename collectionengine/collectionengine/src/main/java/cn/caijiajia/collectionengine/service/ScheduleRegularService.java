package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.ScheduleQueueBo;
import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.domain.collectionengine.*;
import cn.caijiajia.collectionengine.domain.datahub.*;
import cn.caijiajia.collectionengine.dto.OutSourceScheduleConfigDto;
import cn.caijiajia.collectionengine.dto.ScheduleExcelWriterModel;
import cn.caijiajia.collectionengine.dto.SchedulePlan;
import cn.caijiajia.collectionengine.dto.SchedulePlanDetail;
import cn.caijiajia.collectionengine.entity.*;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.enums.ScheduleConfigTypeEnum;
import cn.caijiajia.collectionengine.enums.ScheduleQueueDistributeTypeEnum;
import cn.caijiajia.collectionengine.listener.ImportListener;
import cn.caijiajia.collectionengine.mapper.collectionengine.*;
import cn.caijiajia.collectionengine.mapper.datahub.*;
import cn.caijiajia.collectionengine.solve.OptaServiceImpl;
import cn.caijiajia.collectionengine.solve.ScheduleTemplateSheetWriteHandler;
import cn.caijiajia.collectionengine.solve.ShiftInitHelper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.SneakyThrows;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.mockito.internal.util.collections.Sets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ScheduleRegularService {

    private final Logger logger = LoggerFactory.getLogger(ScheduleRegularService.class);

    @Resource
    public OutSourceScheduleConfigMapper outSourceScheduleConfigMapper;
    @Resource
    public OutSourceScheduleDetailMapper outSourceScheduleDetailMapper;

    @Resource
    public OutSourceAttendanceConfigMapper outSourceAttendanceConfigMapper;

    @Autowired
    private CollectionScheduleQueueMapper queueMapper;

    @Resource
    public CollectionDPreMonthMapper collectionDPreMonthMapper;
    @Resource
    public DbankDDateMapper dbankDDateMapper;
    @Resource
    public CollectionFFyPre202012Mapper collectionFFyPre202012Mapper;
    @Resource
    public CollectionFFyPreMapper collectionFFyPreMapper;
    @Autowired
    ShiftInitHelper shiftInitHelper;
    @Autowired
    OptaServiceImpl optaService;
    @Resource
    public OutSourceScheduleStaffDetailMapper outSourceScheduleStaffDetailMapper;

    @Resource
    public CollectionFSystemSchedulingAttendanceMapper collectionFSystemSchedulingAttendanceMapper;

    @Autowired
    private ScheduleImportService scheduleImportService;

    public static final String dateType = "yyyy-MM-dd";


    public int createScheduleRegular(OutSourceScheduleConfigDto configDto) throws Exception {
        if (Objects.isNull(configDto.getConfigType())) {
            configDto.setConfigType(ScheduleConfigTypeEnum.FIXED_ATTENDANCE.ordinal());
        }
        if (configDto.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_AMOUNT.ordinal())) {
            configDto.setRegularCode(null);
        }
        //判断排班计划是否存在，存在即判断要素是否更新
        OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
        outSourceScheduleConfigExample.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode()).andDeletedFlagEqualTo(0);
        List<OutSourceScheduleConfig> outSourceScheduleConfigs = outSourceScheduleConfigMapper.selectByExample(outSourceScheduleConfigExample);
        List<SchedulePlanDetail> schedulePlanDetailList = new ArrayList<>();
        List<OutSourceScheduleDetail> outSourceScheduleDetails = new ArrayList<>();
        if (outSourceScheduleConfigs != null && !outSourceScheduleConfigs.isEmpty()) {
            OutSourceScheduleConfig outSourceScheduleConfig = outSourceScheduleConfigs.get(0);
            //如果排班要素都相同，不更新排班任务
            if (checkFactorsChanged(outSourceScheduleConfig, configDto)) {
                //判断是否有生成排班明细
                OutSourceScheduleDetailExample example = new OutSourceScheduleDetailExample();
                example.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode()).andDeletedFlagEqualTo(0);
                outSourceScheduleDetails = outSourceScheduleDetailMapper.selectByExample(example);

                if (outSourceScheduleDetails == null) {
                    if (configDto.getSchedulePlan() != null && configDto.getSchedulePlan().getSchedulePlanDetailList() != null
                            && !configDto.getSchedulePlan().getSchedulePlanDetailList().isEmpty()) {
                        //页面通过点击生成排班明细，则插入数据
                        schedulePlanDetailList = configDto.getSchedulePlan().getSchedulePlanDetailList();
                    } else {
                        //没有排班明细，则需重新生成排班明细
                        OutSourceScheduleConfigDto outSourceScheduleConfigDto = attendanceCalculate(configDto);
                        schedulePlanDetailList = outSourceScheduleConfigDto.getSchedulePlan().getSchedulePlanDetailList();
                    }
                } else {
                    //有排班明细，则删除现有表排班明细，
                    if (configDto.getSchedulePlan() != null
                            && configDto.getSchedulePlan().getSchedulePlanDetailList() != null
                            && !configDto.getSchedulePlan().getSchedulePlanDetailList().isEmpty()) {
                        OutSourceScheduleDetailExample example2 = new OutSourceScheduleDetailExample();
                        example2.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode());
                        outSourceScheduleDetailMapper.deleteByExample(example2);
                        //插入前端带来的排班明细
                        schedulePlanDetailList = configDto.getSchedulePlan().getSchedulePlanDetailList();
                    } else {
                        //重新生成排班明细
                        OutSourceScheduleConfigDto outSourceScheduleConfigDto = attendanceCalculate(configDto);
                        schedulePlanDetailList = outSourceScheduleConfigDto.getSchedulePlan().getSchedulePlanDetailList();
                    }
                }

            } else {
                //排班要素变动，重新计算排班明细
                if (configDto.getSchedulePlan() != null && configDto.getSchedulePlan().getSchedulePlanDetailList() != null
                        && !configDto.getSchedulePlan().getSchedulePlanDetailList().isEmpty()) {
                    //页面通过点击生成排班明细，则插入数据
                    schedulePlanDetailList = configDto.getSchedulePlan().getSchedulePlanDetailList();
                } else {
                    //没有排班明细，则需重新生成排班明细
                    OutSourceScheduleConfigDto outSourceScheduleConfigDto = attendanceCalculate(configDto);
                    schedulePlanDetailList = outSourceScheduleConfigDto.getSchedulePlan().getSchedulePlanDetailList();
                }
                OutSourceScheduleDetailExample example2 = new OutSourceScheduleDetailExample();
                example2.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode());
                outSourceScheduleDetailMapper.deleteByExample(example2);
            }
            createScheduleDetail(schedulePlanDetailList, outSourceScheduleDetails, configDto);
            if (!outSourceScheduleConfig.getScheduleName().equals(configDto.getScheduleName())) {
                //单改名字，更新名字
                OutSourceScheduleConfig record = new OutSourceScheduleConfig();
                record.setScheduleName(configDto.getScheduleName());
                OutSourceScheduleConfigExample example1 = new OutSourceScheduleConfigExample();
                example1.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode()).andDeletedFlagEqualTo(0);
                outSourceScheduleConfigMapper.updateByExample(record, example1);
            }
            return 0;
        } else {

            //排班计划插入
            OutSourceScheduleConfig outSourceScheduleConfig = OutSourceScheduleConfig.builder().scheduleName(configDto.getScheduleName())
                    .scheduleCode(configDto.getScheduleCode()).scheduleMonths(configDto.getScheduleMonths()).scheduleYear(configDto.getScheduleYear())
                    .regularCode(configDto.getRegularCode()).overdueStage(configDto.getOverdueStage()).daysRange(configDto.getDaysRange())
                    .collectionType(configDto.getCollectionType()).scheduleQueue(configDto.getScheduleQueue()).createdBy(ParameterThreadLocal.getName())
                    .status("SAVED").deletedFlag(0).createdAt(new Date()).updatedAt(new Date()).configType(configDto.getConfigType()).build();
            //排班明细插入,前提是保存前点击计算排班
            if (configDto.getSchedulePlan() != null && configDto.getSchedulePlan().getSchedulePlanDetailList() != null
                    && !configDto.getSchedulePlan().getSchedulePlanDetailList().isEmpty()) {
                SchedulePlan schedulePlan = configDto.getSchedulePlan();
                schedulePlanDetailList = schedulePlan.getSchedulePlanDetailList();
            } else {//保存前未点击排班，则排班明细在保存时计算
                OutSourceScheduleConfigDto outSourceScheduleConfigDto = attendanceCalculate(configDto);
                schedulePlanDetailList = outSourceScheduleConfigDto.getSchedulePlan().getSchedulePlanDetailList();
            }
            createScheduleDetail(schedulePlanDetailList, outSourceScheduleDetails, configDto);
            return outSourceScheduleConfigMapper.insert(outSourceScheduleConfig);
        }
    }

    public int updateScheduleRegular(OutSourceScheduleConfigDto configDto) throws Exception {
        if (Objects.isNull(configDto.getConfigType())) {
            configDto.setConfigType(ScheduleConfigTypeEnum.FIXED_ATTENDANCE.ordinal());
        }
        if (configDto.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_AMOUNT.ordinal())) {
            configDto.setRegularCode(null);
        }
        //排班计划更新
        OutSourceScheduleConfig outSourceScheduleConfig = OutSourceScheduleConfig.builder().scheduleName(configDto.getScheduleName())
                .scheduleCode(configDto.getScheduleCode()).build();
        if ("0".equals(configDto.getIsUpdate())) {
            outSourceScheduleConfig.setDeletedFlag(1);
            OutSourceScheduleDetailExample example = new OutSourceScheduleDetailExample();
            example.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode());
            OutSourceScheduleDetail outSourceScheduleDetail = new OutSourceScheduleDetail();
            outSourceScheduleDetail.setScheduleCode(configDto.getScheduleCode());
            outSourceScheduleDetail.setDeletedFlag(1);
            outSourceScheduleDetailMapper.updateByExampleSelective(outSourceScheduleDetail, example);

        } else {
            if (configDto.getSchedulePlan() != null
                    && configDto.getSchedulePlan().getSchedulePlanDetailList() != null
                    && !configDto.getSchedulePlan().getSchedulePlanDetailList().isEmpty()) {
                BeanUtils.copyProperties(outSourceScheduleConfig, configDto);
                OutSourceScheduleDetailExample example2 = new OutSourceScheduleDetailExample();
                example2.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode());
                outSourceScheduleDetailMapper.deleteByExample(example2);
                List<SchedulePlanDetail> schedulePlanDetailList = configDto.getSchedulePlan().getSchedulePlanDetailList();
                List<OutSourceScheduleDetail> outSourceScheduleDetails = new ArrayList<>();
                createScheduleDetail(schedulePlanDetailList, outSourceScheduleDetails, configDto);
            }

            if (configDto.getStatus().equals("DONE")) {
                outSourceScheduleConfig.setStatus("DONE");
            } else {
                outSourceScheduleConfig.setStatus("SAVED");
            }

        }
        OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
        outSourceScheduleConfigExample.createCriteria().andScheduleCodeEqualTo(configDto.getScheduleCode());
        return outSourceScheduleConfigMapper.updateByExampleSelective(outSourceScheduleConfig, outSourceScheduleConfigExample);
    }

    public JSONObject queryScheduleRegular(OutSourceScheduleConfigDto configDto) throws Exception {
        long start = System.currentTimeMillis();
        JSONObject result = new JSONObject();
        result.put("pages", configDto.getPages());
        result.put("pageNo", configDto.getPageNo());

        Map<String, Object> param = new HashMap<>();
        param.put("scheduleName", configDto.getScheduleName());
        param.put("scheduleCode", configDto.getScheduleCode());
        param.put("scheduleYear", configDto.getScheduleYear());
        if (configDto.getScheduleMonths() != null) {
            List<String> months = Arrays.asList(configDto.getScheduleMonths().split("[,]"));
            param.put("months", months);
        }
        if (configDto.getScheduleQueue() != null) {
            List<String> queues = Arrays.asList(configDto.getScheduleQueue().split("[,]"));
            param.put("queues", queues);
        }
        param.put("status", configDto.getStatus());
        param.put("startTime", configDto.getStartTime());
        param.put("endTime", configDto.getEndTime());

        //关联查出排班明细
        PageHelper.startPage(configDto.getPageNo(), configDto.getPages());
        List<OutSourceScheduleConfig> outSourceScheduleConfigs = outSourceScheduleConfigMapper.selectScheduleDtoByMap(param);

        List<OutSourceScheduleConfigDto> configList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        for (OutSourceScheduleConfig outSourceScheduleConfig : outSourceScheduleConfigs) {
            OutSourceScheduleConfigDto outSourceScheduleConfigDto = new OutSourceScheduleConfigDto();
            BeanUtils.copyProperties(outSourceScheduleConfigDto, outSourceScheduleConfig);
            outSourceScheduleConfigDto.setCreateTime(sdf.format(outSourceScheduleConfig.getCreatedAt()));
            outSourceScheduleConfigDto.setUpdateTime(sdf.format(outSourceScheduleConfig.getUpdatedAt()));
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("scheduleCode", outSourceScheduleConfig.getScheduleCode());
            List<SchedulePlanDetail> outSourceScheduleDetails = outSourceScheduleDetailMapper.selectDetailByExample(paramMap);
            List<OutSourceAttendanceConfig> outSourceAttendanceConfigs = new ArrayList<>();
            if (Objects.nonNull(outSourceScheduleConfig.getRegularCode())) {
                OutSourceAttendanceConfigExample attendanceConfigExample = new OutSourceAttendanceConfigExample();
                attendanceConfigExample.createCriteria().andRegularCodeEqualTo(outSourceScheduleConfig.getRegularCode());
                outSourceAttendanceConfigs = outSourceAttendanceConfigMapper.selectByExample(attendanceConfigExample);

            }
            if (CollectionUtils.isNotEmpty(outSourceAttendanceConfigs)) {
                outSourceScheduleConfigDto.setRegularName(outSourceAttendanceConfigs.get(0).getRegularName());
            }

            //获取选定日期月份天数及工作日
            Map<String, Integer> params = new HashMap<>();
            params.put("yer", Integer.valueOf(outSourceScheduleConfig.getScheduleYear()));
            params.put("mth", Integer.valueOf(outSourceScheduleConfig.getScheduleMonths()));
            List<DbankDDate> dbankDCalendars = dbankDDateMapper.queryWorkDays(params);
            Calendar c = Calendar.getInstance();
            c.set(Calendar.YEAR, Integer.valueOf(outSourceScheduleConfig.getScheduleYear()).intValue());
            c.set(Calendar.MONTH, Integer.valueOf(outSourceScheduleConfig.getScheduleMonths()).intValue() - 1);
            BigDecimal bd = new BigDecimal(dbankDCalendars.size());
            int monthDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            BigDecimal monthbd = new BigDecimal(monthDay);
            //查询队列人数
            String scheduleQueue = outSourceScheduleConfig.getScheduleQueue();
            List<String> queueNameList = Stream.of(scheduleQueue.split(",")).collect(Collectors.toList());
            CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
            queueExample.createCriteria().andQueueNameIn(queueNameList).andIsDeletedEqualTo(Boolean.FALSE);
            List<CollectionScheduleQueue> queueList = queueMapper.selectByExample(queueExample);
            /*List<Map<String, String>> collectorInfo = tCollectionQueueMapper.queryCollectorInfo(tCollectionQueues.stream().map(a -> a.getId().toString()).collect(Collectors.toList()));
            ArrayList<Map<String, String>> userList = collectorInfo.stream().collect(
                    Collectors.collectingAndThen(Collectors.toCollection(
                            () -> new TreeSet<>(Comparator.comparing(m -> m.get("name")))), ArrayList::new));*/
            int queueTotalCount = queueList.stream().map(CollectionScheduleQueue::getQueueNum).reduce(Integer::sum).orElse(0);
            int actualPerMonth = 0;
            int estimatePerMonth = 0;
            if (CollectionUtils.isNotEmpty(outSourceScheduleDetails)) {
                for (SchedulePlanDetail item : outSourceScheduleDetails) {
                    if (Objects.nonNull(item.getSchedulePerCount())) {
                        actualPerMonth = actualPerMonth + item.getSchedulePerCount();
                    }
                    if (Objects.nonNull(item.getPreScheduleCount())) {
                        estimatePerMonth = estimatePerMonth + item.getPreScheduleCount();
                    }
                }
            }

            SchedulePlan plan = new SchedulePlan();
            plan.setSchedulePlanDetailList(outSourceScheduleDetails);
            plan.setScheduleQueue(outSourceScheduleConfig.getScheduleQueue());
            plan.setQueueTotalCount(queueTotalCount);
            plan.setActualPerMonth(actualPerMonth);
            plan.setEstimatePerMonth(estimatePerMonth);
            //常规出勤率
            BigDecimal queueTotalCountbd = new BigDecimal(queueTotalCount);
            BigDecimal actualPerMonthbd =  new BigDecimal(actualPerMonth);
            if(queueTotalCountbd.intValue()!=0 && monthbd.intValue()!=0){
                double regularRate = actualPerMonthbd.divide(queueTotalCountbd.multiply(monthbd), 3, BigDecimal.ROUND_HALF_UP).doubleValue();
                plan.setNormalRate(regularRate);
            }
            outSourceScheduleConfigDto.setSchedulePlan(plan);
            outSourceScheduleConfigDto.setOperator(outSourceScheduleConfig.getCreatedBy());
            configList.add(outSourceScheduleConfigDto);
        }
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(configList));
        result.put("ScheduleList", array);
        PageInfo<OutSourceScheduleConfig> pageInfo = new PageInfo<>(outSourceScheduleConfigs);
        result.put("totalPageSizes", outSourceScheduleConfigs != null ? pageInfo.getTotal() : 0);
        long end = System.currentTimeMillis();
        logger.info("排班任务查询耗时{}", end - start);
        return result;

    }

    public String overview(String scheduleCode) throws Exception {
        String[] split = scheduleCode.split(",");
        List<String> scheduleCodeList = new ArrayList<>();
        for (int i = 0; i < split.length; i++) {
            scheduleCodeList.add(split[i]);
        }
        OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
        outSourceScheduleConfigExample.createCriteria().andDeletedFlagEqualTo(0).andScheduleCodeIn(scheduleCodeList);
        outSourceScheduleConfigExample.setOrderByClause("schedule_code ASC");
        List<OutSourceScheduleConfig> outSourceScheduleConfigList = outSourceScheduleConfigMapper.selectByExample(outSourceScheduleConfigExample);
        String scheduleMonths = outSourceScheduleConfigList.get(0).getScheduleMonths();
        String scheduleYear = outSourceScheduleConfigList.get(0).getScheduleYear();
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(sdf.parse(sdf.format(date)));
        calendar.set(Calendar.MONTH, Integer.valueOf(scheduleMonths).intValue() - 1);
        calendar.set(Calendar.YEAR, Integer.valueOf(scheduleYear).intValue());
        Date targetDate = calendar.getTime();
        Date monthStart = DateUtils.getMonthStart(targetDate);
        Date monthEnd = DateUtils.getMonthEnd(targetDate);
        StringBuilder sb = new StringBuilder();
        //标题
        sb.append("日期").append(",").append("队列").append("\n");
        sb.append(outSourceScheduleConfigList.get(0).getScheduleYear());
        for (OutSourceScheduleConfig OutSourceScheduleConfig : outSourceScheduleConfigList) {
            if (OutSourceScheduleConfig.getScheduleQueue().contains(",")) {
                String replaceQueue = OutSourceScheduleConfig.getScheduleQueue().replace(",", "/");
                sb.append(",").append(replaceQueue);
            } else {
                sb.append(",").append(OutSourceScheduleConfig.getScheduleQueue());
            }
        }
        sb.append("\n");
        //内容
        List<Map<String, Double>> queueList = new ArrayList<>();
        List<String> codeList = outSourceScheduleConfigList.stream().map(OutSourceScheduleConfig::getScheduleCode).collect(Collectors.toList());
        Map<Date, String> dateMap = new HashMap<>();
        OutSourceScheduleDetailExample detailExample = new OutSourceScheduleDetailExample();
        detailExample.createCriteria().andDeletedFlagEqualTo(0).andScheduleCodeIn(codeList);
        detailExample.setOrderByClause("schedule_code ASC ");
        List<OutSourceScheduleDetail> outSourceScheduleDetails = outSourceScheduleDetailMapper.selectByExample(detailExample);
        while (monthStart.getTime() <= monthEnd.getTime()) {
            //根据查询到的数据匹配每日每队列的出勤率
            Date finalMonthStart = monthStart;
            List<OutSourceScheduleDetail> sourceScheduleDetails = outSourceScheduleDetails.stream().filter(a -> a.getScheduleDate().equals(sdf.format(finalMonthStart))).collect(Collectors.toList());
            for (OutSourceScheduleDetail sourceScheduleDetail : sourceScheduleDetails) {
                Calendar c = Calendar.getInstance();
                c.setTime(monthStart);
                int day = c.get(Calendar.DAY_OF_MONTH);
                //指定日期
                if (dateMap.get(monthStart) == null) {
                    sb.append(sdf.format(monthStart)).append(",");
                    dateMap.put(monthStart, "1");
                }
                Double attendanceRate = sourceScheduleDetail.getAttendanceRate();
                double ratePercent = new BigDecimal(String.valueOf(attendanceRate)).multiply(new BigDecimal(100)).setScale(1, BigDecimal.ROUND_HALF_UP).doubleValue();
                sb.append(ratePercent).append("%");
                sb.append(",");
                Map<String, Double> averageRate = new HashMap<>();
                if (sourceScheduleDetail.getAttendanceRate() != null) {
                    averageRate.put(sourceScheduleDetail.getScheduleCode(), sourceScheduleDetail.getAttendanceRate());
                    queueList.add(averageRate);
                }
            }
            sb.append("\n");
            monthStart = DateUtils.getNext(monthStart);

        }
        //平均出勤率计算
        sb.append("平均出勤率");
        //计算当月天数
        int daysByYearMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (OutSourceScheduleConfig OutSourceScheduleConfig : outSourceScheduleConfigList) {
            List<Double> collect = queueList.stream().filter(a -> a.get(OutSourceScheduleConfig.getScheduleCode()) != null)
                    .map(a -> a.get(OutSourceScheduleConfig.getScheduleCode())).collect(Collectors.toList());
            double sumRate = collect.stream().mapToDouble(Double::doubleValue).sum();
            BigDecimal sumRateBd = BigDecimal.valueOf(sumRate);
            BigDecimal daysBd = BigDecimal.valueOf(daysByYearMonth);
            double avgRate = sumRateBd.multiply(new BigDecimal(100)).divide(daysBd, 1, BigDecimal.ROUND_HALF_UP).doubleValue();
            sb.append(",").append(avgRate).append("%");

        }
        sb.append("\n");
        return sb.toString();

    }

    public CollectionFSystemSchedulingAttendance queryPreScheduleCount(String scheduleDate, String scheduleQueue, String overdueStage, String daysRange, String collectionType) {
        CollectionFSystemSchedulingAttendanceExample example = new CollectionFSystemSchedulingAttendanceExample();
        example.createCriteria().andSchDayEqualTo(scheduleDate).andQueNamEqualTo(scheduleQueue)
                .andOvdSttEqualTo(overdueStage).andOvdDayEqualTo(daysRange).andColTypEqualTo(collectionType);
        List<CollectionFSystemSchedulingAttendance> attendances = collectionFSystemSchedulingAttendanceMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(attendances) ? attendances.get(0) : null;
    }

    public OutSourceScheduleConfigDto attendanceCalculate(OutSourceScheduleConfigDto configDto) {
        if (Objects.isNull(configDto.getConfigType())) {
            configDto.setConfigType(ScheduleConfigTypeEnum.FIXED_ATTENDANCE.ordinal());
        }
        if (configDto.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_AMOUNT.ordinal())) {
            configDto.setRegularCode(null);
        }
        //计算所选队列对应的队列总人数
        String scheduleQueue = configDto.getScheduleQueue();
        List<String> queueNameList = Stream.of(scheduleQueue.split(",")).collect(Collectors.toList());
        CollectionScheduleQueueExample queueExample = new CollectionScheduleQueueExample();
        queueExample.createCriteria().andQueueNameIn(queueNameList).andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = queueMapper.selectByExample(queueExample);
        int queueTotalCount = queueList.stream().map(CollectionScheduleQueue::getQueueNum).reduce(Integer::sum).orElse(0);
        //获取选定日期月份天数及工作日
        Map<String, Integer> params = new HashMap<>();
        params.put("yer", Integer.valueOf(configDto.getScheduleYear()));
        params.put("mth", Integer.valueOf(configDto.getScheduleMonths()));
        List<DbankDDate> dbankDCalendars = dbankDDateMapper.queryWorkDays(params);
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, Integer.valueOf(configDto.getScheduleYear()).intValue());
        c.set(Calendar.MONTH, Integer.valueOf(configDto.getScheduleMonths()).intValue() - 1);
        BigDecimal bd = new BigDecimal(dbankDCalendars.size());
        int monthDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        BigDecimal monthbd = new BigDecimal(monthDay);
        //当月实际人天
        int actualPerMonth = dbankDCalendars.size() * queueTotalCount;
        //查询固定出勤率配置
        List<OutSourceAttendanceConfig> configList = new ArrayList<>();
        if (Objects.nonNull(configDto.getRegularCode())) {
            OutSourceAttendanceConfigExample example = new OutSourceAttendanceConfigExample();
            example.createCriteria().andRegularCodeEqualTo(configDto.getRegularCode());
            configList = outSourceAttendanceConfigMapper.selectByExample(example);
        }
        //遍历list，对出勤率配置做分类
        Map<String, Double> weekRate = new HashMap<>();
        Map<String, Double> beginRate = new HashMap<>();
        Map<String, Double> salaryRate = new HashMap<>();
        Map<String, Double> otherRate = new HashMap<>();
        for (OutSourceAttendanceConfig outSourceAttendanceConfig : configList) {
            if ("WEEKEND".equals(outSourceAttendanceConfig.getRegularType())) {
                weekRate.put("WEEKEND", outSourceAttendanceConfig.getRegularRate());
            }
            if ("SALARY".equals(outSourceAttendanceConfig.getRegularType())) {
                salaryRate.put(outSourceAttendanceConfig.getRegularDate(), outSourceAttendanceConfig.getRegularRate());
            }
            if ("OTHER".equals(outSourceAttendanceConfig.getRegularType())) {
                otherRate.put(outSourceAttendanceConfig.getRegularDate(), outSourceAttendanceConfig.getRegularRate());
            }
            if ("BEGIN".equals(outSourceAttendanceConfig.getRegularType())) {
                beginRate.put(outSourceAttendanceConfig.getRegularDate(), outSourceAttendanceConfig.getRegularRate());
            }
        }
        BigDecimal bdTotalCount = new BigDecimal(queueTotalCount);
        List<String> attendanceDates = configList.stream().map(a -> a.getRegularDate()).collect(Collectors.toList());
        //如果没有相应的配置
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.MONTH, Integer.valueOf(configDto.getScheduleMonths()).intValue() - 1);
        calendar.set(Calendar.YEAR, Integer.valueOf(configDto.getScheduleYear()).intValue());
        calendar.set(Calendar.DATE,1);
        Date targetDate = calendar.getTime();
        Date monthStart = DateUtils.getMonthStart(targetDate);
        Date monthEnd = DateUtils.getMonthEnd(targetDate);
        List<SchedulePlanDetail> list = new ArrayList();
        Calendar calendar1 = Calendar.getInstance();
        int actualPerMonthRemain = actualPerMonth;//z
        //未在固定出勤率预估案件总量
        int unHitCaseCount = 0;//y
        List<SchedulePlanDetail> unHitList = new ArrayList();
        while (monthStart.getTime() <= monthEnd.getTime()) {
            String format = sdf.format(monthStart);
            calendar1.setTime(monthStart);
            int dayOfMonth = calendar1.get(Calendar.DAY_OF_MONTH);
            int dayOfWeek = calendar1.get(Calendar.DAY_OF_WEEK);
            SchedulePlanDetail schedulePlanDetail = new SchedulePlanDetail();
            schedulePlanDetail.setScheduleDate(format);
            //按照阶段、类型、天数范围查询当天预估案件记录
            CollectionFFyPreExample fFyPreExample = new CollectionFFyPreExample();
            fFyPreExample.createCriteria().andLst01EqualTo(configDto.getDaysRange()).andLst02EqualTo(configDto.getCollectionType())
                    .andLst03EqualTo(configDto.getOverdueStage()).andDteEqualTo(monthStart);
            List<CollectionFFyPre> collectionFFyPres = collectionFFyPreMapper.selectByExample(fFyPreExample);
            if (!attendanceDates.contains(String.valueOf(dayOfMonth)) && !Arrays.asList(7, 1).contains(dayOfWeek)) {
                if (collectionFFyPres != null && !collectionFFyPres.isEmpty()) {
                    //如不是固定出勤和周末
                    unHitCaseCount = unHitCaseCount + collectionFFyPres.get(0).getPreCnt();
                    schedulePlanDetail.setEstimateCaseCount(collectionFFyPres.get(0).getPreCnt());

                } else {
                    schedulePlanDetail.setEstimateCaseCount(0);
                }
                unHitList.add(schedulePlanDetail);
                monthStart = DateUtils.getNext(monthStart);
                continue;
            }
            Double shouldRate = 0.0d;

            //周末出勤率
            if (Arrays.asList(7, 1).contains(dayOfWeek)) {
                shouldRate = weekRate.get("WEEKEND");
            }
            //其他固定日
            if (otherRate.get(String.valueOf(dayOfMonth)) != null) {
                shouldRate = otherRate.get(String.valueOf(dayOfMonth));
            }
            if (salaryRate.get(String.valueOf(dayOfMonth)) != null) {
                shouldRate = salaryRate.get(String.valueOf(dayOfMonth));
            }
            if (beginRate.get(String.valueOf(dayOfMonth)) != null) {
                shouldRate = beginRate.get(String.valueOf(dayOfMonth));
            }
            if (shouldRate == null) {
                if (collectionFFyPres != null && !collectionFFyPres.isEmpty()) {
                    //如不是固定出勤和周末
                    unHitCaseCount = unHitCaseCount + collectionFFyPres.get(0).getPreCnt();
                    schedulePlanDetail.setEstimateCaseCount(collectionFFyPres.get(0).getPreCnt());

                } else {
                    schedulePlanDetail.setEstimateCaseCount(0);
                }
                unHitList.add(schedulePlanDetail);
                monthStart = DateUtils.getNext(monthStart);
                continue;
            }
            schedulePlanDetail.setAttendanceRate(shouldRate);
            BigDecimal bdRate = BigDecimal.valueOf(shouldRate);

            int scheduleCount = bdTotalCount.multiply(bdRate).setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
            schedulePlanDetail.setSchedulePerCount(scheduleCount);
            actualPerMonthRemain = actualPerMonthRemain - scheduleCount;

            if (collectionFFyPres != null && !collectionFFyPres.isEmpty()) {
                BigDecimal bdCaseCount = new BigDecimal(collectionFFyPres.get(0).getPreCnt());
                if (bdTotalCount.intValue() > 0 && scheduleCount > 0) {
                    int perCapacity = bdCaseCount.divide(new BigDecimal(scheduleCount), 0, BigDecimal.ROUND_HALF_UP).intValue();
                    schedulePlanDetail.setEstimatePerCapacity(perCapacity);
                } else {
                    schedulePlanDetail.setEstimatePerCapacity(0);
                }

                schedulePlanDetail.setEstimateCaseCount(collectionFFyPres.get(0).getPreCnt());
            } else if (collectionFFyPres == null) {
                //当天无该类预估案件,按照固定出勤率排人力
                schedulePlanDetail.setEstimateCaseCount(0);
                schedulePlanDetail.setEstimatePerCapacity(0);
            }
            monthStart = DateUtils.getNext(monthStart);
            list.add(schedulePlanDetail);

        }
        //对未在固定出勤率的日期进行处理
        if (!unHitList.isEmpty()) {
            for (SchedulePlanDetail schedulePlanDetail : unHitList) {
                BigDecimal z = new BigDecimal(actualPerMonthRemain);
                BigDecimal y = new BigDecimal(unHitCaseCount);
                BigDecimal x = new BigDecimal(schedulePlanDetail.getEstimateCaseCount());
                if (y.intValue() > 0) {
                    BigDecimal perCountbd = z.multiply(x).divide(y, 0, BigDecimal.ROUND_HALF_UP);
                    double attendanceRate = perCountbd.divide(bdTotalCount, 3, BigDecimal.ROUND_HALF_UP).doubleValue();
                    schedulePlanDetail.setSchedulePerCount(perCountbd.intValue());
                    schedulePlanDetail.setAttendanceRate(attendanceRate);
                    if (attendanceRate > 1) {
                        schedulePlanDetail.setAttendanceRate(1.0d);
                        schedulePlanDetail.setSchedulePerCount(queueTotalCount);
                    }
                } else {
                    schedulePlanDetail.setSchedulePerCount(0);
                    schedulePlanDetail.setAttendanceRate(0.0);
                }
                if (schedulePlanDetail.getSchedulePerCount() > 0) {
                    schedulePlanDetail.setEstimatePerCapacity(x.divide(new BigDecimal(schedulePlanDetail.getSchedulePerCount()), 0, BigDecimal.ROUND_HALF_UP).intValue());
                } else {
                    schedulePlanDetail.setEstimatePerCapacity(0);
                }
                list.add(schedulePlanDetail);
            }
        }
        //对固定人数和固定排班率分别特殊处理
        updateSchedulePlanDetail(configDto, list,queueTotalCount);
        //人数汇总
        actualPerMonth = 0;
        int estimatePerMonth = 0;
        if (CollectionUtils.isNotEmpty(list)) {
            for (SchedulePlanDetail item : list) {
                if (Objects.nonNull(item.getSchedulePerCount())) {
                    actualPerMonth = actualPerMonth + item.getSchedulePerCount();
                }
                if (Objects.nonNull(item.getPreScheduleCount())) {
                    estimatePerMonth = estimatePerMonth + item.getPreScheduleCount();
                }
            }
        }

        SchedulePlan schedulePlan = new SchedulePlan();
        schedulePlan.setQueueTotalCount(queueTotalCount);
        schedulePlan.setActualPerMonth(actualPerMonth);
        schedulePlan.setEstimatePerMonth(estimatePerMonth);

        BigDecimal queueTotalCountbd = new BigDecimal(queueTotalCount);
        BigDecimal actualPerMonthbd =  new BigDecimal(actualPerMonth);
        if(queueTotalCountbd.intValue()!=0 && bd.intValue()!=0) {
            double regularRate = actualPerMonthbd.divide(queueTotalCountbd.multiply(monthbd), 3, BigDecimal.ROUND_HALF_UP).doubleValue();
            schedulePlan.setNormalRate(regularRate);
        }

        schedulePlan.setSchedulePlanDetailList(list);

        configDto.setSchedulePlan(schedulePlan);
        configDto.setActualPerMonth(actualPerMonth);

        return configDto;
    }

    //REQ-14944增加预估排班人数，实际排班人数与预估人数相同
    public void updateSchedulePlanDetail(OutSourceScheduleConfigDto configDto, List<SchedulePlanDetail> list, int queueTotalCount) {
        if (Objects.nonNull(configDto) && CollectionUtils.isNotEmpty(list)) {
            // 对固定人数和固定排班率分别特殊处理
            for (SchedulePlanDetail item : list) {
                if (configDto.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_ATTENDANCE.ordinal())) {
                    item.setPreScheduleCount(item.getSchedulePerCount());
                }
                if (configDto.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_AMOUNT.ordinal())) {
                    CollectionFSystemSchedulingAttendance collectionFSystemSchedulingAttendance = queryPreScheduleCount(item.getScheduleDate(), configDto.getScheduleQueue(), configDto.getOverdueStage(), configDto.getDaysRange(), configDto.getCollectionType());
                    if(Objects.nonNull(collectionFSystemSchedulingAttendance)){
                        int preCaseCount = Objects.nonNull(collectionFSystemSchedulingAttendance.getPreCnt()) ? collectionFSystemSchedulingAttendance.getPreCnt().intValue() : 0;
                        int preScheduleCount = Objects.nonNull(collectionFSystemSchedulingAttendance.getUsrNum()) ? collectionFSystemSchedulingAttendance.getUsrNum().intValue() : 0;
                        item.setPreScheduleCount(preScheduleCount);
                        item.setSchedulePerCount(preScheduleCount);
                        item.setEstimateCaseCount(preCaseCount);
                        BigDecimal preScheduleCountbd = new BigDecimal(preScheduleCount);
                        if (preScheduleCount > 0) {
                            BigDecimal bigDecimal = new BigDecimal(preCaseCount);
                            item.setEstimatePerCapacity(bigDecimal.divide(preScheduleCountbd, 0, BigDecimal.ROUND_HALF_UP).intValue());
                        }
                        if(queueTotalCount > 0 ) {
                            item.setAttendanceRate(preScheduleCountbd.divide(new BigDecimal(queueTotalCount),3, BigDecimal.ROUND_HALF_UP).doubleValue());
                        }
                    }
                }
            }

            // 排序
            SimpleDateFormat sdf = new SimpleDateFormat(dateType);
            Collections.sort(list, new Comparator<SchedulePlanDetail>() {
                @SneakyThrows
                @Override
                public int compare(SchedulePlanDetail o1, SchedulePlanDetail o2) {
                    return sdf.parse(o1.getScheduleDate()).compareTo(sdf.parse(o2.getScheduleDate()));
                }
            });
        }

    }

    public void arrangeDownload(String scheduleCode, HttpServletResponse response) {
        List<ScheduleExcelWriterModel> lst =  new ArrayList<>();
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        response.setHeader("mime","application/vnd.ms-excel");
        SimpleDateFormat sdf = new SimpleDateFormat(dateType);
        try {
            OutSourceScheduleStaffDetailExample scheduleConfigExample = new OutSourceScheduleStaffDetailExample();
            scheduleConfigExample.createCriteria().andScheduleCodeEqualTo(scheduleCode).andDeletedFlagEqualTo(0);
            //先删除
            outSourceScheduleStaffDetailMapper.deleteByExample(scheduleConfigExample);
            OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
            outSourceScheduleConfigExample.createCriteria().andDeletedFlagEqualTo(0).andScheduleCodeEqualTo(scheduleCode);
            List<OutSourceScheduleConfig> outSourceScheduleConfigList = outSourceScheduleConfigMapper.selectByExample(outSourceScheduleConfigExample);
            String scheduleName = outSourceScheduleConfigList.get(0).getScheduleName();
            String fileName = URLEncoder.encode(scheduleName+"班表", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");//设置响应头
            ShiftTable shiftTable = shiftInitHelper.doOptaInitSolve(outSourceScheduleConfigList.get(0));
            ShiftTable eval = optaService.eval(shiftTable);
            List<Shift> shiftList = eval.getShiftList();
            List<OutSourceScheduleStaffDetail> staffDetailListResultNew = new ArrayList<>();
            for (Shift shift : shiftList) {
                Date scheduleDate = shift.getScheduleDate();
                List<OutSourceScheduleStaffDetail> staffDetailList = new ArrayList<>();
                Map<String, Collector> shiftAssignments = shift.getShiftAssignments();
                for (Map.Entry<String, Collector> entry : shiftAssignments.entrySet()) {
                    int i = entry.getKey().lastIndexOf("|");
                    String name = entry.getKey().substring(11, i);
                    String status = entry.getKey().substring(i + 1);
                    Integer queueDistributeType = entry.getValue().getQueueDistributeType();
                    OutSourceScheduleStaffDetail staffDetail = new OutSourceScheduleStaffDetail();
                    staffDetail.setScheduleCode(scheduleCode);
                    staffDetail.setScheduleDate(scheduleDate);
                    staffDetail.setName(name);
                    staffDetail.setOnDuty(StringUtils.equalsIgnoreCase(status, ShiftStatus.WORK.toString()) ? 1 : 0);
                    staffDetail.setIsRest(StringUtils.equalsIgnoreCase(status, ShiftStatus.WORK.toString()) ? 0 : 1);
                    staffDetail.setIsDivision(StringUtils.equalsIgnoreCase(status, ShiftStatus.WORK.toString()) ? 1 : 0);
                    staffDetail.setDeletedFlag(0);
                    staffDetail.setCreatedAt(new Date());
                    staffDetail.setUpdatedAt(new Date());
                    staffDetail.setQueueDistributeType(queueDistributeType);
                    staffDetailList.add(staffDetail);
                }
                if (!staffDetailList.isEmpty()) {
                    outSourceScheduleStaffDetailMapper.insertBatch(staffDetailList);
                    staffDetailListResultNew.addAll(staffDetailList);
                }
            }
            //拼接排班文件内容
            for (OutSourceScheduleStaffDetail staffDetail : staffDetailListResultNew) {
                Integer queueDistributeType = staffDetail.getQueueDistributeType();
                String isDivision = staffDetail.getIsDivision() == 1 ? "Y" : "N";
                if(ScheduleQueueDistributeTypeEnum.WHOLE_MONTH_DISTRIBUTE.getCode().equals(queueDistributeType)){
                    isDivision = "Y";
                }
                if(ScheduleQueueDistributeTypeEnum.WHOLE_MONTH_NOT_DISTRIBUTE.getCode().equals(queueDistributeType)){
                    isDivision = "N";
                }
                ScheduleExcelWriterModel scheduleExcelWriterModel = ScheduleExcelWriterModel.builder()
                        .name(staffDetail.getName())
                        .scheduleDate(sdf.format(staffDetail.getScheduleDate()))
                        .isDivision(isDivision)
                        .build();
                if(staffDetail.getOnDuty() == 1){
                    scheduleExcelWriterModel.setOnDuty("Y");
                }
                if(staffDetail.getIsRest() == 1){
                    scheduleExcelWriterModel.setIsRest("Y");
                }
                lst.add(scheduleExcelWriterModel);
            }
            EasyExcel.write(response.getOutputStream(), ScheduleExcelWriterModel.class)
                    .sheet("sheet")
                    .doWrite(lst);
        } catch (Exception e) {
            logger.error("error,scheduleCode:{}", scheduleCode, e);
            throw new CjjServerException(ErrorResponseEnum.SCHEDULE_DOWNLOAD_ERROR.getCode(), ErrorResponseEnum.SCHEDULE_DOWNLOAD_ERROR.getMessage());
        }

    }


    public List<ScheduleQueueBo> queueQuery() {
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.setOrderByClause("id asc");
        example.createCriteria().andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = queueMapper.selectByExample(example);
        return queueList.stream().map(queue -> {
            ScheduleQueueBo bo = new ScheduleQueueBo();
            bo.setQueueId(queue.getId());
            bo.setQueueName(queue.getQueueName());
            return bo;
        }).collect(Collectors.toList());
        //return tCollectionQueueMapper.selectQueueInfo();
    }

    public JSONObject configQuery(OutSourceScheduleConfigDto configDto) {
        JSONObject result = new JSONObject();
        Map<String, String> params = new HashMap<>();
        params.put("sch_yea", configDto.getScheduleYear());
        params.put("sch_mon", configDto.getScheduleMonths());
        params.put("ovd_day", configDto.getDaysRange());
        params.put("col_typ", configDto.getCollectionType());
        params.put("ovd_stt", configDto.getOverdueStage());
        List<CollectionFSystemSchedulingAttendance> attendances = collectionFSystemSchedulingAttendanceMapper.queryConfig(params);
        if (CollectionUtils.isNotEmpty(attendances)) {
            Set<String> ovdDaySet = attendances.stream().map(s -> s.getOvdDay()).collect(Collectors.toSet());
            Set<String> colTypSet = attendances.stream().map(s -> s.getColTyp()).collect(Collectors.toSet());
            Set<String> ovdSttSet = attendances.stream().map(s -> s.getOvdStt()).collect(Collectors.toSet());
            result.put("daysRanges", ovdDaySet);
            result.put("collectionTypes", colTypSet);
            result.put("overdueStages", ovdSttSet);
        }
        return result;
    }

    //校验排班任务参数是否变换
    private boolean checkFactorsChanged(OutSourceScheduleConfig outSourceScheduleConfig, OutSourceScheduleConfigDto configDto) {
        return outSourceScheduleConfig.getScheduleYear().equals(configDto.getScheduleYear())
                && outSourceScheduleConfig.getScheduleMonths().equals(configDto.getScheduleMonths())
                && outSourceScheduleConfig.getOverdueStage().equals(configDto.getOverdueStage())
                && outSourceScheduleConfig.getDaysRange().equals(configDto.getDaysRange())
                && outSourceScheduleConfig.getCollectionType().equals(configDto.getCollectionType())
                && outSourceScheduleConfig.getScheduleQueue().equals(configDto.getScheduleQueue())
                && outSourceScheduleConfig.getConfigType().equals(configDto.getConfigType())
                && (outSourceScheduleConfig.getConfigType().equals(ScheduleConfigTypeEnum.FIXED_ATTENDANCE.ordinal()) ? outSourceScheduleConfig.getRegularCode().equals(configDto.getRegularCode()) : true);
    }

    //创建排班明细
    public void createScheduleDetail(List<SchedulePlanDetail> schedulePlanDetailList, List<OutSourceScheduleDetail> outSourceScheduleDetails, OutSourceScheduleConfigDto configDto){
        outSourceScheduleDetails = schedulePlanDetailList.stream().map(object -> {
            OutSourceScheduleDetail objectNew = new OutSourceScheduleDetail();
            try {
                BeanUtils.copyProperties(objectNew, object);
            } catch (Exception e) {
                logger.error("拷贝排班明细对象异常", e);
            }
            objectNew.setDeletedFlag(0);
            objectNew.setCreatedBy(ParameterThreadLocal.getName());
            objectNew.setUpdatedBy(ParameterThreadLocal.getName());
            objectNew.setCreatedAt(new Date());
            objectNew.setUpdatedAt(new Date());
            objectNew.setScheduleCode(configDto.getScheduleCode());
            return objectNew;
        }).collect(Collectors.toList());
        outSourceScheduleDetailMapper.insertBatch(outSourceScheduleDetails);
    }

    public JSONObject scheduleCheck(OutSourceScheduleConfigDto configDto) {
        JSONObject result = new JSONObject();
        List<ScheduleQueueBo> scheduleQueueBos = this.queueQuery();
        if (scheduleQueueBos != null && !scheduleQueueBos.isEmpty()) {
            List<String> collect = scheduleQueueBos.stream().map(a -> a.getQueueName()).collect(Collectors.toList());
            if (collect == null || collect.isEmpty()) {
                result.put("queueName", configDto.getScheduleQueue());
            }
        }
        CollectionFSystemSchedulingAttendanceExample example = new CollectionFSystemSchedulingAttendanceExample();
        example.createCriteria().andSchYeaEqualTo(configDto.getScheduleYear()).andSchMonEqualTo(configDto.getScheduleMonths()).andOvdSttEqualTo(configDto.getOverdueStage())
                .andOvdDayEqualTo(configDto.getDaysRange()).andColTypEqualTo(configDto.getCollectionType());
        List<CollectionFSystemSchedulingAttendance> collectionFSystemSchedulingAttendances = collectionFSystemSchedulingAttendanceMapper.selectByExample(example);

        if (CollectionUtils.isNotEmpty(collectionFSystemSchedulingAttendances)) {
            return result;
        }
        result.put("overdueStage", configDto.getOverdueStage());
        result.put("collectionType", configDto.getCollectionType());
        result.put("daysRange", configDto.getDaysRange());
        return result;
    }


    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void scheduleBatchDel(List<String> scheduleCodeList) {
        //失效排班明细表
        OutSourceScheduleDetailExample example = new OutSourceScheduleDetailExample();
        example.createCriteria().andScheduleCodeIn(scheduleCodeList);
        OutSourceScheduleDetail outSourceScheduleDetail = new OutSourceScheduleDetail();
        outSourceScheduleDetail.setDeletedFlag(1);
        outSourceScheduleDetailMapper.updateByExampleSelective(outSourceScheduleDetail, example);
        //失效排班任务配置表
        OutSourceScheduleConfig outSourceScheduleConfig = new OutSourceScheduleConfig();
        outSourceScheduleConfig.setDeletedFlag(1);
        OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
        outSourceScheduleConfigExample.createCriteria().andScheduleCodeIn(scheduleCodeList);
        outSourceScheduleConfigMapper.updateByExampleSelective(outSourceScheduleConfig, outSourceScheduleConfigExample);
    }

    public void templateDownload(String scheduleMonth, String scheduleYear, HttpServletResponse response) {
        //排班队列
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.createCriteria().andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = queueMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(queueList)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getMessage());
        }
        List<String> queue = queueList.stream().map(CollectionScheduleQueue::getQueueName).collect(Collectors.toList());
        //队列值是否为空
        if (CollectionUtils.isEmpty(queue)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getMessage());
        }
        //逾期阶段 天数范围  催收类型
        Map<String, String> params = new HashMap<>();
        params.put("sch_yea", scheduleYear);
        params.put("sch_mon", scheduleMonth);
        List<CollectionFSystemSchedulingAttendance> attendances = collectionFSystemSchedulingAttendanceMapper.queryConfig(params);
        if (CollectionUtils.isEmpty(attendances)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_DATE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_DATE_IS_EMPTY_ERROR.getMessage());
        }
        //天数范围
        Set<String> ovdDaySet = Sets.newSet();
        //催收类型
        Set<String> colTypSet = Sets.newSet();
        //逾期阶段
        Set<String> ovdSttSet = Sets.newSet();
        attendances.forEach(v -> {
            ovdDaySet.add(v.getOvdDay());
            colTypSet.add(v.getColTyp());
            ovdSttSet.add(v.getOvdStt());
        });
        //天数范围 催收类型 逾期阶段 值是否为空
        if (CollectionUtils.isEmpty(ovdDaySet) || CollectionUtils.isEmpty(colTypSet) || CollectionUtils.isEmpty(ovdSttSet)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_DATE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_DATE_IS_EMPTY_ERROR.getMessage());
        }
        Map<Integer, String[]> mapDropDown = new HashMap<>();
        //排班年份
        mapDropDown.put(1, new String[]{scheduleYear});
        //排班月份
        mapDropDown.put(2, new String[]{scheduleMonth});
        //逾期阶段
        mapDropDown.put(3, ovdSttSet.toArray(new String[ovdSttSet.size()]));
        //天数范围
        mapDropDown.put(4, ovdDaySet.toArray(new String[ovdDaySet.size()]));
        //催收类型
        mapDropDown.put(5, colTypSet.toArray(new String[colTypSet.size()]));
        //排班队列
        mapDropDown.put(6, queue.toArray(new String[queue.size()]));
        //配置类型
        mapDropDown.put(7, new String[]{Constants.FIXED_AMOUNT});

        try {
            String fileName = URLEncoder.encode("排班任务新增模板", "utf-8");
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), ScheduleTemplateModel.class)
                    .sheet("排班任务模板")
                    .registerWriteHandler(new ScheduleTemplateSheetWriteHandler(mapDropDown))
                    .doWrite(Lists.newArrayList());
        } catch (Exception e) {
            logger.error("排班模板导出异常，", e);
            throw new CjjServerException(ErrorResponseEnum.SCHEDULE_TEMPLATE_DOWNLOAD_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_TEMPLATE_DOWNLOAD_ERROR.getMessage());
        }
    }

    public void scheduleImport(MultipartFile file, String scheduleYear, String scheduleMonth) {
        Map<String, Object> map = Maps.newHashMap();
        map.put(Constants.SCHEDULE_YEAR, scheduleYear);
        map.put(Constants.SCHEDULE_MONTH, scheduleMonth);
        List heads = com.google.common.collect.Lists.newArrayList("排班任务名称", "排班年份", "排班月份", "逾期阶段", "天数范围", "催收类型", "排班队列", "配置类型");
        map.put(Constants.HEADS, heads);
        try {
            EasyExcel.read(file.getInputStream(), ScheduleTemplateModel.class,
                    new ImportListener(scheduleImportService, map)).sheet().doRead();
        } catch (IOException e) {
            logger.error("排班任务导入异常:", e);
            throw new CjjClientException(ErrorResponseEnum.READ_SCHEDULE_FILE_ERROR.getCode(),
                    ErrorResponseEnum.READ_SCHEDULE_FILE_ERROR.getMessage());
        } catch (Exception e) {
            logger.error("排班任务导入异常:", e);
            //easyexcel抛出的异常带前缀，页面展示截取异常信息
            throw new CjjClientException(ErrorResponseEnum.READ_SCHEDULE_FILE_ERROR.getCode(),
                    e.getMessage().replace(Constants.CLIENT_PREFIX, Constants.SPACE)
                            .replace(Constants.SERVER_PREFIX, Constants.SPACE));
        }
    }
}
