package cn.caijiajia.aresplus.application.service.personmgm.revertJson;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleOvertimeApplicationConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleSingleShiftConfigValue;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Component
public class OverTimeRevertJsonConfigValue implements RevertJsonConfigValue{

    @Resource
    private UserRepository userRepository;

    @Override
    public PersonSchedulingExcelModel revertJson(String json) {
        ScheduleOvertimeApplicationConfigValue scheduleConfigValue = JSON.parseObject(json, ScheduleOvertimeApplicationConfigValue.class);

        String firstParse = sdf.format(scheduleConfigValue.getStartDate());
        String secondParse = sdf.format(scheduleConfigValue.getEndDate());

        Long userId = scheduleConfigValue .getUserId();
        PlcUser user = userRepository.findById(userId);


        PersonSchedulingExcelModel personSchedulingExcelModel = new PersonSchedulingExcelModel();
        personSchedulingExcelModel.setFirstPerson(user.getRealName());
        personSchedulingExcelModel.setFirstSchedulingDate(firstParse);
        personSchedulingExcelModel.setSecondSchedulingDate(secondParse);
        personSchedulingExcelModel.setFirstHalfDay(scheduleConfigValue.getStartDateType().equals(0)? "上半天": "下半天");
        personSchedulingExcelModel.setSecondHalfDay(scheduleConfigValue.getEndDateType().equals(0)? "上半天": "下半天");
        personSchedulingExcelModel.setSecondPartScheduling(scheduleConfigValue.getPartScheduling());

        return personSchedulingExcelModel;
    }
}
