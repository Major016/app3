package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoTypeConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserRepository userRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;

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
        String userType = user.getUserType();
        return constantConfigRepository.findParamNameByCode(userType);
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        if(executeValue != null){
            String value = executeValue.get("value").toString();
            if(StringUtil.isNotEmpty(value)){
               return constantConfigRepository.findParamNameByCode(value);
            }
        }
        return null;
    }
}
