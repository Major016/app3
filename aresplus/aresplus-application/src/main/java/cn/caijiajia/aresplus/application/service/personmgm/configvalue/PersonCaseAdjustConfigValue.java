package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonCaseAdjustEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 案件调整
 * @Date 2023/6/8
 */
@Component
@Slf4j
public class PersonCaseAdjustConfigValue  implements PersonMgmConfigValue{
    private String value;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public boolean checkData() {
        if(!checkPersonCaseAdjustEnum(value)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
        }
        return true;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String caseAdjustType = executeValue.getString("value");
        return PersonCaseAdjustEnum.findDesc(caseAdjustType);
    }
}
