package cn.caijiajia.aresplus.application.service.personmgm.revertJson;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ScheduleSingleShiftConfigValue;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Component
public class SingleRevertJsonConfigValue implements RevertJsonConfigValue{

    @Resource
    private UserRepository userRepository;

    @Override
    public PersonSchedulingExcelModel revertJson(String json) {
        ScheduleSingleShiftConfigValue scheduleSingleShiftConfigValue = JSON.parseObject(json, ScheduleSingleShiftConfigValue.class);

        String firstParse = sdf.format(scheduleSingleShiftConfigValue.getSchedulingDate1());
        String secondParse = sdf.format(scheduleSingleShiftConfigValue.getSchedulingDate2());

        Long userId = scheduleSingleShiftConfigValue.getUserId();
        PlcUser user = userRepository.findById(userId);


        PersonSchedulingExcelModel personSchedulingExcelModel = new PersonSchedulingExcelModel();
        personSchedulingExcelModel.setFirstPerson(user.getRealName());
        personSchedulingExcelModel.setFirstSchedulingDate(firstParse);
        personSchedulingExcelModel.setSecondSchedulingDate(secondParse);

        return personSchedulingExcelModel;
    }
}
