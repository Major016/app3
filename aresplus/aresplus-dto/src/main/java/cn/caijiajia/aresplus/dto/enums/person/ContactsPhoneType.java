package cn.caijiajia.aresplus.dto.enums.person;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 联系人电话类型
 */
@Getter
public enum ContactsPhoneType  {
    //手机
    @ApiModelProperty("手机")
    MOBILE("MOBILE", "手机"),
    @ApiModelProperty("住宅电话")
    HOME_PHONE("HOME_PHONE", "住宅电话"),
    @ApiModelProperty("单位电话")
    OFFICE_PHONE("OFFICE_PHONE", "单位电话"),
    ;

    private final String code;
    private final String desc;

    ContactsPhoneType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
