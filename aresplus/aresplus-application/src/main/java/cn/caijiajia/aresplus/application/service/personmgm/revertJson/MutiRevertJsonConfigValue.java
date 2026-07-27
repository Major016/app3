package cn.caijiajia.aresplus.application.service.personmgm.revertJson;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleMultipleShiftConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleSingleShiftConfigValue;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class MutiRevertJsonConfigValue implements RevertJsonConfigValue{

    @Resource
    private UserRepository userRepository;

    @Override
    public PersonSchedulingExcelModel revertJson(String json) {
        ScheduleMultipleShiftConfigValue scheduleSingleShiftConfigValue = JSON.parseObject(json, ScheduleMultipleShiftConfigValue.class);

        String firstParse = sdf.format(scheduleSingleShiftConfigValue.getSchedulingDate1());
        String secondParse = sdf.format(scheduleSingleShiftConfigValue.getSchedulingDate2());

        Long userId1 = scheduleSingleShiftConfigValue.getUserId1();
        Long userId2 = scheduleSingleShiftConfigValue.getUserId2();
        PlcUser user1 = userRepository.findById(userId1);
        PlcUser user2 = userRepository.findById(userId2);


        PersonSchedulingExcelModel personSchedulingExcelModel = new PersonSchedulingExcelModel();
        personSchedulingExcelModel.setFirstPerson(user1.getRealName());
        personSchedulingExcelModel.setSecondPerson(user2.getRealName());
        personSchedulingExcelModel.setFirstSchedulingDate(firstParse);
        personSchedulingExcelModel.setSecondSchedulingDate(secondParse);

        return personSchedulingExcelModel;
    }
}
