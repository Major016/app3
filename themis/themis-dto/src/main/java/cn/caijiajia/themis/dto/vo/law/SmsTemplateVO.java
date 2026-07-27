package cn.caijiajia.themis.dto.vo.law;

import lombok.Data;

import java.io.Serializable;

/**
 * SmsTemplateVO
 *
 * @author atsjp
 */
@Data
public class SmsTemplateVO implements Serializable {
    private static final long serialVersionUID = 7471648464529705798L;
    /**
     * 短信模板Code
     */
    private String templateCode;
    /**
     * 短信模板名称
     */
    private String templateName;
}
