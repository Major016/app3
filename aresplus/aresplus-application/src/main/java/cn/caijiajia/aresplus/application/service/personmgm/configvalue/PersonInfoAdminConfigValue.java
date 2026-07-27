package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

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
 * @Description 是否管理员
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoAdminConfigValue implements PersonMgmConfigValue {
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
        Short isAdmin = user.getIsAdmin();
        return isAdmin == 1 ? "是" : "否";
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String value = executeValue.getString("value");
        if (StringUtil.isNotEmpty(value)) {
            return value.equals("OPEN") ? "是" : "否";
        }

        return null;
    }
}
