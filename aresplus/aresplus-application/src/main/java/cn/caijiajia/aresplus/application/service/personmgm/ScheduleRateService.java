package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserFieldRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.PersonScheduleAdjustConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ReplaceScheduleAdjustConfigValue;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.enums.personmgm.*;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/21
 */
@Slf4j
@Service
public class ScheduleRateService {

    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;

    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private UserRepository userRepository;

    @Autowired
    private PersonMgmTaskInfoService personMgmTaskInfoService;

    @Autowired
    private PersonScheduleAdjustConfigValue personScheduleAdjustConfigValue;

    @Autowired
    private ReplaceScheduleAdjustConfigValue replaceScheduleAdjustConfigValue;

    @Resource
    private UserFieldRepository userFieldRepository;
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private PersonMgmService personMgmService;

    @Resource
    private PersonManagementUserSchedulingMapper personManagementUserSchedulingMapper;

    public Object getScheduleRate(String bpmNo,String type){
        Map<String, Object> data = new HashMap<>(2);
        List<Map<String,Object>> scheduleRateInfo = new ArrayList<>();
        List<Map<String,Object>> scheduleOvertimeInfo = new ArrayList<>();
        Map<String, Object> result = new HashMap<>(3);
        result.put("code",200);
        result.put("message","成功");
        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                .andBpmOrderNoEqualTo(bpmNo);
        List<PersonManagementTask> personManagementTasks = personManagementTaskMapper.selectByExample(personManagementTaskExample);
        if (CollectionUtils.isEmpty(personManagementTasks) || personManagementTasks.size() != 1) {
            log.error("任务不存在，或存在多个关联任务，bpm_order_no:{}", bpmNo);
            return result;
        }
        PersonManagementTask personManagementTask = personManagementTasks.get(0);
        Long taskId = personManagementTask.getId();
        String ruleConfigType = personManagementTask.getRuleConfigType();
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        List<PersonManagementTaskExecution> personManagementTaskExecutions = personManagementTaskExecutionMapper.selectByExampleWithBLOBs(personManagementTaskExecutionExample);
        if(CollectionUtils.isEmpty(personManagementTaskExecutions)){
            return result;
        }
        PersonManagementTaskUserExample personManagementTaskUserExample = new PersonManagementTaskUserExample();
        personManagementTaskUserExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        List<PersonManagementTaskUser> personManagementTaskUsers = personManagementTaskUserMapper.selectByExample(personManagementTaskUserExample);
        if(CollectionUtils.isEmpty(personManagementTaskUsers)){
            return result;
        }
        List<Long> userIds = personManagementTaskUsers.stream().map(i -> i.getUserId()).collect(Collectors.toList());
        if (PersonManagementRuleConfigTypeEnum.SCHEDULE.name().equals(ruleConfigType)){
            buildSchedule(personManagementTask,userIds,personManagementTaskExecutions,scheduleRateInfo,scheduleOvertimeInfo);
        }else {
            if("PRIMARY".equals(type)){
                buildPrimaryScheduleRate(personManagementTask,userIds,personManagementTaskExecutions,scheduleRateInfo,scheduleOvertimeInfo);
            }else {
                buildReplaceScheduleRate(personManagementTask,userIds,personManagementTaskExecutions,scheduleRateInfo,scheduleOvertimeInfo);
            }
        }

        data.put("scheduleRateInfo",scheduleRateInfo);
        data.put("scheduleOvertimeInfo",scheduleOvertimeInfo);
        result.put("data",data);
        return result;
    }

    /**
     * 工单状态为终态时从executeValue取
     */
    public void buildScheduleRateAndOverDaysFromExecuteValue(JSONObject executeValue, List<Map<String,Object>> scheduleRateInfo, List<Map<String,Object>> scheduleOvertimeInfo){
        if(executeValue.containsKey("scheduleRateInfo")){
            JSONArray scheduleRateInfo1 = executeValue.getJSONArray("scheduleRateInfo");
            List<Map> scheduleRateInfoMaps = scheduleRateInfo1.toJavaList(Map.class);
            if(!CollectionUtils.isEmpty(scheduleRateInfoMaps)){
                scheduleRateInfoMaps.forEach(item->scheduleRateInfo.add(item));
            }
        }
        if(executeValue.containsKey("scheduleOvertimeInfo")){
            JSONArray scheduleOvertimeInfo1 = executeValue.getJSONArray("scheduleOvertimeInfo");
            List<Map> scheduleOvertimeInfoMaps = scheduleOvertimeInfo1.toJavaList(Map.class);
            if(!CollectionUtils.isEmpty(scheduleOvertimeInfoMaps)){
                scheduleOvertimeInfoMaps.forEach(item->scheduleOvertimeInfo.add(item));
            }
        }
    }

