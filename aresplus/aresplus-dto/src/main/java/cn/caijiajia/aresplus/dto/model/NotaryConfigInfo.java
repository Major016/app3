package cn.caijiajia.aresplus.dto.model;

import cn.caijiajia.aresplus.domain.bo.config.ContractWhiteConfig;
import lombok.Data;

import java.util.List;

/**
 * 公证配置信息
 * @author lyf
 */
@Data
public class NotaryConfigInfo {

    /**
     * 产品标签
     */
    private String prodcut;
    /**
     * 小贷机构名字
     */
    private String loanName;
    /**
     * 小贷机构ID
     */
    private String loanId;
    /**
     * 担保机构名字
     */
    private String guaranteeName;
    /**
     * 担保机构ID
     */
    private String guaranteeId;

    /**
     * 融担合同名称
     */
    private String guaranteeContractName;

    /**
     * 直贷合同名称
     */
    private String loanContractName;

    /**
     * 协议白名单
     */
    private List<ContractWhiteConfig> contractWhiteConfigs;

}
