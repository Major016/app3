package cn.caijiajia.aresjob.service.personmanage;

import cn.caijiajia.aresjob.ares.domain.PlcUserScheduling;
import cn.caijiajia.aresjob.ares.domain.PlcUserSchedulingExample;
import cn.caijiajia.aresjob.ares.mapper.PlcUserSchedulingMapper;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.personMgm.LeaveTypeEnum;
import cn.caijiajia.aresjob.repository.UserRepository;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.caijiajia.aresjob.enums.ErrorResponseConstant.*;
import static cn.caijiajia.aresjob.util.DateUtil.YMD2;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/16
 */
@Service
@Slf4j
public class ScheduleChangeService implements ApplicationContextAware {
    private ApplicationContext applicationContext;
    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;
    @Autowired
    public AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private UserRepository userRepository;

    /**
     * 25  单人换班
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void scheduleSingleShift(Long userId, String schedulingDate1, String schedulingDate2) throws ParseException {
        Date date1 = DateUtil.convert2Date(schedulingDate1, YMD2);
        Date date2 = DateUtil.convert2Date(schedulingDate2, YMD2);
        PlcUserSchedulingExample plcUserSchedulingExample = new PlcUserSchedulingExample();
        plcUserSchedulingExample.createCriteria()
                .andUserIdEqualTo(userId)
                .andSchedulingDateIn(Stream.of(date1, date2).collect(Collectors.toList()));
        List<PlcUserScheduling> plcUserSchedulings = plcUserSchedulingMapper.selectByExample(plcUserSchedulingExample);
        if (CollectionUtils.isEmpty(plcUserSchedulings) || plcUserSchedulings.size() != 2) {
            log.error("不存在班表内容");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        PlcUserScheduling plcUserScheduling1 = plcUserSchedulings.get(0);
        PlcUserScheduling plcUserScheduling2 = plcUserSchedulings.get(1);
        Date schedulingDate = plcUserScheduling1.getSchedulingDate();
        plcUserScheduling1.setSchedulingDate(plcUserScheduling2.getSchedulingDate());
        plcUserScheduling2.setSchedulingDate(schedulingDate);
        plcUserScheduling1.setUpdatedAt(new Date());
        plcUserScheduling2.setUpdatedAt(new Date());
        plcUserSchedulingMapper.updateByPrimaryKeySelective(plcUserScheduling1);
        plcUserSchedulingMapper.updateByPrimaryKeySelective(plcUserScheduling2);
    }

    /**
     * 26 多人换班
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void scheduleMultipleShift(Long userId1, String schedulingDate1, Long userId2, String schedulingDate2) throws ParseException {
        Date date1 = DateUtil.convert2Date(schedulingDate1, YMD2);
        Date date2 = DateUtil.convert2Date(schedulingDate2, YMD2);

        PlcUserSchedulingExample plcUserSchedulingExample = new PlcUserSchedulingExample();
        plcUserSchedulingExample.createCriteria()
                .andUserIdEqualTo(userId1)
                .andSchedulingDateEqualTo(date1);
        List<PlcUserScheduling> plcUserSchedulings1 = plcUserSchedulingMapper.selectByExample(plcUserSchedulingExample);

        PlcUserSchedulingExample plcUserSchedulingExample2 = new PlcUserSchedulingExample();
        plcUserSchedulingExample2.createCriteria()
                .andUserIdEqualTo(userId2)
                .andSchedulingDateEqualTo(date2);
        List<PlcUserScheduling> plcUserSchedulings2 = plcUserSchedulingMapper.selectByExample(plcUserSchedulingExample2);

        if (CollectionUtils.isEmpty(plcUserSchedulings1) || CollectionUtils.isEmpty(plcUserSchedulings2)) {
            log.error("不存在班表内容");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        PlcUserScheduling plcUserScheduling1 = plcUserSchedulings1.get(0);
        PlcUserScheduling plcUserScheduling2 = plcUserSchedulings2.get(0);
        plcUserScheduling1.setUserId(userId2);
        plcUserScheduling1.setSchedulingDate(date2);
        plcUserScheduling2.setUserId(userId1);
        plcUserScheduling2.setSchedulingDate(date1);
        plcUserSchedulingMapper.updateByPrimaryKeySelective(plcUserScheduling1);
        plcUserSchedulingMapper.updateByPrimaryKeySelective(plcUserScheduling2);
    }


    /**
     * 27 加班
     */
    public void scheduleOvertimeApplication(Long userId, String startDateStr, Integer startDateType, String endDateStr, Integer endDateType, String partScheduling) throws ParseException {
        Date startDate = DateUtil.convert2Date(startDateStr, YMD2);
        Date endDate = DateUtil.convert2Date(endDateStr, YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        //校验原始班表状态
        checkApplyOvertime(schedulingByUserIdInRange);
        //执行
        Set<Date> halfDaySet = getHalfDaySet(startDate, startDateType, endDate, endDateType);
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                applyOvertime(plcUserScheduling, true);
            } else {
                applyOvertime(plcUserScheduling, false);
            }
            plcUserScheduling.setPartScheduling(partScheduling);
        }
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    /**
     * 28 请假
     */
    public void scheduleLeaveApplication(Long userId, String startDateStr, Integer startDateType, String endDateStr, Integer endDateType, String partScheduling, String leaveType, String remark) throws ParseException {
        Date startDate = DateUtil.convert2Date(startDateStr, YMD2);
        Date endDate = DateUtil.convert2Date(endDateStr, YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);
        }
        //校验原始班表状态
        checkApplyLeave(schedulingByUserIdInRange);
        //执行
        Set<Date> halfDaySet = getHalfDaySet(startDate, startDateType, endDate, endDateType);
        LeaveTypeEnum leaveTypeEnum = LeaveTypeEnum.findEnumByCode(leaveType);
        if(Objects.isNull(leaveTypeEnum)){
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_MSG);
        }
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                applyLeave(plcUserScheduling, true, leaveTypeEnum, remark);
            } else {
                applyLeave(plcUserScheduling, false, leaveTypeEnum, remark);
            }
            plcUserScheduling.setPartScheduling(partScheduling);
        }
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    /**
     * 29 加班取消
     */
    public void scheduleOvertimeCancel(Long userId, String startDateStr, String endDateStr, String partScheduling) throws ParseException {
        Date startDate = DateUtil.convert2Date(startDateStr, YMD2);
        Date endDate = DateUtil.convert2Date(endDateStr, YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

        }
        //校验原始班表状态
        checkApplyOvertimeCancel(schedulingByUserIdInRange);

        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            applyOvertimeCancel(plcUserScheduling);
            plcUserScheduling.setPartScheduling(partScheduling);
        }
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    /**
     * 30 请假取消
     */
    public void scheduleLeaveCancel(Long userId, String startDateStr, String endDateStr, String partScheduling) throws ParseException {
        Date startDate = DateUtil.convert2Date(startDateStr, YMD2);
        Date endDate = DateUtil.convert2Date(endDateStr, YMD2);
        List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
        int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
        if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
            log.error("班表内容为空");
            throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

        }
        //校验原始班表状态
        checkApplyLeaveCancel(schedulingByUserIdInRange);
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            applyLeaveCancel(plcUserScheduling);
            plcUserScheduling.setPartScheduling(partScheduling);
        }
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    /**
     * 31 批量单人换班
     */
    public void scheduleSingleShiftBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userIdByUserName = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userIdByUserName)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            scheduleSingleShift(userIdByUserName, firstSchedulingDate, secondSchedulingDate);
        }
    }

    /**
     * 32 批量多人换班
     */
    public void scheduleMultipleShiftBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {

            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String secondPerson = personSchedulingExcelModel.getSecondPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId1 = userRepository.findUserIdByUserName(firstPerson);
            Long userId2 = userRepository.findUserIdByUserName(secondPerson);
            if (Objects.isNull(userId1) || Objects.isNull(userId2)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            scheduleMultipleShift(userId1, firstSchedulingDate, userId2, secondSchedulingDate);
        }
    }

    /**
     * 33 批量加班申请
     */
    public void scheduleOvertimeApplicationBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        //原始班表整体check
        List<PlcUserScheduling> allSchedulingList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
            if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
                log.error("班表内容为空");
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

            }
            allSchedulingList.addAll(schedulingByUserIdInRange);
        }
        checkApplyOvertime(allSchedulingList);
        // 执行
        List<PlcUserScheduling> allSchedulingUpdatedList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String firstHalfDay = personSchedulingExcelModel.getFirstHalfDay();
            String secondHalfDay = personSchedulingExcelModel.getSecondHalfDay();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            if (Objects.isNull(userId)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            Set<Date> halfDaySet = getHalfDaySet(startDate, convertHalfDayType(firstHalfDay), endDate, convertHalfDayType(secondHalfDay));
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
                if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                    applyOvertime(plcUserScheduling, true);
                } else {
                    applyOvertime(plcUserScheduling, false);
                }
                plcUserScheduling.setPartScheduling(secondPartScheduling);
            }
            allSchedulingUpdatedList.addAll(schedulingByUserIdInRange);
        }

        for (PlcUserScheduling plcUserScheduling : allSchedulingUpdatedList) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }

    }

    /**
     * 34 批量请假申请
     */
    public void scheduleLeaveApplicationBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        //原始班表整体check
        List<PlcUserScheduling> allSchedulingList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
            if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
                log.error("班表内容为空");
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

            }
            allSchedulingList.addAll(schedulingByUserIdInRange);
        }
        checkApplyLeave(allSchedulingList);

        //执行
        List<PlcUserScheduling> allSchedulingUpdatedList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String firstHalfDay = personSchedulingExcelModel.getFirstHalfDay();
            String secondHalfDay = personSchedulingExcelModel.getSecondHalfDay();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            String secondScheduleStatus = personSchedulingExcelModel.getSecondScheduleStatus();
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userId)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            Set<Date> halfDaySet = getHalfDaySet(startDate, convertHalfDayType(firstHalfDay), endDate, convertHalfDayType(secondHalfDay));
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            LeaveTypeEnum leaveType = LeaveTypeEnum.findEnumByDesc(secondScheduleStatus);
            if(Objects.isNull(leaveType)){
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_MSG);
            }
            for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
                if (halfDaySet.contains(plcUserScheduling.getSchedulingDate())) {
                    applyLeave(plcUserScheduling, true, leaveType, secondScheduleStatus);
                } else {
                    applyLeave(plcUserScheduling, false, leaveType, secondScheduleStatus);
                }
                plcUserScheduling.setPartScheduling(secondPartScheduling);
            }
            allSchedulingUpdatedList.addAll(schedulingByUserIdInRange);
        }

        for (PlcUserScheduling plcUserScheduling : allSchedulingUpdatedList) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    /**
     * 35 批量加班取消
     */
    public void scheduleOvertimeCancelBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        //原始班表整体check
        List<PlcUserScheduling> allSchedulingList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
            if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
                log.error("班表内容为空");
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

            }
            allSchedulingList.addAll(schedulingByUserIdInRange);
        }
        checkApplyOvertimeCancel(allSchedulingList);

        //执行
        List<PlcUserScheduling> allSchedulingUpdatedList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userId)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
                applyOvertimeCancel(plcUserScheduling);
                plcUserScheduling.setPartScheduling(secondPartScheduling);
            }
            allSchedulingUpdatedList.addAll(schedulingByUserIdInRange);
        }

        for (PlcUserScheduling plcUserScheduling : allSchedulingUpdatedList) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }


    /**
     * 36 批量请假取消
     */
    public void scheduleLeaveCancelBatch(JSONObject jsonObject, String itemCode) throws ParseException {
        List<PersonSchedulingExcelModel> scheduleExcelModel = getScheduleExcelModel(jsonObject, itemCode);
        if (CollectionUtils.isEmpty(scheduleExcelModel)) {
            return;
        }
        //原始班表整体check
        List<PlcUserScheduling> allSchedulingList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            int daysBetween = DateUtil.daysBetween(startDate, endDate) + 1;
            if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size()!=daysBetween) {
                log.error("班表内容为空");
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG);

            }
            allSchedulingList.addAll(schedulingByUserIdInRange);
        }
        checkApplyLeaveCancel(allSchedulingList);
        //执行
        List<PlcUserScheduling> allSchedulingUpdatedList = new ArrayList<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstSchedulingDate = personSchedulingExcelModel.getFirstSchedulingDate();
            String secondSchedulingDate = personSchedulingExcelModel.getSecondSchedulingDate();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            Long userId = userRepository.findUserIdByUserName(firstPerson);
            if (Objects.isNull(userId)) {
                throw new CjjClientException(PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE,PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
            }
            Date startDate = DateUtil.convert2Date(firstSchedulingDate, YMD2);
            Date endDate = DateUtil.convert2Date(secondSchedulingDate, YMD2);
            List<PlcUserScheduling> schedulingByUserIdInRange = plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
            for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
                applyLeaveCancel(plcUserScheduling);
                plcUserScheduling.setPartScheduling(secondPartScheduling);
            }
            allSchedulingUpdatedList.addAll(schedulingByUserIdInRange);
        }

        for (PlcUserScheduling plcUserScheduling : allSchedulingUpdatedList) {
            plcUserSchedulingMapper.updateByPrimaryKey(plcUserScheduling);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 给发起调用来解析 Excel 信息用的方法
     * 班表调整场景6种
     *
     * @param jsonObject
     * @param itemCode
     * @return
     * @throws Exception
     */
    public List<PersonSchedulingExcelModel> getScheduleExcelModel(JSONObject jsonObject, String itemCode) {
        String bucketName = jsonObject.getString("bucketName");
        String fileName = jsonObject.getString("fileName");
        String folder = jsonObject.getString("folder");
        List<PersonSchedulingExcelModel> scheduleExcelModel = aresPlusFeignClient.getScheduleExcelModel(bucketName, folder, fileName, itemCode);
        return scheduleExcelModel;
    }

    public Integer convertHalfDayType(String halfDay) {
        return "上半天".equals(halfDay) ? 0 : 1;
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
        plcUserScheduling.setSchedulingOther(Constants.SCHEDULE_Y);
        plcUserScheduling.setRemake(Constants.SCHEDULE_OVER_TIME_REMARK);
        // 全天休 请假半天
        if (isHalfDay && scheduleYCount == 1) {
            plcUserScheduling.setSchedulingRest(Constants.SCHEDULE_Y);
        }
        return plcUserScheduling;
    }

    /**
     * 加班check
     */
    public boolean checkApplyOvertime(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if (!checkApplyOvertimeOne(plcUserScheduling)) {
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }

    /**
     * 加班check
     * 1.半天休半天班
     * 2.全天休
     * 3.半天休半天加班
     * = 有休且无假期
     */
    public boolean checkApplyOvertimeOne(PlcUserScheduling plcUserScheduling) {
        if (!plcUserScheduling.haveSchedulingRest()) {
            return false;
        }
        if (!plcUserScheduling.haveLeave()) {
            return true;
        }
        return false;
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
                plcUserScheduling.setSickLeave(Constants.SCHEDULE_Y);
                break;
            case annual_leave:
                plcUserScheduling.setAnnualLeave(Constants.SCHEDULE_Y);
                break;
            case compassionate_leave:
                plcUserScheduling.setCompassionateLeave(Constants.SCHEDULE_Y);
                break;
            default:
                if (Constants.SCHEDULE_OVER_TIME_REMARK.equals(remark)) {
                    throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_ERROR_CODE, PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_ERROR_MSG);
                }
                plcUserScheduling.setSchedulingOther(Constants.SCHEDULE_Y);
                plcUserScheduling.setRemake(remark);
                break;
        }

        //全天排班
        if (isHalfDay && scheduleYCount == 1) {
            plcUserScheduling.setScheduling(Constants.SCHEDULE_Y);
        }
        return plcUserScheduling;
    }

    /**
     * 请假 check
     */
    public boolean checkApplyLeave(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if (!checkApplyLeaveOne(plcUserScheduling)) {
               throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_CODE,PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }

    /**
     * 请假 check
     * 有排班并且无加班
     */
    public boolean checkApplyLeaveOne(PlcUserScheduling plcUserScheduling) {
        if (!plcUserScheduling.haveScheduling()) {
            return false;
        }
        if (!plcUserScheduling.haveOverTime()) {
            return true;
        }
        return false;
    }

    /**
     * 加班取消
     * 去掉加班，加上休
     */
    public PlcUserScheduling applyOvertimeCancel(PlcUserScheduling plcUserScheduling) {
        plcUserScheduling.setSchedulingOther(null);
        plcUserScheduling.setRemake(null);
        plcUserScheduling.setSchedulingRest(Constants.SCHEDULE_Y);
        return plcUserScheduling;
    }

    /**
     * 加班取消check
     */
    public boolean checkApplyOvertimeCancel(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if(!plcUserScheduling.haveOverTime()){
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_CODE,PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }


    /**
     * 请假取消
     * 去掉请假，加上排班
     */
    public PlcUserScheduling applyLeaveCancel(PlcUserScheduling plcUserScheduling) {
        plcUserScheduling.setCompassionateLeave(null);
        plcUserScheduling.setAnnualLeave(null);
        plcUserScheduling.setSickLeave(null);
        if(!plcUserScheduling.haveOverTime()){
            plcUserScheduling.setSchedulingOther(null);
            plcUserScheduling.setRemake(null);

        }
        plcUserScheduling.setScheduling(Constants.SCHEDULE_Y);
        return plcUserScheduling;
    }

    /**
     * 请假取消check
     */
    public boolean checkApplyLeaveCancel(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if(!plcUserScheduling.haveLeave()){
                throw new CjjClientException(PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_CODE,PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }

}
