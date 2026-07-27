package cn.caijiajia.collectionengine.enums;

public enum TaskStatusEnum {
    NO_TASK("无任务"),
    SAVED("任务保存中"),
    COMMIT_BY_PASSED_MONTH("上个月之前的任务"),
    COMMIT_BY_CURRENT_MONTH("当前月份的任务"),
    ;
    private String desc;

    TaskStatusEnum(String desc) {
        this.desc = desc;
    }
}
