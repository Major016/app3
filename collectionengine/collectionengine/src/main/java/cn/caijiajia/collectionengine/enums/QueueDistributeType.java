package cn.caijiajia.collectionengine.enums;

/**
 * 出勤分案情况
 */
public enum QueueDistributeType {
   //1-出勤分案 2-全月分案 3-全月不分案

    ONE("出勤分案", 1),

    TWO("全月分案", 2),

    THREE("全月不分案", 3),
    ;

    String msg;

    Integer code;

    QueueDistributeType(String msg, Integer code) {
        this.msg = msg;
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public Integer getCode() {
        return code;
    }

    public static QueueDistributeType findQueueDistributeType(String msg){
        switch (msg) {
            case "出勤分案":
                return ONE;
            case "全月分案":
                return TWO;
            case "全月不分案":
                return THREE;
            default:
                return null;
        }
    }

}
