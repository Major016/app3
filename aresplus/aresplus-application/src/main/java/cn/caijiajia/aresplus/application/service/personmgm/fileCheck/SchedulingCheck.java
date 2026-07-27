package cn.caijiajia.aresplus.application.service.personmgm.fileCheck;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public interface SchedulingCheck {

    List<String> checkModel(List<PersonSchedulingExcelModel> personSchedulingExcelModels, Map<String, PlcUser> userMap,List<Long> limitUserIdByDataAuth, Long configId);
}