    /**
     * 保存排班率
     */
    public void saveScheduleRate(PersonManagementTaskExecution personManagementTaskExecution,List<Map<String,Object>> scheduleRateInfo, List<Map<String,Object>> scheduleOvertimeInfo){
        JSONObject executeValue = JSON.parseObject(personManagementTaskExecution.getExecuteValue());
        executeValue.put("scheduleRateInfo",scheduleRateInfo);
        executeValue.put("scheduleOvertimeInfo",scheduleOvertimeInfo);
        personManagementTaskExecution.setExecuteValue(JSON.toJSONString(executeValue));
        personManagementTaskExecution.setUpdatedAt(new Date());
        personManagementTaskExecutionMapper.updateByPrimaryKeySelective(personManagementTaskExecution);
    }

    /**
     * 查询数据库计算排班率
     */
    public void buildScheduleRateFromExePre(Set<String> modules,PersonManagementTaskExecution personManagementTaskExecution,List<Long> executeIds,List<Map<String,Object>> scheduleRateInfo){
        Long executionId = personManagementTaskExecution.getId();
        Long taskId = personManagementTaskExecution.getTaskId();
        if(CollectionUtils.isEmpty(modules)){
            log.error("无受影响的模块");
            return;
        }
        List<String> moduleList = modules.stream().collect(Collectors.toList());
        List<ConstantConfig> pByParamCodes = constantConfigRepository.findPByParamCodes(moduleList);
        Map<String, String> moduleCodeNameMap = pByParamCodes.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

        //模块排班率计算
        PersonManagementUserSchedulingExample personManagementUserSchedulingExample = new PersonManagementUserSchedulingExample();
        personManagementUserSchedulingExample.createCriteria()
                .andExecuteIdEqualTo(executionId);
        List<PersonManagementUserScheduling> personManagementUserSchedulings = personManagementUserSchedulingMapper.selectByExample(personManagementUserSchedulingExample);
        if(CollectionUtils.isEmpty(personManagementUserSchedulings)){
            return;
        }
        List<Date> scheduleDates =  personManagementUserSchedulings.stream().map(item->item.getSchedulingDate()).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(scheduleDates)){
            log.error("排班率影响日期为空");
            return;
        }
        for (String module : modules) {
            //获取该模块下有效人员
            List<Long> usersByModule = userFieldRepository.findUsersByModule(taskId,module);
            if(CollectionUtils.isEmpty(usersByModule)){
                log.error("该模块下无有效人员");
                for (Date scheduleDate : scheduleDates) {
                    HashMap<String, Object> scheduleRateInfoItem = new HashMap<>(3);
                    scheduleRateInfoItem.put("queue",moduleCodeNameMap.getOrDefault(module,"/"));
                    scheduleRateInfoItem.put("scheduleDate",DateUtils.convert2Str(scheduleDate,DateUtils.YMD2));
                    scheduleRateInfoItem.put("scheduleRate",0);
                    scheduleRateInfo.add(scheduleRateInfoItem);
                }
                continue;
            }
            List<Long> distinctUsers = usersByModule.stream().distinct().collect(Collectors.toList());
            int moduleSize = distinctUsers.size();
            //计算相关人在影响时间里的排班天数
             for (Date scheduleDate : scheduleDates) {
                Long scheduleCount = userSchedulingRepository.getScheduleCountWithExePre(executeIds, distinctUsers, scheduleDate);
                if(Objects.isNull(scheduleCount)){
                    scheduleCount=0L;
                }
                HashMap<String, Object> scheduleRateInfoItem = new HashMap<>(3);
                scheduleRateInfoItem.put("queue",moduleCodeNameMap.getOrDefault(module,"/"));
                scheduleRateInfoItem.put("scheduleDate",DateUtils.convert2Str(scheduleDate,DateUtils.YMD2));
                BigDecimal moduleSizeBd = BigDecimal.valueOf(moduleSize);
                BigDecimal scheduleCountBd = BigDecimal.valueOf(scheduleCount);
                BigDecimal bigDecimal = scheduleCountBd.multiply(BigDecimal.valueOf(100)).divide(moduleSizeBd,2,RoundingMode.HALF_UP);
                scheduleRateInfoItem.put("scheduleRate",bigDecimal);
                scheduleRateInfo.add(scheduleRateInfoItem);
            }
        }
    }

    /**
     * 查询数据库计算加班天数
     */
    public void buildOverDaysFromExePre(PersonManagementTaskExecution personManagementTaskExecution,List<Long> userIds,List<Map<String,Object>> scheduleOvertimeInfo){
        Long executionId = personManagementTaskExecution.getId();
        String currentMonthFirstDate = DateUtils.convert2Str(new Date(), DateUtils.YMD01);
        String currentMonthMaxDate = DateUtils.getCurrentMonthMaxDate();
        String nextMonthFirstDate = DateUtils.getNextMonthFirstDate();
        String nextMonthMaxDate = DateUtils.getNextMonthMaxDate();
        for (Long userId : userIds) {
            Map<String, Object> scheduleOvertimeItem = new HashMap<>(3);
            Long currentMonthOverDays = userSchedulingRepository.findOverDaysByUserIdInRangeWithExePre(executionId,userId, currentMonthFirstDate, currentMonthMaxDate);
            Long nextMonthOverDays = userSchedulingRepository.findOverDaysByUserIdInRangeWithExePre(executionId,userId, nextMonthFirstDate, nextMonthMaxDate);
            PlcUser user = userRepository.findById(userId);
            scheduleOvertimeItem.put("user",Objects.nonNull(user)?user.getRealName():"/");
            scheduleOvertimeItem.put("currentMonthOverDays",Objects.nonNull(currentMonthOverDays)?currentMonthOverDays:0L);
            scheduleOvertimeItem.put("nextMonthOverDays",Objects.nonNull(nextMonthOverDays)?nextMonthOverDays:0L);
            scheduleOvertimeInfo.add(scheduleOvertimeItem);
        }

    }

    /**
     * 主办人排班率加班天数
     */
    public void buildPrimaryScheduleRate(PersonManagementTask task, List<Long> userIds, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String,Object>> scheduleRateInfo, List<Map<String,Object>> scheduleOvertimeInfo){
        List<PersonManagementTaskExecution> collect = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.PERSON_INFO_SCHEDULE_ADJUST.name())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(collect)){
            log.error("无班表执行项");
            return;
        }
        PersonManagementTaskExecution personManagementTaskExecution = collect.get(0);
        JSONObject executeValue = JSON.parseObject(personManagementTaskExecution.getExecuteValue());
        String bpmResult = task.getBpmResult();
        if(StringUtils.isNotBlank(bpmResult)){
            buildScheduleRateAndOverDaysFromExecuteValue(executeValue,scheduleRateInfo,scheduleOvertimeInfo);
            return;
        }
        Set<String> modules = new HashSet<>();
        List<String> moduleByUserIds = userFieldRepository.findModuleByUserIds(userIds);
        if(!CollectionUtils.isEmpty(moduleByUserIds)){
            modules.addAll(moduleByUserIds);
        }
        List<PersonManagementTaskExecution> moduleExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.PERSON_INFO_MODEL.name())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(moduleExecutionList)) {
            JSONObject moduleExecuteValue = JSON.parseObject(moduleExecutionList.get(0).getExecuteValue());
            modules.add(moduleExecuteValue.getString("value"));
        }

        List<Long> scheduleExecuteIds = new ArrayList<>();
        scheduleExecuteIds.add(personManagementTaskExecution.getId());
        for (PersonManagementTaskExecution managementTaskExecution : personManagementTaskExecutions) {
            if(ItemCodeEnum.REPLACE_SCHEDULE_ADJUST.name().equals(managementTaskExecution.getItemCode())){
                scheduleExecuteIds.add(managementTaskExecution.getId());
            }
        }
        buildScheduleRateFromExePre(modules,personManagementTaskExecution,scheduleExecuteIds,scheduleRateInfo);

        //申请时间
        String thisMonthFirstDate = DateUtils.convert2Str(new Date(), DateUtils.YMD01);
        String applyDate = DateUtils.convert2Str(task.getCreatedAt(), DateUtils.YMD2);
        String operationType = executeValue.getString("operationType");
        //离职调整加班天数计算
        if(PersonScheduleOperationTypeEnum.DIMISSION.name().equals(operationType)){
            //加班天数，本月1-today ，下月0
            for (Long userId : userIds) {
                Map<String, Object> scheduleOvertimeItem = new HashMap<>(3);
                PlcUser user = userRepository.findById(userId);
                scheduleOvertimeItem.put("user",Objects.nonNull(user)?user.getRealName():"/");
                Long overDaysByUserIdInRange = userSchedulingRepository.findOverDaysByUserIdInRange(userId, thisMonthFirstDate, applyDate);
                scheduleOvertimeItem.put("currentMonthOverDays",Objects.nonNull(overDaysByUserIdInRange)?overDaysByUserIdInRange:0L);
                scheduleOvertimeItem.put("nextMonthOverDays",0);
                scheduleOvertimeInfo.add(scheduleOvertimeItem);
            }
        }else {
            buildOverDaysFromExePre(personManagementTaskExecution,userIds,scheduleOvertimeInfo);
        }
        saveScheduleRate(personManagementTaskExecution,scheduleRateInfo,scheduleOvertimeInfo);
    }

    public void buildReplaceScheduleRate(PersonManagementTask task,List<Long> userIds, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String,Object>> scheduleRateInfo, List<Map<String,Object>> scheduleOvertimeInfo){
        List<PersonManagementTaskExecution> collect = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.REPLACE_SCHEDULE_ADJUST.name())).collect(Collectors.toList());
        Long replaceUserId = task.getReplaceUserId();
        if(CollectionUtils.isEmpty(collect)){
            log.error("无班表执行项");
            return;
        }
        if(Objects.isNull(replaceUserId)){
            log.error("无替补人");
            return;
        }
        List<Long> replaceUser = Stream.of(replaceUserId).collect(Collectors.toList());

        PersonManagementTaskExecution personManagementTaskExecution = collect.get(0);
        JSONObject executeValue = JSON.parseObject(personManagementTaskExecution.getExecuteValue());
        String bpmResult = task.getBpmResult();
        if(StringUtils.isNotBlank(bpmResult)){
            buildScheduleRateAndOverDaysFromExecuteValue(executeValue,scheduleRateInfo,scheduleOvertimeInfo);
            return;
        }
        Set<String> modules = new HashSet<>();
        List<String> moduleByUserIds = userFieldRepository.findModuleByUserIds(replaceUser);
        if(!CollectionUtils.isEmpty(moduleByUserIds)){
            modules.addAll(moduleByUserIds);
        }
        Long primaryUserId = userIds.get(0);
        List<String> primaryModules = userFieldRepository.findModuleByUserIds(Lists.newArrayList(primaryUserId));
        if (!CollectionUtils.isEmpty(primaryModules)) {
            modules.add(primaryModules.get(0));
        }
        if(CollectionUtils.isEmpty(modules)){
            log.error("替补人变更无受影响的模块");
            return;
        }
        List<Long> scheduleExecuteIds = new ArrayList<>();
        scheduleExecuteIds.add(personManagementTaskExecution.getId());
        for (PersonManagementTaskExecution managementTaskExecution : personManagementTaskExecutions) {
            if(ItemCodeEnum.PERSON_INFO_SCHEDULE_ADJUST.name().equals(managementTaskExecution.getItemCode())){
                scheduleExecuteIds.add(managementTaskExecution.getId());
            }
        }
        buildScheduleRateFromExePre(modules,personManagementTaskExecution,scheduleExecuteIds,scheduleRateInfo);
        buildOverDaysFromExePre(personManagementTaskExecution,replaceUser,scheduleOvertimeInfo);
        saveScheduleRate(personManagementTaskExecution,scheduleRateInfo,scheduleOvertimeInfo);
    }

    public void buildSchedule(PersonManagementTask task, List<Long> userIds, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String,Object>> scheduleRateInfo,List<Map<String,Object>> scheduleOvertimeInfo){
        List<PersonManagementTaskExecution> collect = personManagementTaskExecutions.stream().filter(i -> i.getItemGroup().equals(PersonManagementItemGroupEnum.SCHEDULE.name())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(collect)){
            log.error("无班表执行项");
            return;
        }
        PersonManagementTaskExecution personManagementTaskExecution = collect.get(0);
        JSONObject executeValue = JSON.parseObject(personManagementTaskExecution.getExecuteValue());
        String bpmResult = task.getBpmResult();
        if(StringUtils.isNotBlank(bpmResult)){
            buildScheduleRateAndOverDaysFromExecuteValue(executeValue,scheduleRateInfo,scheduleOvertimeInfo);
            return;
        }
        Set<String> modules = new HashSet<>();
        List<String> moduleByUserIds = userFieldRepository.findModuleByUserIds(userIds);
        if(!CollectionUtils.isEmpty(moduleByUserIds)){
            modules.addAll(moduleByUserIds);
        }
        List<Long> scheduleExecuteIds = new ArrayList<>();
        scheduleExecuteIds.add(personManagementTaskExecution.getId());
        buildScheduleRateFromExePre(modules,personManagementTaskExecution,scheduleExecuteIds,scheduleRateInfo);
        buildOverDaysFromExePre(personManagementTaskExecution,userIds,scheduleOvertimeInfo);
        saveScheduleRate(personManagementTaskExecution,scheduleRateInfo,scheduleOvertimeInfo);
    }

}
