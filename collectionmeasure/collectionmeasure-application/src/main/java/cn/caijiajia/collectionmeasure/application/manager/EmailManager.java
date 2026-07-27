package cn.caijiajia.collectionmeasure.application.manager;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.config.SwitchConfigs;
import cn.caijiajia.collectionmeasure.application.job.perform.config.EmailConfigDTO;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.CommonFlag;
import cn.caijiajia.messagecenter.common.req.FileUploadByBytesReq;
import cn.caijiajia.messagecenter.feignclient.MessagecenterFeignClient;
import cn.caijiajia.messageengine.common.request.email.EmailAttachmentUploadReq;
import cn.caijiajia.messageengine.feignclient.EmailAttachmentFeignClient;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EmailManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class EmailManager {
    @Autowired
    private MessagecenterFeignClient messagecenterFeignClient;
    @Resource
    private EmailAttachmentFeignClient emailAttachmentFeignClient;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    /**
     * send配置
     */
    @Resource
    public Configs configs;
    /**
     * switchConfigs
     */
    @Resource
    public SwitchConfigs switchConfigs;

    /**
     * 上传邮件附件到消息通知中心
     *
     * @param fileName    文件名称
     * @param fileContent 文件内容
     * @param fileType    文件类型
     * @return Map<String, String>
     */
    public Map<String, String> uploadEmailAttachment(String fileName, byte[] fileContent, String fileType) {
        // 上传附件
        String filePath;
        if (CommonFlag.YES.getCodeIntValue().equals(switchConfigs.getMessageCenterSwitch())) {
            // 新
            EmailAttachmentUploadReq req = new EmailAttachmentUploadReq();
            req.setFileBytes(fileContent);
            req.setFileSuffix(fileType);
            filePath = emailAttachmentFeignClient.uploadEmailAttachment(req);
        } else {
            // 老
            FileUploadByBytesReq fileUploadByBytesReq = new FileUploadByBytesReq();
            fileUploadByBytesReq.setFileBytes(fileContent);
            fileUploadByBytesReq.setFileSuffix(fileType);
            filePath = messagecenterFeignClient.uploadEmailAttachmentByBytes(fileUploadByBytesReq);
        }
        // 组装数据
        Map<String, String> attachmentsMap = new HashMap<>(2);
        attachmentsMap.put("fileName", fileName);
        attachmentsMap.put("filePath", filePath);
        return attachmentsMap;
    }

    /**
     * 发送邮件
     *
     * @param emails          邮件
     * @param attachmentsMaps 附件
     * @param sendConfig      邮件发送配置
     */
    public void sendEmail(List<String> emails, List<Map<String, String>> attachmentsMaps, EmailConfigDTO.SendConfig sendConfig) {
        String emailStr = String.join(Constants.COMMA_EN, emails);
        Map<String, Object> mqMap = new HashMap<>(5);
        // trigger
        mqMap.put("trigger", sendConfig.getTrigger());
        // uid
        mqMap.put("uid", "0000-0000-0000-0000");
        // email
        mqMap.put("email", emailStr);
        // param
        mqMap.put("param", "");
        // attachments
        mqMap.put("attachments", attachmentsMaps);
        // 发送消息
        String exchange = sendConfig.getExchange();
        log.info("send mq start,exchange:{},mqMap:{}", exchange, mqMap);
        rabbitTemplate.convertAndSend(exchange, null, mqMap);
        log.info("send mq end");
    }

}
