package cn.caijiajia.collectionengine.resp;

import lombok.Data;

/**
 * 短信模板返回pojo
 */
@Data
public class SmsTemplateResp {

    /**
     * 模板code
     */
    private String templateCode;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板内容
     */
    private String templateContent;
}
