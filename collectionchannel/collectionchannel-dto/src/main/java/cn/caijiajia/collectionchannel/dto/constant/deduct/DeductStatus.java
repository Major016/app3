package cn.caijiajia.collectionchannel.dto.constant.deduct;

/**
 * 扣款状态
 *
 * @author shijianpeng
 */
public enum DeductStatus {
    /**
     * 处理中
     */
    PROCESSING("处理中"),
    SUCCESS("成功"),
    PART_SUCCESS("部分成功"),
    FAILURE("失败");

    private final String msg;

    DeductStatus(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}
