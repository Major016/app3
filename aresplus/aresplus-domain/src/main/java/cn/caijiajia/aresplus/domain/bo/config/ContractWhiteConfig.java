package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 协议白名单配置
 *
 * @author shijianpeng
 */
@Data
public class ContractWhiteConfig implements Serializable {
    private static final long serialVersionUID = -1340746472379048822L;
    /**
     * 资方code
     */
    private String bankCode;
    /**
     * 合同类型: 借款合同、委托担保合同 - 白名单标签
     */
    private Map<String, List<String>> whiteProtocolTypeAndTag;
}
