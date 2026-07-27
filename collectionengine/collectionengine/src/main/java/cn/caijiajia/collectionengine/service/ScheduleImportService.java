package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueue;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleQueueExample;
import cn.caijiajia.collectionengine.domain.collectionengine.OutSourceScheduleConfig;
import cn.caijiajia.collectionengine.domain.collectionengine.OutSourceScheduleConfigExample;
import cn.caijiajia.collectionengine.domain.datahub.CollectionFSystemSchedulingAttendance;
import cn.caijiajia.collectionengine.dto.OutSourceScheduleConfigDto;
import cn.caijiajia.collectionengine.dto.SchedulePlanDetail;
import cn.caijiajia.collectionengine.entity.ImportModel;
import cn.caijiajia.collectionengine.entity.ScheduleTemplateModel;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.enums.ScheduleConfigTypeEnum;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionScheduleQueueMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.OutSourceScheduleConfigMapper;
import cn.caijiajia.collectionengine.mapper.datahub.CollectionFSystemSchedulingAttendanceMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.mockito.internal.util.collections.Sets;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ScheduleImportService implements ImportService{

    private ThreadLocal<List<ScheduleTemplateModel>> localScheduleTemplateModel = new ThreadLocal<>();

    private ThreadLocal<Map<String, Integer>> fileQueue = new ThreadLocal<>();

    private ThreadLocal<StringBuilder> localErrorMsg = new ThreadLocal<>();

    private ThreadLocal<List> localScheduleQueue = new ThreadLocal<>();

    private ThreadLocal<Set> localOvdDaySet = new ThreadLocal<>();

    private ThreadLocal<Set> localColTypSet = new ThreadLocal<>();

    private ThreadLocal<Set> localOvdSttSet = new ThreadLocal<>();

    @Autowired
    private OutSourceScheduleConfigMapper outSourceScheduleConfigMapper;

    @Autowired
    private CollectionFSystemSchedulingAttendanceMapper collectionFSystemSchedulingAttendanceMapper;

    @Autowired
    private CollectionScheduleQueueMapper collectionScheduleQueueMapper;

    @Autowired
    private ScheduleRegularService scheduleRegularService;

    @Override
    public void preCheck(Map<String, Object> extendMap) {
        //排班队列
        CollectionScheduleQueueExample example = new CollectionScheduleQueueExample();
        example.createCriteria().andIsDeletedEqualTo(Boolean.FALSE);
        List<CollectionScheduleQueue> queueList = collectionScheduleQueueMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(queueList)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getMessage());
        }
        List<String> scheduleQueue = queueList.stream().map(CollectionScheduleQueue::getQueueName).collect(Collectors.toList());
        //队列值是否为空
        if (CollectionUtils.isEmpty(scheduleQueue)) {
            throw new CjjClientException(ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getCode(),
                    ErrorResponseEnum.SCHEDULE_QYEYE_IS_EMPTY_ERROR.getMessage());
        }
        localScheduleQueue.set(scheduleQueue);
        //逾期阶段 天数范围  催收类型
        Map<String, String> params = new HashMap<>();
        params.put("sch_yea", extendMap.get(Constants.SCHEDULE_YEAR).toString());
        params.put("sch_mon", extendMap.get(Constants.SCHEDULE_MONTH).toString());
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
        localOvdDaySet.set(ovdDaySet);
        localColTypSet.set(colTypSet);
        localOvdSttSet.set(ovdSttSet);
    }

    @Override
    public void importCheck(ImportModel data, Integer rowIndex, Map<String, Object> extendMap) {
        rowIndex = rowIndex + 1;
        ScheduleTemplateModel model = (ScheduleTemplateModel) data;
        StringBuilder rowErrorMsg = new StringBuilder();
        //文件内排班任务名称是否重复
        String scheduleName = model.getScheduleName();
        Map<String, Integer> queueMap = fileQueue.get();
        if (Objects.isNull(queueMap)) {
            queueMap = Maps.newHashMap();
        }
        //文件队列不为空
        if (StringUtils.isNotBlank(scheduleName)) {
            if (queueMap.containsKey(scheduleName)) {
                throw new CjjClientException(ErrorResponseEnum.SCHEDULE_NAME_ERROR.getCode(),
                        String.format(ErrorResponseEnum.SCHEDULE_NAME_ERROR.getMessage(),queueMap.get(scheduleName), rowIndex));
            }else {
                queueMap.put(scheduleName, rowIndex);
            }
            //排班任务名称是否已经存在
            OutSourceScheduleConfigExample outSourceScheduleConfigExample = new OutSourceScheduleConfigExample();
            outSourceScheduleConfigExample.createCriteria().andScheduleNameEqualTo(scheduleName).andDeletedFlagEqualTo(0);
            List<OutSourceScheduleConfig> outSourceScheduleConfigs = outSourceScheduleConfigMapper.selectByExample(outSourceScheduleConfigExample);
            if (CollectionUtils.isNotEmpty(outSourceScheduleConfigs)) {
                rowErrorMsg.append(ErrorResponseEnum.QUEUE_NAME_EXISTED.getMessage()).append(",");
            }
        }else {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_STAFF_IMPORT_QUEUE_IS_EMPTY.getMessage()).append(",");
        }
        fileQueue.set(queueMap);
        //排班年份
        String scheduleYear = extendMap.get(Constants.SCHEDULE_YEAR).toString();
        if (!StringUtils.equals(model.getScheduleYear(), scheduleYear)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_YEAR_ERROR.getMessage()).append(",");
        }
        //排班月份
        String scheduleMonth = extendMap.get(Constants.SCHEDULE_MONTH).toString();
        if (!StringUtils.equals(model.getScheduleMonth(), scheduleMonth)) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_MONTH_ERROR.getMessage()).append(",");
        }
        //校验天数范围
        if (!localOvdDaySet.get().contains(model.getDaysRange())) {
            rowErrorMsg.append(ErrorResponseEnum.OVD_DAY_ERROR.getMessage()).append(",");
        }
        //校验催收类型
        if (!localColTypSet.get().contains(model.getCollectionType())) {
            rowErrorMsg.append(ErrorResponseEnum.COL_TYP_ERROR.getMessage()).append(",");
        }
        //校验逾期阶段
        if (!localOvdSttSet.get().contains(model.getOverdueStage())) {
            rowErrorMsg.append(ErrorResponseEnum.OVD_STT_ERROR.getMessage()).append(",");
        }
        //校验排班队列
        if (!localScheduleQueue.get().contains(model.getScheduleQueue())) {
            rowErrorMsg.append(ErrorResponseEnum.SCHEDULE_QUEUE_ERROR.getMessage()).append(",");
        }
        //校验配置类型
        if (!StringUtils.equals(Constants.FIXED_AMOUNT, model.getConfigType())) {
            rowErrorMsg.append(ErrorResponseEnum.CONFIG_TYPE_ERROR.getMessage()).append(",");
        }else {
            model.setConfigType(ScheduleConfigTypeEnum.FIXED_AMOUNT.name());
        }
        if (rowErrorMsg.length() > 0) {
            rowErrorMsg.deleteCharAt(rowErrorMsg.lastIndexOf(","));
            StringBuilder errorMsg = localErrorMsg.get();
            if (Objects.isNull(errorMsg)) {
                errorMsg = new StringBuilder();
            }
            if (errorMsg.length() > 0) {
                errorMsg.append(",").append("【").append(rowIndex).append("】行").append(rowErrorMsg);

            }else {
                errorMsg.append("【").append(rowIndex).append("】行").append(rowErrorMsg);
            }
            localErrorMsg.set(errorMsg);
        }
        List<ScheduleTemplateModel> scheduleTemplateModels = localScheduleTemplateModel.get();
        if (Objects.isNull(scheduleTemplateModels)) {
            scheduleTemplateModels = Lists.newArrayList();
        }
        scheduleTemplateModels.add(model);
        localScheduleTemplateModel.set(scheduleTemplateModels);
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void saveDate() {
        System.out.println(Thread.currentThread().getId());
        List<ScheduleTemplateModel> scheduleTemplateModels = localScheduleTemplateModel.get();
        if (Objects.nonNull(scheduleTemplateModels)) {
            log.info("开始保存排班任务", scheduleTemplateModels.size());
            Date now = new Date();
            scheduleTemplateModels.forEach(v -> {
                OutSourceScheduleConfigDto configDto = new OutSourceScheduleConfigDto();
                OutSourceScheduleConfig outSourceScheduleConfig = OutSourceScheduleConfig.builder()
                        .scheduleName(v.getScheduleName())
                        .scheduleMonths(v.getScheduleMonth())
                        .scheduleYear(v.getScheduleYear())
                        .overdueStage(v.getOverdueStage())
                        .daysRange(v.getDaysRange())
                        .collectionType(v.getCollectionType())
                        .scheduleQueue(v.getScheduleQueue())
                        .createdBy(ParameterThreadLocal.getName())
                        .status("SAVED")
                        .deletedFlag(0)
                        .createdAt(now)
                        .updatedAt(now)
                        .configType(1)//1 固定人数   0 固定出勤率
                        .scheduleCode("code" + Math.random() * 1000000)
                        .build();
                BeanUtils.copyProperties(outSourceScheduleConfig, configDto);
                //计算排班明细
                OutSourceScheduleConfigDto outSourceScheduleConfigDto = scheduleRegularService.attendanceCalculate(configDto);
                //scheduleCode
                outSourceScheduleConfig.setScheduleCode(outSourceScheduleConfigDto.getScheduleCode());
                //保存排班明细
                List<SchedulePlanDetail> schedulePlanDetailList = outSourceScheduleConfigDto.getSchedulePlan().getSchedulePlanDetailList();
                scheduleRegularService.createScheduleDetail(schedulePlanDetailList, Lists.newArrayList(), configDto);
                outSourceScheduleConfigMapper.insert(outSourceScheduleConfig);
            });
        }
    }

    @Override
    public void hasErrorMsg() {
        if (Objects.nonNull(localErrorMsg.get()) && localErrorMsg.get().length() > 0) {
            throw new CjjClientException(422, localErrorMsg.get().toString());
        }
    }

    @Override
    public void clear() {
        localScheduleTemplateModel.remove();
        fileQueue.remove();
        localErrorMsg.remove();
        localScheduleQueue.remove();
        localOvdDaySet.remove();
        localColTypSet.remove();
        localOvdSttSet.remove();
    }
}
