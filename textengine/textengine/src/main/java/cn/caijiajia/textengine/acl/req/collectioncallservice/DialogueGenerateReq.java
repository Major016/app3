package cn.caijiajia.textengine.acl.req.collectioncallservice;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 对话生成接口请求参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DialogueGenerateReq {


    /**
     * 业务线（电销、贷后）
     */
    private String scene;
    /**
     * 业务类型（S1、S2、首借、复借）
     */
    private String queue;
    /**
     * 历史沟通结果
     */
    @JSONField(name = "history_communication")
    private String historyCommunication;
    /**
     * 当前通话历史上文（为空表示开场白）
     */
    @JSONField(name = "history_message")
    private String historyMessage;
    /**
     * 当前轮用户输入
     */
    @JSONField(name = "user_input")
    private String userInput;
    /**
     * 对话催收策略/流程
     */
    @JSONField(name = "dialogue_strategy")
    private String dialogueStrategy;
    /**
     * 客户信息对象
     */
    @JSONField(name = "customer_information")
    private JSONObject customerInformation;
    /**
     * 是否是 API 客户
     */
    @JSONField(name = "is_api")
    private Boolean isApi;
    /**
     * 是否是节假日（可选）
     */
    @JSONField(name = "is_holiday")
    private Boolean isHoliday;
    /**
     * 当前意图（可选，辅助生成更精准的话术）
     */
    private String intent;
    /**
     * 可用话术列表（可选，辅助生成更精准的话术）
     */
    @JSONField(name = "script_list")
    private List<String> scriptList;

    /**
     * 角色性格描述（注入 System Prompt 角色定义段）。最大 200 字
     */
    @JSONField(name = "role_personality")
    private String rolePersonality;

    /**
     * 情绪类型及适用场景描述（替换 System Prompt 情绪基调段）。最大 500 字
     */
    @JSONField(name = "emotion_rules")
    private String emotionRules;

    /**
     * Prompt 层挂机条件（替换 System Prompt 挂机识别段）。最大 2000 字
     */
    @JSONField(name = "hangup_condition")
    private String hangupCondition;

    /**
     * 其他规则/注意事项（替换 System Prompt 注意事项段）。最大 2000 字
     */
    @JSONField(name = "other_rules")
    private String otherRules;

    /**
     * 对话限制/硬性禁止规则（替换 System Prompt 禁止规则段）。最大 2000 字
     */
    @JSONField(name = "dialogue_restriction")
    private String dialogueRestriction;


    /**
     * 特殊场景处理指南（替换 System Prompt 特殊场景段）。最大 2000 字
     */
    @JSONField(name = "special_scenario")
    private String specialScenario;

    /**
     * 指定对话模型名称。不传时使用环境默认模型（当前为 pub_doubao-seed-1.6-lite-ai-call_volcengine）
     */
    @JSONField(name = "dialogue_model_code")
    private String dialogueModelCode;
}
