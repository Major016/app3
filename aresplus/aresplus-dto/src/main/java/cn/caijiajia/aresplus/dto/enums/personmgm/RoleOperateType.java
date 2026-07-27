package cn.caijiajia.aresplus.dto.enums.personmgm;

import io.swagger.annotations.ApiModelProperty;

public enum RoleOperateType {
    //添加
    @ApiModelProperty("添加")
    ADD("ADD", "追加"),
    //覆盖
    @ApiModelProperty("覆盖")
    COVER("COVER", "覆盖"),
    //移除
    @ApiModelProperty("删除")
    DELETE("DELETE", "删除");

    private final String code;
    private final String desc;


    RoleOperateType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {return desc;}

    public static RoleOperateType findByCode( String code){
        for (RoleOperateType value : RoleOperateType.values()) {
            if(value.getCode().equals(code)){
                return value;
            }
        }
        return null;
    }


}
