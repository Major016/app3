package cn.caijiajia.collectionchannel.infrastructure.enums.mydc;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * FileName: StagePlanStatus
 *
 * @description: 分期还款状态枚举
 */
@Getter
public enum StagePlanStatus {
    CREATED("放款中",0, "EE9D47"),
    LENDING("还款中", 1, "46A1CF"),
    THIRD_PAYING("还款中", 2, "46A1CF"),
    PAY_OFF("已结清", 3, "BBC0CA"),
    FAILED("已失败", 4, "EE5947"),
    WRITING_OFF("核销处理中", 5, ""),
    WRITE_OFF("核销", 6, ""),
    SOLD("出让",7, "");

    private final String describe;
    private final String color;
    private final Integer code;

    StagePlanStatus(String describe, Integer code, String color) {
        this.describe = describe;
        this.color = color;
        this.code = code;
    }
}
