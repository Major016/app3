package cn.caijiajia.textengine.chat.graph.config.configbean;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * API Mock 白名单配置，定义哪些 uid 启用 mock 以及绑定的场景。
 * <p>
 * 配置格式示例（配置中心 JSON）：
 * <pre>
 * {
 *   "entries": [
 *     {
 *       "uid": "test_user_001",
 *       "flowCode": "refund_flow",
 *       "scenarioCode": "logged_in_annual_refund"
 *     }
 *   ]
 * }
 * </pre>
 *
 * @author AI
 * @since 2026-05-18
 */
@Data
public class ApiMockWhitelistConfig {

    /** 白名单条目列表 */
    private List<MockWhitelistEntry> entries = new ArrayList<>();

    /**
     * Mock 白名单条目，绑定 uid + flowCode + scenarioCode。
     */
    @Data
    public static class MockWhitelistEntry {

        /** 用户ID */
        private String uid;

        /** 流程编码 */
        private String flowCode;

        /** 场景编码 */
        private String scenarioCode;
    }
}
