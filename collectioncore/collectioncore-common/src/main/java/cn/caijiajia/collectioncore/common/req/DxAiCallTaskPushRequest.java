package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * DxAiCallController
 * @author liuxiang2640
 * @date 2024/09/05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "dxAiCallSendRequest", description = "通知中心电销AI外呼任务推送请求实体")
public class DxAiCallTaskPushRequest {
    /**
     * 批次号
     */
    @NotBlank(message = "batchCode不能为空")
    private String batchCode;
    /**
     * 任务code
     */
    private String taskCode;
    /**
     * 服务商账号
     */
    private String account;
    /**
     * 服务商账号密码
     */
    private String pwd;
    /**
     * 话术模板code（对应机器人平台电销AI外呼经营计划工厂下的已上线的经营计划code）
     */
    @NotBlank(message = "templateCode不能为空")
    private String templateCode;
    /**
     * 话术模板name（对应机器人平台电销AI外呼经营计划工厂下的已上线的经营计划名称）
     */
    private String templateName;
    /**
     * 扩展参数
     * 代运营场景使用该字段
     * 场景枚举：促申完，促首登，促动支，测试名单，促首借，促复借，轻资产，重申
     * （该字段是基本类型，不是json格式）
     */
    private String extraInfo;
    /**
     * 外呼类型
     * DH 点呼
     * DYY 代运营
     * RJOH 人机耦合
     */
    private String channelType;
    /**
     * 外呼频率
     * 正整数
     * AI外呼总次数
     */
    private Integer outboundFrequency;
    /**
     * 经营周期
     * 正整数
     * 最长不超过60天
     */
    private Integer operatingCycle;
    /**
     * 经营周期时间单位枚举：
     * day:天，hour:小时
     */
    private String timeUnit;
    /**
     * 电销案件标签
     */
    private String caseType;

    /**
     * 标签属性
     */
    private Map<String, Map<String, Object>> labelProperty;
    /**
     * listInfo
     */
    @Valid
    @NotEmpty(message = "listInfo不能为空")
    private List<ListInfoDTO> listInfo;

    /**
     * ListInfoDTO
     */
    @NoArgsConstructor
    @Data
    public static class ListInfoDTO {
        /**
         * orderId
         */
        @NotBlank(message = "orderId不能为空")
        private String orderId;
        /**
         * uid
         */
        @NotBlank(message = "uid不能为空")
        private String uid;
        /**
         * mobile
         */
        @NotBlank(message = "mobile不能为空")
        private String mobile;
        /**
         * 名单参数 json格式字符串
         */
        private String varData;
    }
}
