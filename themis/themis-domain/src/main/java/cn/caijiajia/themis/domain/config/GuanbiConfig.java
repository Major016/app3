package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 观远配置
 *
 * @author shijianpeng
 */
@Data
public class GuanbiConfig implements Serializable {
    private static final long serialVersionUID = -4052147604673568890L;
    /**
     * 基础Url，优先此配置
     */
    private String url;
    /**
     * 私钥
     */
    private String privateKey;
    /**
     * 账号
     */
    private String externalUserId;
    /**
     * 报表
     */
    private List<String> pageIds;
    /**
     * 报表公司过滤卡片Id
     */
    private String companyNameFilterId;

    /**
     * defaultConfig
     *
     * @return GuanbiConfig
     */
    public static GuanbiConfig defaultConfig() {
        GuanbiConfig guanbiConfig = new GuanbiConfig();
        guanbiConfig.setUrl("http://moka.dmz.prod.caijj.net");
        guanbiConfig.setPrivateKey("MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAI5m9e0mUXmfTwkXTGQnGOQKt2WUjGXGsB2ATBW38ZtTgWGURpUrKaLRphFDU7PA5NFGSomX1D0kpss6Rvv2ERQQRB6caToIsMeG4uTjdXRc5hr3qhDYBHwOynSVAbTQLjLAbHDxq3GIPzmPbhMEuFyrientZo+NU5QlZnvmkOjLAgMBAAECgYAJxpGtZQsE0WXoltvcqD5yMTYj2A3HUtt2Ov9+IjGI2zOvkjFCPkNOdRv0ZW3SkjRjFXM6fNzKEcENhIOo+lxzrN7fJ2yUgv899qxO3DNWrraXXUNYz9irFrE08HM/yqcAfJIjHbBcaXrc4ZdfcVW77YphpAVKCBIRvjRLetf1UQJBAMy88SSOSAq8gzPp5gpCdpYPNxAq1k4yWmoEPvA6ELUBo9GQOmPkf3MPf9sL0VqpOiHaunQu0yyAtlgamAuq7SMCQQCyDnzxWuukof1Q2hFP/48ZrCcdADhdd5rSynD0X9bBDcRGKydB1+WEPhnXpfem62LDl6y/cC3gVZRwtyrcPTQ5AkEAgsFchIs16V1xsbL8zqqZz8ZR1Up2aaRw5+pkQ8nhp6gvdoRVNjzVRKeucTe/8dXIIZzunYrWJULisavyVOlJ3wJAerKDJKpboXpDHjj3HyJjEPTRiymArd/in4kDJ1L3oNcEvrmz9qp4rZVBp5nlu2+PAmt9jfoWkvVGMhn2fgfq+QJBAKkS/orTKfdbCXf+PdjLyh1QMmFryDGR5oPfbwlQpkVUJr7S5Pl0JzCRSxm+eNxx3wMOhedyhUAuPV68zhpH0V4=");
        guanbiConfig.setExternalUserId("themis");
        guanbiConfig.setPageIds(Collections.singletonList("eaa19f8441eb347a9acf609d"));
        guanbiConfig.setCompanyNameFilterId("w5675fed22af0406299a2dc1");
        return guanbiConfig;
    }
}
