package cn.caijiajia.collectionengine.enums;

import lombok.Getter;

/**
 * 特征上线状态
 *
 * @author shijianpeng
 */
@Getter
public enum FeatureTagOnlineStatus {
    /**
     * 上线
     */
    ONLINE("ONLINE", "上线");

    private final String code;
    private final String desc;

    FeatureTagOnlineStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}