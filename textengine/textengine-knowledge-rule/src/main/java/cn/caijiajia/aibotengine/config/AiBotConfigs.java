package cn.caijiajia.aibotengine.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.Map;

/**
 * AI机器人配置
 *
 * @author zengfan
 * @date 2026/04/20
 */
@AppConf
@Getter
public class AiBotConfigs {

    @ConfElement(name = "aicall_badou_api_replace")
    private Map<String, String> badouAPIReplacement;
}
