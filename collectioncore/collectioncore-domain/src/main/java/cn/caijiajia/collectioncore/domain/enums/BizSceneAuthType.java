package cn.caijiajia.collectioncore.domain.enums;

public enum BizSceneAuthType {
    CLASSIFY("违规分类"),
    ILLEGAL_ITEM("违规项"),
    PARAM("自定义参数");

    private String describe;

    BizSceneAuthType(String describe) {
        this.describe = describe;
    }

}
