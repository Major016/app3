package cn.fintecher.fplms.service.job.sendmessage;

import lombok.Data;

import java.io.Serializable;

/**
 * 短信模板Code发送次数统计
 *
 * @author shijianpeng
 */
@Data
public class TemplateCodeSendCount implements Serializable {
    private static final long serialVersionUID = 8423315374553328152L;
    /**
     * 短信模板code
     */
    private String smsCode;
    /**
     * 统计
     */
    private Long cnt;
}