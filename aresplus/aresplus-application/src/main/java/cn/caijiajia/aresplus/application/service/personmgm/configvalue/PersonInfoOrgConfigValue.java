package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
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
 * @Description 组织机构
 * @Date 2023/6/19
 */
@Component
@Slf4j
public class PersonInfoOrgConfigValue implements PersonMgmConfigValue {
    @Resource
    private DepartmentRepository departmentRepository;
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
        Long deptId = user.getDeptId();
        String departments = departmentRepository.queryAllRootDepartments(deptId);
        return departments;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String value = executeValue.get("value").toString();
        if (StringUtil.isNotEmpty(value)) {
            Long departmentId = Long.parseLong(value);
            String departments = departmentRepository.queryAllRootDepartments(departmentId);
            return departments;
        }
        return null;
    }


}
