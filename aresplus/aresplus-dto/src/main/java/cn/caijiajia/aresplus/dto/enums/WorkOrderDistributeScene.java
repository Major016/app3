package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 工单分配场景
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderDistributeScene {
    /**
     * Themis
     */
    THEMIS("THEMIS", ""),
    /**
     * 反委托
     */
    COUNTER_DELEGATION("COUNTER_DELEGATION", ""),
    /**
     * 委外
     */
    OUTER("OUTER", ""),
    /**
     * 投诉处理
     */
    COMPLAINT_DEAL("COMPLAINT_DEAL", ""),
    ;

    private final String code;
    private final String desc;

    WorkOrderDistributeScene(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


}
