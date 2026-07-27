package cn.caijiajia.aresplus.application.service.personmgm.revertJson;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleLeaveApplicationConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleOvertimeApplicationConfigValue;
import cn.caijiajia.aresplus.dto.enums.personmgm.LeaveTypeEnum;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class LeaveRevertJsonConfigValue implements RevertJsonConfigValue {

    @Resource
    private UserRepository userRepository;

    @Override
    public PersonSchedulingExcelModel revertJson(String json) {
        ScheduleLeaveApplicationConfigValue scheduleConfigValue = JSON.parseObject(json, ScheduleLeaveApplicationConfigValue.class);

        String firstParse = sdf.format(scheduleConfigValue.getStartDate());
        String secondParse = sdf.format(scheduleConfigValue.getEndDate());

        String leaveType = scheduleConfigValue.getLeaveType();
        LeaveTypeEnum leaveTypeEnum = LeaveTypeEnum.findEnumByName(leaveType);
        String scheduleStatus = null;
        if(Objects.nonNull(leaveTypeEnum)){
            if (LeaveTypeEnum.scheduling_other.compareTo(leaveTypeEnum) == 0) {
                scheduleStatus = scheduleConfigValue.getRemake();
            } else {
                scheduleStatus = leaveTypeEnum.getDesc();
            }
        }


        Long userId = scheduleConfigValue.getUserId();
        PlcUser user = userRepository.findById(userId);


        PersonSchedulingExcelModel personSchedulingExcelModel = new PersonSchedulingExcelModel();
        personSchedulingExcelModel.setFirstPerson(user.getRealName());
        personSchedulingExcelModel.setFirstSchedulingDate(firstParse);
        personSchedulingExcelModel.setFirstHalfDay(scheduleConfigValue.getStartDateType().equals(0) ? "上半天" : "下半天");
        personSchedulingExcelModel.setSecondHalfDay(scheduleConfigValue.getEndDateType().equals(0) ? "上半天" : "下半天");
        personSchedulingExcelModel.setSecondSchedulingDate(secondParse);
        personSchedulingExcelModel.setSecondPartScheduling(scheduleConfigValue.getPartScheduling());
        personSchedulingExcelModel.setSecondScheduleStatus(Objects.isNull(scheduleStatus) ? "/": scheduleStatus);

        return personSchedulingExcelModel;
    }
}
