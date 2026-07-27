package cn.caijiajia.collectioncore.domain.enums;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 14:55
 */
public enum AiCallStopStatus {

    SUCCESS("SUCCESS","停催成功"),
    FAIL("FAIL","停催失败"),
    CANCELING("CANCELING","取消中");


    private String field;
    private String desc;

    AiCallStopStatus(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }
}
