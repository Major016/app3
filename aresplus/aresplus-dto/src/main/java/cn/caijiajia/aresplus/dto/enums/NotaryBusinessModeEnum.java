package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 公证停催业务模式
 * @author liuyafei
 */
@Getter
public enum NotaryBusinessModeEnum {
    /**
     * 公证停催业务模式
     */
    GUARANTEE("GUARANTEE", "2", "融担"),

    LOAN("LOAN", "1", "直贷"),
    ;

    final String code;
    final String featureValue;
    final String desc;

    NotaryBusinessModeEnum(String code, String featureValue, String desc) {
        this.code = code;
        this.featureValue = featureValue;
        this.desc = desc;
    }

}
