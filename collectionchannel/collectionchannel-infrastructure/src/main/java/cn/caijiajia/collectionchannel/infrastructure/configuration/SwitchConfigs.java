package cn.caijiajia.collectionchannel.infrastructure.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * SwitchConfigs
 *
 * @author shijianpeng
 */
@SwitchConf
@Getter
public class SwitchConfigs {
    /**
     * 客户中心新SDK开关
     * <p>
     * 0 关
     * 1 开
     */
    @SwitchElement(name = "ares_persons_sdk_switch")
    private Integer aresPersonsSdkSwitch = 1;
}
