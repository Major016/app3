package cn.caijiajia.collectioncore.domain.enums.aibot;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 机器人关联类型
 *
 * @author ouguobao
 * @description 机器人关联类型
 * @date 2026-04-27 14:13
 */
@Getter
@AllArgsConstructor
public enum AiBotRelationTypeEnum {
    BOTTOM_TAG("底部标签"),
    KNOWLEDGE("知识配置")
    ;

    private final String desc;
}
