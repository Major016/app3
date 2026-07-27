package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description  分案系数
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoCaseCoefficientConfigValue implements PersonMgmConfigValue {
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
        return user.getProportion();
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        BigDecimal caseCoefficient = executeValue.getBigDecimal("value");
        return caseCoefficient;
    }
}
