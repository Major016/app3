package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Sms send config.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsSendConfig {
    /**
     * 短信发送exchange
     */
    private String exchange = "ares.exchange.sms";
    /**
     * 无担保 的担保机构名称
     */
    private String noGuaName = "无担保";
    /**
     * 短信状态回调最大处理条数限制
     */
    private int checkLimit = 1000;
    /**
     * 短信状态无回调结果超时时间min
     */
    private Integer smsStatusCheckInterval = 1;
}
