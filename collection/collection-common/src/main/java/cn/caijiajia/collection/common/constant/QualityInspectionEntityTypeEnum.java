package cn.caijiajia.collection.common.constant;

import lombok.Getter;

/**
 * @author xiongzixuan.
 * @date 2021/4/9.
 */
@Getter
public enum QualityInspectionEntityTypeEnum {

    B("加分项"),G("扣分项"),O("其他项");

    private String desc;

    QualityInspectionEntityTypeEnum(String desc) {
        this.desc = desc;
    }
}
