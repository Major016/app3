package cn.caijiajia.collectionmeasure.application.job.perform.config;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * EmailConfigDTO
 *
 * @author shijianpeng
 */
@Data
public class EmailConfigDTO implements Serializable {
    private static final long serialVersionUID = 32608861635257804L;

    /**
     * 绩效详单发送
     */
    private SendConfig measureReportSendConfig;

    /**
     * 绩效任务发送
     */
    private SendConfig measureTaskSendConfig;

    /**
     * 默认配置
     *
     * @return EmailConfigDTO
     */
    public static EmailConfigDTO defaultConfig() {
        EmailConfigDTO emailConfigDTO = new EmailConfigDTO();
        return emailConfigDTO;
    }

    /**
     * 发送配置
     */
    @Data
    public static class SendConfig implements Serializable {
        private static final long serialVersionUID = -598742065050071774L;
        /**
         * trigger
         */
        private String trigger;
        /**
         * 交换机
         */
        private String exchange;
        public SendConfig() {
        }

        /**
         * 构造函数
         * @param trigger trigger
         * @param exchange trigger
         */
        public SendConfig(String trigger, String exchange) {
            this.trigger = trigger;
            this.exchange = exchange;
        }
    }
}
