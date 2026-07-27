package cn.fintecher.fplms.service.service.enums;

/**
 * 一键多呼任务状态
 */
public enum MultiCallTaskStatusEnum {

    INIT("初始化"),

    RUNNING("运行中"),
    PAUSED("失败"),
    FINISHED("完成"),
    FAIL("失败")
    ;

    private final String desc;

    MultiCallTaskStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }

}
