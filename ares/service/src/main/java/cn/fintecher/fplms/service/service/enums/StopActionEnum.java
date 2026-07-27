package cn.fintecher.fplms.service.service.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

public enum StopActionEnum {
    STOP("STOP", "停催"),
    STOP_MODIFY("STOP_MODIFY", "修改停催到期日"),
    STOP_REMOVE("STOP_REMOVE", "人工解除停催"),
    STOP_REMOVE_AUTO("STOP_REMOVE_AUTO", "自动解除停催");
    private String action;
    private String desc;

    StopActionEnum(String action, String desc) {
        this.action = action;
        this.desc = desc;
    }

    public String getAction() {
        return action;
    }

    public String getDesc() {
        return desc;
    }

    public static StopActionEnum findByAction(String action) {
        for (StopActionEnum e : StopActionEnum.values()) {
            if (Objects.equals(e.getAction(), action)) {
                return e;
            }
        }
        throw new CjjClientException(500, "不存在的动作");

    }
}
