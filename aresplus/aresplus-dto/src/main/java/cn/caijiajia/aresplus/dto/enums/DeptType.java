package cn.caijiajia.aresplus.dto.enums;

/**
 * @Description: 经办类型
 */
public enum DeptType implements EnumMessage {

    TEL("TEL", "电催"),

    OUTER("OUTER", "委外"),

    ;


    String code;
    String name;

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    DeptType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
