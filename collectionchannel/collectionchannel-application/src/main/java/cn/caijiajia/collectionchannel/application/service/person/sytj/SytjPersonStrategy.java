package cn.caijiajia.collectionchannel.application.service.person.sytj;

import cn.caijiajia.collectionchannel.application.service.person.wytj.WytjPersonStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 客户信息-数源调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SytjPersonStrategy extends WytjPersonStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SYTJ;
    }

}