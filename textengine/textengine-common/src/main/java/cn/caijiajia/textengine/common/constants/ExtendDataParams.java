package cn.caijiajia.textengine.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 扩展参数key常量
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class ExtendDataParams {


    /**
     * 情绪
     */
    public static final String EMOTION = "emotion";


    /**
     * 意图
     */
    public static final String INTENTION = "intention";


    /**
     * 意图模型执行方式
     */
    public static final String INTENT_EXECMODEL = "execModel";


    /**
     * 是否首轮对话
     */
    public static final String IS_FIRST_CHAT = "isFirstChat";


    /**
     * 用户id
     */
    public static final String UID = "uid";

    /**
     * 开场白的uuid
     */
    public static final String GREETING_UID = "greetingUid";


    /**
     * robotChatUuid
     */
    public static final String ROBOT_CHAT_UUID = "robotChatUuid";


    /**
     * 挂断标识
     */
    public static final String HANGUP_FLAG = "hangupFlag";


    /**
     * 机器人与模型的关系id = robot relation id
     */
    public static final String LLM_ID = "llmId";
}
