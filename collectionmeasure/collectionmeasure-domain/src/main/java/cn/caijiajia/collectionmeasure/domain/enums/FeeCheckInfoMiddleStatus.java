package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 费用账单中间表状态
 *
 * @author shijianpeng
 */
@Getter
public enum FeeCheckInfoMiddleStatus {
    /**
     * 未生成
     */
    WAIT_GENERATE(0, "未生成"),
    /**
     * 已生成
     */
    GENERATED(1, "已生成"),
    ;

    private final Integer code;
    private final String desc;

    FeeCheckInfoMiddleStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
