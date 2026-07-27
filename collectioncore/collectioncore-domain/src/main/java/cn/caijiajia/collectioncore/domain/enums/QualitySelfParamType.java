package cn.caijiajia.collectioncore.domain.enums;

public enum QualitySelfParamType {
    VOICE("录音"),
    ENUMERATION("枚举"),
    OTHER("其它");

    private String describe;

    QualitySelfParamType(String describe) {
        this.describe = describe;
    }

}
