package cn.caijiajia.collectionchannel.application.service.repay.sytj;

import cn.caijiajia.collectionchannel.application.service.repay.wytj.WytjRepayStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 还款-数源调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SytjRepayStrategy extends WytjRepayStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SYTJ;
    }

}