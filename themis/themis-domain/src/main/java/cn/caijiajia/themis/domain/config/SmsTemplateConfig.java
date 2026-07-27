package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 短信模板配置
 *
 * @author shijianpeng
 */
@Data
public class SmsTemplateConfig implements Serializable {
    private static final long serialVersionUID = 639179370026148662L;
    /**
     * 批次状态
     */
    private String batchStatus;
    /**
     * 是否担保
     */
    private String gua;
    /**
     * 短信模板Code
     */
    private String templateCode;
    /**
     * 短信模板名称
     */
    private String templateName;
}
