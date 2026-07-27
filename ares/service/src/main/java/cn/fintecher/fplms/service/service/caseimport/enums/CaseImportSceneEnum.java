package cn.fintecher.fplms.service.service.caseimport.enums;

/**
 * 案件导入场景枚举
 */
public enum CaseImportSceneEnum {
    AI("AI", "ai呼叫案件导入"),
    AIPLANT("AIPLANT", "智催平台案件导入"),
    REAL_TIME("REAL_TIME", "实时转人工");

    private String code;
    private String desc;

    CaseImportSceneEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


}
