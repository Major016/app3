package cn.caijiajia.textengine.enums;

import cn.caijiajia.textengine.util.EnumUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 意图机器人场景枚举
 *
 * @author yaosongbing
 **/
@AllArgsConstructor
@Getter
public enum IntentionRobotScene {

    /**
     *
     */
    DX("电销"),


    /**
     *
     */
    DH("贷后");


    private final String desc;


    /**
     * name获取枚举
     *
     * @param name name
     * @return CommonStatus
     */
    public static IntentionRobotScene of(String name) {
        return EnumUtil.of(name, IntentionRobotScene.class, IntentionRobotScene::name);
    }


}
