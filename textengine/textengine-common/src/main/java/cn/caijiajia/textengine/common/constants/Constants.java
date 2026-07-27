package cn.caijiajia.textengine.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 通用常量
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class Constants {

    /**
     * 机器人带情感内容模板
     */
    public static final String ROBOT_EMOTION_CONTENT_TPL = "{{emotion=%s}}%s";

    /**
     * 无声
     */
    public static final String NO_SOUND = "#无声#";


    /**
     * 无声意图
     */
    public static final String NO_SOUND_INTENT = "无声";

    /**
     * 无
     */
    public static  final String NO = "无";


    /**
     * 数禾测调用的开场白
     */
    public static final String SHU_HE_GREETING = "SHU_HE_GREETING";

    /**
     * 是
     */
    public static final String Y = "Y";



    /**
     * 否
     */
    public static final String N = "N";
}
