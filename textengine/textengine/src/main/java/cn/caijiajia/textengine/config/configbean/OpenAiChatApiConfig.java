package cn.caijiajia.textengine.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * openAi协议对话接口配置
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OpenAiChatApiConfig {

    /**
     * 流式返回超时时间（秒）
     *
     * 【超时范围】涵盖完整的执行链路：
     * 1. 意图识别（intentRecognitionTimeout 控制，默认 2s）
     * 2. 话术查询 + 对话生成（剩余时间）
     *
     * 【超时层级设计】确保内层先失败，外层有时间优雅降级：
     * - 意图识别 timeout = intentRecognitionTimeout (2s)
     * - WebClient responseTimeout = 3s（控制单次 HTTP 请求）
     * - Flux.timeout = streamTimeOut - 1s (5s)
     * - SseEmitter timeout = streamTimeOut (6s, 最大值)
     *
     * 【时间分配示例】（streamTimeOut = 6s）：
     * - 0-2s: 意图识别（最多 2s，超时继续执行）
     * - 2-5s: 话术查询 + 对话生成（剩余 Flux 时间）
     * - 5-6s: 错误处理缓冲时间（返回兜底话术）
     *
     * 可通过配置文件调整：openai.chat.stream-timeout=6
     *
     * 注意：修改此值会自动影响 Flux.timeout 的计算，最大值 6s
     */
    private Long streamTimeOut = 20L;

    /**
     * 意图识别超时时间（秒）
     *
     * 控制意图识别步骤的最大耗时，超时后会跳过意图识别继续执行。
     * 建议值：2-5s
     *
     * 可通过配置文件调整：openai.chat.intent-recognition-timeout=2
     */
    private Long intentRecognitionTimeout = 2L;

    /**
     * 兜底话术策略：同一 sessionId 最大空响应次数
     *
     * 当对话生成失败时的降级策略：
     * - 异常次数 ≤ maxEmptyResponseCount：返回空话术（静默失败）
     * - 异常次数 > maxEmptyResponseCount：返回兜底话术（提示用户）
     *
     * 设计理念：
     * - 偶尔的网络抖动不应该打断对话流程，静默处理即可
     * - 持续失败则需要告知用户，避免用户困惑
     *
     * 建议值：1-3 次
     * 可通过配置文件调整：openai.chat.max-empty-response-count=2
     */
    private Integer maxEmptyResponseCount = 2;

    /**
     * 异常次数缓存过期时间（分钟）
     *
     * 控制 sessionId 的异常计数在缓存中的保留时间。
     * 过期后重新计数，避免长时间会话中的计数累积。
     *
     * 建议值：10-30 分钟
     * 可通过配置文件调整：openai.chat.error-count-cache-ttl=15
     */
    private Integer errorCountCacheTtl = 15;


    /**
     * 兜底话术内容
     * 默认值：抱歉，可能信号不太好，我这边听不清，麻烦可以在说一遍吗？
     * 可通过配置文件调整：openai.chat.fallback-message=您的自定义话术
     */
    private String fallbackMessage = "刚可能信号不太好，我这边没听清，麻烦您再说一下。";

    /**
     * 兜底话术内容（当异常次数超过阈值时返回）
     *
     * 用于在持续失败时告知用户，并引导挂断。
     *
     * 默认值：抱歉，可能信号不太好，我这边听不清，晚一点再联系您，再见。
     */
    private String finalFallbackMessage = "抱歉，可能信号不太好，我这边听不清，晚一点再联系您，再见。";

    /**
     * 非流式请求超时时间:单位(秒)
     * 默认60秒，适配客服Agent等长耗时场景
     */
    private Long nonStreamTimeOut = 60L;


    /**
     * 首包超时时间
     */
    private Long firstPacketTimeout = 3L;
}
