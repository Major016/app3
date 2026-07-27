package cn.caijiajia.textengine.agent.cs.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;


/**
 * Configs
 */
@AppConf
@Getter
public class CsAgentConfigs {

    /**
     * hengine 规则 key
     */
    @ConfElement(name = "textengine_cs_agent_hengine_rule")
    private String hengineRuleKey;

    @ConfElement(name = "textengine_cs_agent_l1_system_prompt")
    private String l1SystemPrompt;

    @ConfElement(name = "textengine_cs_agent_l2_system_prompt")
    private String l2SystemPrompt;

    @ConfElement(name = "textengine_cs_agent_dynamic_prompt")
    private String dynamicPrompt;
}
