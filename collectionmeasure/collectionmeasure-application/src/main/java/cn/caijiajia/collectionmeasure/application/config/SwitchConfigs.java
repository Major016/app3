package cn.caijiajia.collectionmeasure.application.config;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * 开关配置
 *
 * @author shijianpeng
 */
@SwitchConf
@Getter
public class SwitchConfigs {
    /**
     * messagecenter下线开关
     */
    @SwitchElement(name = "collectionmeasure_messagecenter_switch")
    private Integer messageCenterSwitch = 1;
}
