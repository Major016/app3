package cn.caijiajia.collectionchannel.dto.constant.file;

/**
 * BpoJob类型
 *
 * @author shijianpeng
 */
public enum BpoJobType {
    /**
     * BPO文件上传
     */
    BPO_UPLOAD("BPO文件上传");

    private final String desc;

    BpoJobType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
