package cn.caijiajia.themis.domain.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * CompanyType
 *
 * @author shijianpeng
 */
@Getter
public enum CompanyType {
    /**
     * 诉讼
     */
    LAWSUIT("LAWSUIT", "诉讼"),
    /**
     * 仲裁
     */
    ARBITRATION("ARBITRATION", "仲裁"),
    /**
     * 资处
     */
    ASSET("ASSET", "资处"),
    ;

    private final String code;
    private final String desc;

    CompanyType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets desc by code.
     *
     * @param code the code
     * @return the desc by code
     */
    public static String getDescByCode(String code) {
        return Optional.ofNullable(getByCode(code)).flatMap(value -> Optional.of(value.getDesc())).orElse(StringUtils.EMPTY);
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static CompanyType getByCode(String code) {
        for (CompanyType value : CompanyType.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
