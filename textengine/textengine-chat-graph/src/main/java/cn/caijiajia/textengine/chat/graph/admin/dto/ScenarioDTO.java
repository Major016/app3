package cn.caijiajia.textengine.chat.graph.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 测试场景数据传输对象。
 * <p>
 * 表示从 YAML 解析出的单个场景配置，包含场景名称、描述、默认标记、
 * 消息列表、供应商参数、起始输入和 Mock 配置等。
 *
 * @author wuyongle
 * @date 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioDTO {

    /**
     * 场景名称（必填，同一流程内唯一）。
     */
    private String name;

    /**
     * 场景描述。
     */
    private String desc;

    /**
     * 是否为默认场景。
     */
    private Boolean isDefault;

    /**
     * 消息列表。
     */
    private List<ScenarioMessageDTO> messages;

    /**
     * 供应商参数。
     */
    private Map<String, Object> vendorParams;

    /**
     * 起始输入。
     */
    private Map<String, Object> startInputs;

    /**
     * Mock 配置。
     * <p>
     * key = 服务名，value = 该服务的模拟返回值；
     * value 为对象时作为服务输出；
     * value 为对象数组时作为同一服务多次调用的返回序列；
     * value 为非对象时用于模拟服务调用异常。
     */
    private Map<String, Object> mocks;

    /**
     * 场景消息数据传输对象。
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScenarioMessageDTO {

        /**
         * 角色：user / assistant。
         */
        private String role;

        /**
         * 消息内容。
         */
        private String content;
    }
}
