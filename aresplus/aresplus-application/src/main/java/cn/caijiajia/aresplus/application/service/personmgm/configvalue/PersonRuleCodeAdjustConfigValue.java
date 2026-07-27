package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.rule.RuleCodeRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonRuleCodeAdjustEnum;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRuleCode;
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
 * @Description 规则码资源调整
 * @Date 2023/6/8
 */
@Component
@Slf4j
public class PersonRuleCodeAdjustConfigValue implements PersonMgmConfigValue {
    @Resource
    private UserRepository userRepository;

    @Resource
    private RuleCodeRepository ruleCodeRepository;

    private String operationType;
    private List<String> value;

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public List<String> getValue() {
        return value;
    }

    public void setValue(List<String> value) {
        this.value = value;
    }

    @Override
    public boolean checkData() {
        if (!checkPersonRuleCodeAdjustEnum(operationType)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
        }
        if (PersonRuleCodeAdjustEnum.CUSTOMIZE_ADD.name().equals(operationType) || PersonRuleCodeAdjustEnum.PRE_ADD.name().equals(operationType)) {
            if (CollectionUtils.isEmpty(value)) {
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
            }
        }
        return true;
    }

    @Override
    public Object getPreDataView(Long userId) {
        List<String> allRuleCodeIdByUserId = userRepository.findAllRuleCodeIdByUserId(userId);
        if (!CollectionUtils.isEmpty(allRuleCodeIdByUserId)) {
            return String.join(",", allRuleCodeIdByUserId);
        }
        return null;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String operationType = executeValue.getString("operationType");
        PersonRuleCodeAdjustEnum personRuleCodeAdjustEnum = PersonRuleCodeAdjustEnum.findPersonRuleCodeAdjustEnum(operationType);
        if (PersonRuleCodeAdjustEnum.REMOVE.compareTo(personRuleCodeAdjustEnum) == 0) {
            return personRuleCodeAdjustEnum.getDesc();
        }
        JSONArray ruleCodeList = executeValue.getJSONArray("value");
        List<String> ruleCodes = ruleCodeList.toJavaList(String.class);
        if(CollectionUtils.isEmpty(ruleCodes)){
            return null;
        }
        List<PlcRuleCode> ruleCodeByRuleCodes = ruleCodeRepository.getRuleCodeByRuleCodes(ruleCodes);
        List<String> collect = ruleCodeByRuleCodes.stream().map(item -> item.getRuleCode() + "-" + item.getRuleName()).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(collect)) {
            return String.join(",", collect)+"(追加)";
        }
        return null;
    }
}
