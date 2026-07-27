package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.dto.enums.personmgm.AgentAdjust;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 座席号调整
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoAgentAdjustConfigValue implements PersonMgmConfigValue{
    private Object value;

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String adjustType = executeValue.getString("value");
        return AgentAdjust.findDesc(adjustType);
    }
}
