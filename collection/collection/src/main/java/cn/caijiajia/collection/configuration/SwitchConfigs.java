package cn.caijiajia.collection.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * 开关
 */
@SwitchConf
@Getter
public class SwitchConfigs {

    /**
     * 创建律师函开关 0 走短信，1 走事件 2走短信，空跑事件
     */
    @SwitchElement(name = "collection_create_lawyer_letter_send_msg_switch")
    private Integer createLawyerLetterSendMsgSwitch=0;
    /**
     * 风险新SDK开关
     * <p>
     * 0 关
     * 1 开
     */
    @SwitchElement(name = "ares_risk_sdk_switch")
    private Integer aresRiskSdkSwitch = 1;
}