package cn.caijiajia.collectioncore.config.configuration;

import lombok.Data;


/**
 * sukailiang
 * 2025/11/07
 */
@Data
public class AiBotAuthConfig {

    private String dataResourceTypeCode;
    private String subjectType;
    private String resourceOperatingMetaCode;
    private String dataResourceOuterCodePrefix;
    private String dataResourceOuterName;

    /**
     * sukailiang
     * 2025/11/07
     * @return AiBotAgentAuthConfig
     */
    public static AiBotAuthConfig defaultConfig() {
        AiBotAuthConfig aiBotAgentAuthConfig = new AiBotAuthConfig();
        return aiBotAgentAuthConfig;
    }
}
