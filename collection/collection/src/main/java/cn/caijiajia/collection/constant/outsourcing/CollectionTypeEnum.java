package cn.caijiajia.collection.constant.outsourcing;

/**
 *
 * @author changyong
 * @date 2019/5/7 | 1:53 PM
 *
 * @Description:
 * 外包公司list
 */
public enum CollectionTypeEnum {
    VOICE("语音"),
    MESSAGE("短信"),

    ;

    private String fileName;

    CollectionTypeEnum(String fileName) {
        this.fileName = fileName;
    }

}
