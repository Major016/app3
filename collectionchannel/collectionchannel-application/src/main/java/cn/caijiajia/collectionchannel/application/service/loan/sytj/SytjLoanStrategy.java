package cn.caijiajia.collectionchannel.application.service.loan.sytj;

import cn.caijiajia.collectionchannel.application.service.loan.wytj.WytjLoanStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 订单-数源调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SytjLoanStrategy extends WytjLoanStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SYTJ;
    }

}