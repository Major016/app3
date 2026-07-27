package cn.caijiajia.collectionchannel.dto.constant.file;

/**
 * Bpo文件状态
 *
 * @author shijianpeng
 */
public enum BpoFileStatus {
    /**
     * 处理中
     */
    RUNNING("处理中"),
    /**
     * 处理完成
     */
    DONE("处理完成"),
    /**
     * 处理失败
     */
    FAIL("处理失败");

    private final String desc;

    BpoFileStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
