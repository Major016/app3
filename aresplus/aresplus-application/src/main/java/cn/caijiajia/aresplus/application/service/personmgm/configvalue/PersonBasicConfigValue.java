package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
@Component
public class PersonBasicConfigValue implements PersonMgmConfigValue{
    private Object value;

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public boolean checkData() {
        return true;
    }
}
