package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 性别
 *
 * @author shijianpeng
 */
@Getter
public enum Sex {
    /**
     * 男
     */
    @ApiModelProperty("男")
    MALE("0", "男"),
    /**
     * 女
     */
    @ApiModelProperty("女")
    FEMALE("1", "女"),
    /**
     * 保密
     */
    @ApiModelProperty("保密")
    UNKNOWN("2", "保密"),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * desc
     */
    private final String desc;

    Sex(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 获取描述
     *
     * @param sex sex
     * @return String
     */
    public static String findDescByCode(String sex) {
        for (Sex item : Sex.values()) {
            if (item.getCode().equals(sex)) {
                return item.getDesc();
            }
        }
        return null;
    }
}
