package cn.caijiajia.collection.constant.repair;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xun.wang
 * @description UploadTypeEnum
 * @date 2021/3/10 上午11:05
 */
@Getter
@AllArgsConstructor
public enum UploadTypeEnum {
    MANUAL("手动"),

    AUTO("自动");

    private final String desc;
}
