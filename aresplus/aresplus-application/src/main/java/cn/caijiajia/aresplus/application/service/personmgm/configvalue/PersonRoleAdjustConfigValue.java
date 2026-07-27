package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.role.RoleRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.RoleOperateType;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRole;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description 角色调整
 * @Date 2023/6/8
 */
@Component
@Slf4j
public class PersonRoleAdjustConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserRepository userRepository;
    @Resource
    private RoleRepository roleRepository;

    private String operationType;
    private List<Long> value;

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public List<Long> getValue() {
        return value;
    }

    public void setValue(List<Long> value) {
        this.value = value;
    }

    @Override
    public boolean checkData() {
        if (!checkPersonRoleAdjustEnum(operationType)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
        }
        if (CollectionUtils.isEmpty(value)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        return true;
    }

    @Override
    public Object getPreDataView(Long userId) {
        List<String> allRoleNameByUserId = userRepository.findAllRoleNameByUserId(userId);
        if (CollectionUtils.isEmpty(allRoleNameByUserId)) {
            return null;
        } else {
            return String.join(",", allRoleNameByUserId);
        }
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String operateType = executeValue.getString("operationType");
        RoleOperateType roleOperateType = RoleOperateType.findByCode(operateType);
        if (Objects.isNull(roleOperateType)) {
            log.error("角色变更类型不存在");
            return null;
        }
        JSONArray roleArray = executeValue.getJSONArray("value");
        List<Long> roleList = roleArray.toJavaList(Long.class);
        List<PlcRole> byRoleIds = roleRepository.findByRoleIds(roleList);
        if (!CollectionUtils.isEmpty(byRoleIds)) {
            List<String> collect = byRoleIds.stream().map(o -> o.getRoleName()).collect(Collectors.toList());
            return String.join(",", collect) + "(" + roleOperateType.getDesc() + ")";
        }

        return null;
    }
}
