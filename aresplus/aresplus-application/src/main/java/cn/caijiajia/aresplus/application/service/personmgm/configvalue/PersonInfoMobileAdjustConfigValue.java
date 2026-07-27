package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.dto.enums.personmgm.AgentAdjust;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoMobileAdjustConfigValue implements PersonMgmConfigValue{
    private Object value;

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {

        return "手机账号移除";
    }
}
