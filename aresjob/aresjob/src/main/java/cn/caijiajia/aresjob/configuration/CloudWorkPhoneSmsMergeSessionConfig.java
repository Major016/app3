package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;
/**
 * CloudWorkPhoneSmsMergeSessionConfig
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Data
public class CloudWorkPhoneSmsMergeSessionConfig {
    /**
     * 每页条数
     */
    private Integer pageSize;
    /**
     * 云短信
     * AOCHUANG:工作手机|AOCHUANG_CLOUD:云手机
     */
    private String cloudWorkPhoneChannel;

}
