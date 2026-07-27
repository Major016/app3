package cn.caijiajia.textengine.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.textengine.config.configbean.CacheConfig;
import cn.caijiajia.textengine.config.configbean.CollectionCallServiceConfig;
import cn.caijiajia.textengine.config.configbean.KbcoreConfig;
import cn.caijiajia.textengine.config.configbean.OpenAiChatApiConfig;
import lombok.Getter;

import java.util.List;


/**
 * Configs
 */
@AppConf
@Getter
public class Configs {


    /**
     * 缓存配置
     */
    @ConfElement(name = "textengine_cache_config")
    private CacheConfig cacheConfig = new CacheConfig();


    /**
     * 知识库相关配置
     */
    @ConfElement(name = "textengine_kbcore_config")
    private KbcoreConfig kbcoreConfig = new KbcoreConfig();


    /**
     * 模型服务collectioncallservic相关配置
     */
    @ConfElement(name = "textengine_collectioncallservic_config")
    private CollectionCallServiceConfig collectionCallServiceConfig = new CollectionCallServiceConfig();


    /**
     * 对话接口配置
     */
    @ConfElement(name = "textengine_openai_chat_api_config")
    private OpenAiChatApiConfig openAiChatApiConfig = new OpenAiChatApiConfig();


    /**
     * 识别为三方意图
     */
    @ConfElement(name = "textengine_sf_intent_config")
    private List<String> sfIntentConfig = List.of("否认身份");


    /**
     * 系统触发无声是否发送意图开关,默认不发送
     */
    @ConfElement(name = "textengine_no_sound_send_intent_config")
    private String noSoundSendIntentConfig = "false";


}
