package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.enums.personmgm.LeaveTypeEnum;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementUserSchedulingMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementTaskExecution;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementUserScheduling;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/30
 */
@Service
@Slf4j
public class ScheduleChangeService {
    @Resource
    private PersonMgmService personMgmService;
    @Resource
    private UserSchedulingRepository userSchedulingRepository;
    @Resource
    private PersonManagementUserSchedulingMapper personManagementUserSchedulingMapper;
    @Resource
    private UserRepository userRepository;
    @Resource
    private ModelMapper modelMapper;

    public static String SCHEDULE_Y="Y";

    public static String SCHEDULE_OVER_TIME_REMARK="加班";

    public static Hints insertNullValue = new Hints().ignoreNullValue(false);

    public void updateUserScheduleDimission(Long executeId,List<Long> userIds){
        Date now = DateUtils.convert2Date(DateUtils.convert2Str(new Date(),DateUtils.YMD2),DateUtils.YMD2);
        Date nextMonthMaxDate = DateUtils.convert2Date(DateUtils.getNextMonthMaxDate(), DateUtils.YMD2);
        int daysBetween = DateUtils.daysBetween(now, nextMonthMaxDate);
        List<PersonManagementUserScheduling> personManagementUserSchedulings = new ArrayList<>();
        log.info("updateUserScheduleDimission处理的userIds:{}",userIds);
        for (Long userId : userIds) {
            for (int i = 0; i <= daysBetween; i++) {
                Date date = DateUtils.addDays(now, i);
                PersonManagementUserScheduling personManagementUserScheduling = new PersonManagementUserScheduling();
                personManagementUserScheduling.setExecuteId(executeId);
                personManagementUserScheduling.setUserId(userId);
                personManagementUserScheduling.setSchedulingDate(date);
                personManagementUserScheduling.setPartScheduling("N");
                personManagementUserScheduling.setSchedulingOther("Y");
                personManagementUserScheduling.setRemake("离职");
                personManagementUserScheduling.setCreatedAt(new Date());
                personManagementUserScheduling.setUpdatedAt(new Date());
                personManagementUserSchedulings.add(personManagementUserScheduling);
            }
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executeId);
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulings,insertNullValue);
    }

    public void personScheduleAdjust(Long executeId,JSONObject jsonObject, List<Long> userIds){
        List<UserSchedulingExcelModel> personExcelModel = personMgmService.getPersonExcelModel(jsonObject);
        if(CollectionUtils.isEmpty(personExcelModel)){
            log.error("UserSchedulingExcelModel为空");
            return;
        }
        List<PlcUser> plcUsers = userRepository.findByUserIds(userIds);
        log.info("personScheduleAdjust处理的userIds:{}",userIds);
        //文件所有用户映射
        Map<String, Long> userMap = plcUsers.stream().collect(Collectors.toMap(PlcUser::getUserName, PlcUser::getId));
        List<PersonManagementUserScheduling> personManagementUserSchedulings = new ArrayList<>();
        for (UserSchedulingExcelModel userSchedulingExcelModel : personExcelModel) {
            log.info("personScheduleAdjust当前处理的班表内容：{}",JSON.toJSONString(userSchedulingExcelModel));
            PersonManagementUserScheduling personManagementUserScheduling = new PersonManagementUserScheduling();
            personManagementUserScheduling.setExecuteId(executeId);
            personManagementUserScheduling.setUserId(userMap.get(userSchedulingExcelModel.getUserName()));
            personManagementUserScheduling.setSchedulingDate(DateUtils.convert2Date(userSchedulingExcelModel.getSchedulingDate(),DateUtils.YMD2));
            personManagementUserScheduling.setPartScheduling(userSchedulingExcelModel.getPartScheduling());
            personManagementUserScheduling.setScheduling(userSchedulingExcelModel.getScheduling());
            personManagementUserScheduling.setSchedulingRest(userSchedulingExcelModel.getSchedulingRest());
            personManagementUserScheduling.setAnnualLeave(userSchedulingExcelModel.getAnnualLeave());
            personManagementUserScheduling.setCompassionateLeave(userSchedulingExcelModel.getCompassionateLeave());
            personManagementUserScheduling.setSickLeave(userSchedulingExcelModel.getSickLeave());
            personManagementUserScheduling.setSchedulingOther(userSchedulingExcelModel.getSchedulingOther());
            personManagementUserScheduling.setRemake(userSchedulingExcelModel.getRemake());
            personManagementUserScheduling.setCreatedAt(new Date());
            personManagementUserScheduling.setUpdatedAt(new Date());
            personManagementUserSchedulings.add(personManagementUserScheduling);
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executeId);
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulings,insertNullValue);
    }

    /**
     * 25  单人换班
     */
    public void scheduleSingleShift(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String schedulingDate1 = jsonObject.getString("schedulingDate1");
        String schedulingDate2 = jsonObject.getString("schedulingDate2");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleSingleShift(executionId,userId,schedulingDate1,schedulingDate2);
    }
    public void scheduleSingleShift(Long executionId,Long userId, String schedulingDate1, String schedulingDate2){
        Date date1 = DateUtils.convert2Date(schedulingDate1, DateUtils.YMD2);
        Date date2 = DateUtils.convert2Date(schedulingDate2, DateUtils.YMD2);
        PlcUserScheduling plcUserScheduling1 = userSchedulingRepository.findSchedulingByUserIdAndDate(userId, date1);
        PlcUserScheduling plcUserScheduling2 = userSchedulingRepository.findSchedulingByUserIdAndDate(userId, date2);
        if (Objects.isNull(plcUserScheduling1) || Objects.isNull(plcUserScheduling2)) {
            log.error("不存在班表内容");
            return;
        }
        Date schedulingDate = plcUserScheduling1.getSchedulingDate();
        plcUserScheduling1.setSchedulingDate(plcUserScheduling2.getSchedulingDate());
        plcUserScheduling2.setSchedulingDate(schedulingDate);
        plcUserScheduling1.setUpdatedAt(new Date());
        plcUserScheduling2.setUpdatedAt(new Date());
        PersonManagementUserScheduling map1 = modelMapper.map(plcUserScheduling1, PersonManagementUserScheduling.class);
        PersonManagementUserScheduling map2 = modelMapper.map(plcUserScheduling2, PersonManagementUserScheduling.class);
        map1.setExecuteId(executionId);
        map1.setId(null);
        map2.setExecuteId(executionId);
        map2.setId(null);
        personManagementUserSchedulingMapper.save(map1);
        personManagementUserSchedulingMapper.save(map2);
    }
    /**
     * 26 多人换班
     */
    public void scheduleMultipleShift(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId1 = jsonObject.getLong("userId1");
        Long userId2 = jsonObject.getLong("userId2");
        String schedulingDate1 = jsonObject.getString("schedulingDate1");
        String schedulingDate2 = jsonObject.getString("schedulingDate2");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleMultipleShift(executionId,userId1,schedulingDate1,userId2,schedulingDate2);
    }

    public void scheduleMultipleShift(Long executionId,Long userId1, String schedulingDate1, Long userId2, String schedulingDate2){
        Date date1 = DateUtils.convert2Date(schedulingDate1, DateUtils.YMD2);
        Date date2 = DateUtils.convert2Date(schedulingDate2, DateUtils.YMD2);
        PlcUserScheduling plcUserScheduling1 = userSchedulingRepository.findSchedulingByUserIdAndDate(userId1, date1);
        PlcUserScheduling plcUserScheduling2 = userSchedulingRepository.findSchedulingByUserIdAndDate(userId2, date2);
        if (Objects.isNull(plcUserScheduling1) || Objects.isNull(plcUserScheduling2)) {
            log.error("不存在班表内容");
            return;
        }
        plcUserScheduling1.setUserId(userId2);
        plcUserScheduling1.setSchedulingDate(date2);
        plcUserScheduling2.setUserId(userId1);
        plcUserScheduling2.setSchedulingDate(date1);
        PersonManagementUserScheduling map1 = modelMapper.map(plcUserScheduling1, PersonManagementUserScheduling.class);
        PersonManagementUserScheduling map2 = modelMapper.map(plcUserScheduling2, PersonManagementUserScheduling.class);
        map1.setExecuteId(executionId);
        map1.setId(null);
        map2.setExecuteId(executionId);
        map2.setId(null);
        personManagementUserSchedulingMapper.save(map1);
        personManagementUserSchedulingMapper.save(map2);
    }


    /**
     * 27 加班
     */
    public void scheduleOvertimeApplication(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String startDateStr = jsonObject.getString("startDate");
        Integer startDateType = jsonObject.getInteger("startDateType");
        String endDateStr = jsonObject.getString("endDate");
        Integer endDateType = jsonObject.getInteger("endDateType");
        String partScheduling = jsonObject.getString("partScheduling");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleOvertimeApplication(executionId,userId,startDateStr,startDateType,endDateStr,endDateType,partScheduling);
    }

    public void scheduleOvertimeApplication(Long executionId,Long userId, String startDateStr, Integer startDateType, String endDateStr, Integer endDateType, String partScheduling){
        Date startDate = DateUtils.convert2Date(startDateStr, DateUtils.YMD2);
        Date endDate = DateUtils.convert2Date(endDateStr, DateUtils.YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            return;
        }
        //执行
        Set<Date> halfDaySet = getHalfDaySet(startDate, startDateType, endDate, endDateType);
        List<PersonManagementUserScheduling> personManagementUserSchedulingList=new ArrayList<>();
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                applyOvertime(plcUserScheduling, true);
            } else {
                applyOvertime(plcUserScheduling, false);
            }
            plcUserScheduling.setPartScheduling(partScheduling);
            PersonManagementUserScheduling map = modelMapper.map(plcUserScheduling, PersonManagementUserScheduling.class);
            map.setExecuteId(executionId);
            map.setId(null);
            personManagementUserSchedulingList.add(map);
        }
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulingList,insertNullValue);

    }

    /**
     * 28 请假
     */
    public void scheduleLeaveApplication(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String startDateStr = jsonObject.getString("startDate");
        Integer startDateType = jsonObject.getInteger("startDateType");
        String endDateStr = jsonObject.getString("endDate");
        Integer endDateType = jsonObject.getInteger("endDateType");
        String partScheduling = jsonObject.getString("partScheduling");
        String leaveType = jsonObject.getString("leaveType");
        String remark = jsonObject.getString("remake");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleLeaveApplication(executionId,userId,startDateStr,startDateType,endDateStr,endDateType,partScheduling,leaveType,remark);
    }
    public void scheduleLeaveApplication(Long executionId,Long userId, String startDateStr, Integer startDateType, String endDateStr, Integer endDateType, String partScheduling, String leaveType, String remark){
        Date startDate = DateUtils.convert2Date(startDateStr, DateUtils.YMD2);
        Date endDate = DateUtils.convert2Date(endDateStr, DateUtils.YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            return;
        }
        //执行
        Set<Date> halfDaySet = getHalfDaySet(startDate, startDateType, endDate, endDateType);
        LeaveTypeEnum leaveTypeEnum = LeaveTypeEnum.findEnumByName(leaveType);
        List<PersonManagementUserScheduling> personManagementUserSchedulingList=new ArrayList<>();
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                applyLeave(plcUserScheduling, true, leaveTypeEnum, remark);
            } else {
                applyLeave(plcUserScheduling, false, leaveTypeEnum, remark);
            }
            plcUserScheduling.setPartScheduling(partScheduling);
            PersonManagementUserScheduling map = modelMapper.map(plcUserScheduling, PersonManagementUserScheduling.class);
            map.setExecuteId(executionId);
            map.setId(null);
            personManagementUserSchedulingList.add(map);
        }
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulingList,insertNullValue);
    }

    /**
     * 29 加班取消
     */
    public void scheduleOvertimeCancel(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String startDateStr = jsonObject.getString("startDate");
        String endDateStr = jsonObject.getString("endDate");
        String partScheduling = jsonObject.getString("partScheduling");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleOvertimeCancel(executionId,userId,startDateStr,endDateStr,partScheduling);
    }
    public void scheduleOvertimeCancel(Long executionId,Long userId, String startDateStr, String endDateStr, String partScheduling){
        Date startDate = DateUtils.convert2Date(startDateStr, DateUtils.YMD2);
        Date endDate = DateUtils.convert2Date(endDateStr, DateUtils.YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            return;
        }
        List<PersonManagementUserScheduling> personManagementUserSchedulingList=new ArrayList<>();
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            applyOvertimeCancel(plcUserScheduling);
            plcUserScheduling.setPartScheduling(partScheduling);
            PersonManagementUserScheduling map = modelMapper.map(plcUserScheduling, PersonManagementUserScheduling.class);
            map.setExecuteId(executionId);
            map.setId(null);
            personManagementUserSchedulingList.add(map);
        }
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulingList,insertNullValue);
    }


    /**
     * 30 请假取消
     */
    public void scheduleLeaveCancel(PersonManagementTaskExecution personManagementTaskExecution){
        String executeValue = personManagementTaskExecution.getExecuteValue();
        Long executionId = personManagementTaskExecution.getId();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String startDateStr = jsonObject.getString("startDate");
        String endDateStr = jsonObject.getString("endDate");
        String partScheduling = jsonObject.getString("partScheduling");
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        scheduleLeaveCancel(executionId,userId,startDateStr,endDateStr,partScheduling);
    }
    public void scheduleLeaveCancel(Long executionId,Long userId, String startDateStr, String endDateStr, String partScheduling){
        Date startDate = DateUtils.convert2Date(startDateStr, DateUtils.YMD2);
        Date endDate = DateUtils.convert2Date(endDateStr, DateUtils.YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtils.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            return;
        }
        List<PersonManagementUserScheduling> personManagementUserSchedulingList=new ArrayList<>();
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            applyLeaveCancel(plcUserScheduling);
            plcUserScheduling.setPartScheduling(partScheduling);
            PersonManagementUserScheduling map = modelMapper.map(plcUserScheduling, PersonManagementUserScheduling.class);
            map.setExecuteId(executionId);
            map.setId(null);
            personManagementUserSchedulingList.add(map);
        }
        personManagementUserSchedulingMapper.saveAllByHints(personManagementUserSchedulingList,insertNullValue);
    }

    /**
     * 31 批量单人换班
     */
    public void scheduleSingleShiftBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userIdByUserName = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userIdByUserName)) {
                log.error("无效的用户名:{}",firstPerson);
                return;
            }
            scheduleSingleShift(executionId,userIdByUserName, firstSchedulingDate, secondSchedulingDate);
        }
    }

    /**
     * 32 批量多人换班
     */
    public void scheduleMultipleShiftBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {

            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String secondPerson = personSchedulingExcelModel.getSecondPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId1 = userRepository.findUserIdByUserName(firstPerson);
            Long userId2 = userRepository.findUserIdByUserName(secondPerson);
            if (Objects.isNull(userId1) || Objects.isNull(userId2)) {
                log.error("无效的用户名:{},{}",firstPerson,secondPerson);
                return;
            }
            scheduleMultipleShift(executionId,userId1, firstSchedulingDate, userId2, secondSchedulingDate);
        }
    }

    /**
     * 33 批量加班申请
     */
    public void scheduleOvertimeApplicationBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String firstHalfDay = personSchedulingExcelModel.getFirstHalfDay();
            String secondHalfDay = personSchedulingExcelModel.getSecondHalfDay();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if(Objects.isNull(userId)){
                log.error("无效的用户名:{}",firstPerson);
                continue;
            }
            scheduleOvertimeApplication(executionId,userId,firstSchedulingDate,convertHalfDayType(firstHalfDay),secondSchedulingDate,convertHalfDayType(secondHalfDay),secondPartScheduling);
        }
    }

    /**
     * 34 批量请假申请
     */
    public void scheduleLeaveApplicationBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String firstHalfDay = personSchedulingExcelModel.getFirstHalfDay();
            String secondHalfDay = personSchedulingExcelModel.getSecondHalfDay();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            String secondScheduleStatus = personSchedulingExcelModel.getSecondScheduleStatus();
            LeaveTypeEnum leaveType = LeaveTypeEnum.findByDesc(secondScheduleStatus);
            if(Objects.isNull(leaveType)){
                leaveType = LeaveTypeEnum.scheduling_other;
            }
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if(Objects.isNull(userId)){
                log.error("无效的用户名:{}",firstPerson);
                continue;
            }
            scheduleLeaveApplication(executionId,userId,firstSchedulingDate,convertHalfDayType(firstHalfDay),secondSchedulingDate,convertHalfDayType(secondHalfDay),secondPartScheduling,leaveType.name(),secondScheduleStatus);
        }
    }

    /**
     * 35 批量加班取消
     */
    public void scheduleOvertimeCancelBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if(Objects.isNull(userId)){
                log.error("无效的用户名:{}",firstPerson);
                continue;
            }
            scheduleOvertimeCancel(executionId,userId,firstSchedulingDate,secondSchedulingDate,secondPartScheduling);
        }
    }

    /**
     * 36 批量请假取消
     */
    public void scheduleLeaveCancelBatch(Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            log.error("scheduleExcelModel为空");
            return;
        }
        personManagementUserSchedulingMapper.deleteByExecuteId(executionId);
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userId)) {
                log.error("无效的用户名:{}",firstPerson);
                continue;
            }
            scheduleLeaveCancel(executionId,userId,firstSchedulingDate,secondSchedulingDate,secondPartScheduling);
        }
    }


    /**
     * 获取半天的日期集合
     */
    public Set<Date> getHalfDaySet(Date startDate, Integer startDateType, Date endDate, Integer endDateType) {
        Set<Date> halfDaySet = new HashSet<>();
        if (startDateType.equals(1)) {
            halfDaySet.add(startDate);
        }
        if (startDateType.equals(endDateType) && startDate.equals(endDate)) {
            halfDaySet.add(startDate);
        }
        if (endDateType.equals(0)) {
            halfDaySet.add(endDate);
        }
        return halfDaySet;
    }

    public int getScheduleYCount(PlcUserScheduling plcUserScheduling) {
        int yCount = 0;
        yCount += plcUserScheduling.haveScheduling() ? 1 : 0;
        yCount += plcUserScheduling.haveSchedulingRest() ? 1 : 0;
        yCount += plcUserScheduling.haveAnnualLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveCompassionateLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveSickLeave() ? 1 : 0;
        yCount += plcUserScheduling.haveSchedulingOther() ? 1 : 0;
        return yCount;
    }

    /**
     * 加班
     * 去掉休，加上加班
     * 注意全天休请假半天的情况
     */
    public PlcUserScheduling applyOvertime(PlcUserScheduling plcUserScheduling, boolean isHalfDay) {
        int scheduleYCount = getScheduleYCount(plcUserScheduling);
        plcUserScheduling.setSchedulingRest(null);
        plcUserScheduling.setSchedulingOther(SCHEDULE_Y);
        plcUserScheduling.setRemake(SCHEDULE_OVER_TIME_REMARK);
        // 全天休 请假半天
        if (isHalfDay && scheduleYCount == 1) {
            plcUserScheduling.setSchedulingRest(SCHEDULE_Y);
        }
        return plcUserScheduling;
    }

    /**
     * 请假
     * 去掉排班 加上请假
     * 注意全天排班请假半天的情况
     */
    public PlcUserScheduling applyLeave(PlcUserScheduling plcUserScheduling, boolean isHalfDay, LeaveTypeEnum leaveTypeEnum, String remark) {
        int scheduleYCount = getScheduleYCount(plcUserScheduling);
        plcUserScheduling.setScheduling(null);
        switch (leaveTypeEnum) {
            case sick_leave:
                plcUserScheduling.setSickLeave(SCHEDULE_Y);
                break;
            case annual_leave:
                plcUserScheduling.setAnnualLeave(SCHEDULE_Y);
                break;
            case compassionate_leave:
                plcUserScheduling.setCompassionateLeave(SCHEDULE_Y);
                break;
            default:
                plcUserScheduling.setSchedulingOther(SCHEDULE_Y);
                plcUserScheduling.setRemake(remark);
                break;
        }

        //全天排班
        if (isHalfDay && scheduleYCount == 1) {
            plcUserScheduling.setScheduling(SCHEDULE_Y);
        }
        return plcUserScheduling;
    }

    /**
     * 加班取消
     * 去掉加班，加上休
     */
    public PlcUserScheduling applyOvertimeCancel(PlcUserScheduling plcUserScheduling) {
        plcUserScheduling.setSchedulingOther(null);
        plcUserScheduling.setRemake(null);
        plcUserScheduling.setSchedulingRest(SCHEDULE_Y);
        return plcUserScheduling;
    }

    /**
     * 请假取消
     * 去掉请假，加上排班
     * 注意加班的情况
     */
    public PlcUserScheduling applyLeaveCancel(PlcUserScheduling plcUserScheduling) {
        plcUserScheduling.setCompassionateLeave(null);
        plcUserScheduling.setAnnualLeave(null);
        plcUserScheduling.setSickLeave(null);
        if(!plcUserScheduling.haveOverTime()){
            plcUserScheduling.setSchedulingOther(null);
            plcUserScheduling.setRemake(null);

        }
        plcUserScheduling.setScheduling(SCHEDULE_Y);
        return plcUserScheduling;
    }

    public Integer convertHalfDayType(String halfDay) {
        return "上半天".equals(halfDay) ? 0 : 1;
    }
}
