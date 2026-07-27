package cn.caijiajia.collectioncore.domain.enums;

public enum QualityOrderStatus {
    INIT("初始化"),
    PROCESSING("处理中"),
    FINISHED("已完成");

    private String describe;

    QualityOrderStatus(String describe) {
        this.describe = describe;
    }

}
