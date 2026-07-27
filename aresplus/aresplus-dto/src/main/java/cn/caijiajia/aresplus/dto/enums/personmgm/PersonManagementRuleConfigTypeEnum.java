package cn.caijiajia.aresplus.dto.enums.personmgm;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * @Author dengyuanshuai
 * @Description 人员管理自动化规则类型
 * @Date 2023/5/18
 */
public enum PersonManagementRuleConfigTypeEnum {
    /**
     * 人员信息调整
     */
    PERSON("人员信息调整"),
    /**
     * 排班调整
     */
    SCHEDULE("排班调整")
    ;
    private String desc;

    PersonManagementRuleConfigTypeEnum(String desc) {
        this.desc = desc;
    }
    public static String findDescByType(String type){
        for (PersonManagementRuleConfigTypeEnum value : PersonManagementRuleConfigTypeEnum.values()) {
            if(value.name().equals(type)){
                return value.desc;
            }
        }
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_RULE_CONFIG_TYPE_ENUM_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_RULE_CONFIG_TYPE_ENUM_ERROR_MAG);
    }

}
