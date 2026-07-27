package cn.caijiajia.aresplus.dto.enums;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/19
 */
public enum CaseSwitchTypeEnum {

    OPEN("OPEN","开启"),
    CLOSE("CLOSE","关闭");

    CaseSwitchTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private String code;
    private String desc;

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static CaseSwitchTypeEnum findByCode(String code){
        for (CaseSwitchTypeEnum value : CaseSwitchTypeEnum.values()) {
            if(value.getCode().equals(code)){
                return value;
            }
        }
        return null;
    }

    public static String findDescByCode(String code){
        for (CaseSwitchTypeEnum value : CaseSwitchTypeEnum.values()) {
            if(value.getCode().equals(code)){
                return value.getDesc();
            }
        }
        return null;
    }
}
