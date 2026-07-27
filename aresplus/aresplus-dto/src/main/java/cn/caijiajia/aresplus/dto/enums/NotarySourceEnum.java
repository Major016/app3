package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
 * 公证来源
 */
public enum NotarySourceEnum {

    SHUHE("SHUHE", "数禾"),
    SUYUAN("SUYUAN", "速猿"),
    ;

    private String type;
    private String desc;

    NotarySourceEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }


}
