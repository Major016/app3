package cn.caijiajia.collection.configuration;

import cn.caijiajia.es.core.EsClientManager;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import cn.caijiajia.operationcommon.data.sync.config.DataSyncConfig;
import cn.caijiajia.operationcommon.data.sync.config.EsIndexConfig;
import cn.caijiajia.operationcommon.data.sync.mq.DataSyncConsumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * DataSyncConfig
 *
 * @author shijianpeng
 */
@Configuration
public class DataSyncBeanConfig {

    /**
     * 数据同步消费者
     *
     * @param mqConsumerFactory kafka消费者工厂
     * @param esClientManager   es客户端管理器
     * @param configs           配置
     * @return DataSyncConsumer
     */
    @Bean
    public DataSyncConsumer dataSyncConsumer(MQConsumerFactory mqConsumerFactory,
                                             EsClientManager esClientManager,
                                             Configs configs) {
        // 数据同步配置
        DataSyncConfig dataSyncConfig = configs.getDataSyncConfig();
        // Es索引配置
        Map<String, EsIndexConfig> esIndexConfigMap = configs.getEsIndexConfigMap();
        return new DataSyncConsumer(mqConsumerFactory, esClientManager, dataSyncConfig, esIndexConfigMap);
    }

}