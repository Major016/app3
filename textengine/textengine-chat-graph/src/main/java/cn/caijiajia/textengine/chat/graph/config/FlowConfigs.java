package cn.caijiajia.textengine.chat.graph.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.textengine.chat.graph.config.configbean.*;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Copyright (C) 2026 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2026/5/11 15:11
 * <p>
 *
 * @author wuyongle
 * @version V1.0.0
 * @desc 文档主要内容及变更信息说明
 * @datetime 2026/5/11 15:11
 **/
@AppConf
@Getter
public class FlowConfigs {

    @ConfElement(name = "textengine_flow_biz_domain")
    private List<FlowBizDomain> bizDomain = Collections.emptyList();

    /** 缓存配置 */
    @ConfElement(name = "textengine_chat_graph_cache_config")
    private ChatGraphCacheConfig chatGraphCacheConfig = new ChatGraphCacheConfig();

    /** LLM 服务配置（按租户动态下发 baseUrl 和 apiKey） */
    @ConfElement(name = "textengine_chat_graph_llm_config")
    private LlmConfig llmConfig = new LlmConfig();

    /** LLM 提示词配置（按租户和调用用途动态下发 system prompt） */
    @ConfElement(name = "textengine_chat_graph_llm_prompt_config")
    private LlmPromptConfig llmPromptConfig = new LlmPromptConfig();

    /** API Mock 白名单配置（uid → 场景绑定） */
    @ConfElement(name = "textengine_chat_graph_api_mock_whitelist")
    private ApiMockWhitelistConfig apiMockWhitelistConfig = new ApiMockWhitelistConfig();

    /** 流程日志配置 */
    @ConfElement(name = "textengine_chat_graph_flow_log_config")
    private FlowLogConfig flowLogConfig = new FlowLogConfig();

    /** 枚举常量配置（用于前端展示） */
    @ConfElement(name = "textengine_chat_graph_enum_constants")
    private Map<String, List<EnumOptionConfig>> enumConstants = Collections.emptyMap();
}
