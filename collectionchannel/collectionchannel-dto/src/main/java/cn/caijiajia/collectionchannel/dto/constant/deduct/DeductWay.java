package cn.caijiajia.collectionchannel.dto.constant.deduct;

/**
 * 扣款方式
 *
 * @author shijianpeng
 */
public enum DeductWay {
    /**
     * 人工扣款
     */
    MANUAL_DEDUCT("人工扣款"),
    /**
     * 批量扣款
     */
    BATCH_MANUAL_DEDUCT("批量扣款"),
    ;

    private final String msg;

    DeductWay(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}
