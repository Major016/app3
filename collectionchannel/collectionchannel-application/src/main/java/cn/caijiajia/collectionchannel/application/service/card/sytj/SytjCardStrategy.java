package cn.caijiajia.collectionchannel.application.service.card.sytj;

import cn.caijiajia.collectionchannel.application.service.card.wytj.WytjCardStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 银行卡-数源调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SytjCardStrategy extends WytjCardStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SYTJ;
    }

}