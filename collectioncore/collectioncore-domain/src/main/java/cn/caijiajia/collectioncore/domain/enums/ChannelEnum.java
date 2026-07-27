package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * 供应商渠道枚举
 * @author xiongzixuan.
 * @date 2021/9/25.
 */
@Getter
public enum ChannelEnum {

    /**
     * 奥创供应商
     */
    AO_CHUANG("aochuang");

    private String desc;

    ChannelEnum(String desc) {
        this.desc = desc;
    }
}
