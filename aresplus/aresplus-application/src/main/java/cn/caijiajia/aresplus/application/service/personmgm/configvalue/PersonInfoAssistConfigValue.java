package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 座席辅助类型
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoAssistConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserRepository userRepository;

    private Object value;

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public Object getPreDataView(Long userId) {
        PlcUser user = userRepository.findById(userId);
        String callAssistType = user.getCallAssistType();
        return CallAssistType.findDescByCode(callAssistType);
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String value = executeValue.getString("value");
        return CallAssistType.findDescByCode(value);
    }
}
