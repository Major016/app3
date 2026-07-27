package cn.caijiajia.collectionengine.enums;

/**
 * @Author dengyuanshuai
 * @Description 自动分案推送处理状态
 * @Date 2022/12/19
 */
public enum AutoDistributePushStatusEnum {
    /**
     * 可分案
     */
    READY("可分案"),
    /**
     * 分案中
     */
    RUNING("分案中"),
    /**
     * 分案完成
     */
    DONE("分案完成"),
    ;

    private final String desc;

    AutoDistributePushStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}
