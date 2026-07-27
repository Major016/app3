package cn.caijiajia.textengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 机器人与模型关系类型
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@Getter
public enum RobotRelationModelType {

    /**
     * 开场白
     */
    GREETING("开场白"),

    /**
     * 意图
     */
    INTENT("意图"),

    /**
     * 对话
     */
    DIALOGUE("对话");

    private final String desc;
}
