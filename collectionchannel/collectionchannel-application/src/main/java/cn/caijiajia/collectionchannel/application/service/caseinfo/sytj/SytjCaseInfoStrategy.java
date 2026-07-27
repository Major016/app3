package cn.caijiajia.collectionchannel.application.service.caseinfo.sytj;

import cn.caijiajia.collectionchannel.application.service.caseinfo.wytj.WytjCaseInfoStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 案件信息-数源调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SytjCaseInfoStrategy extends WytjCaseInfoStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SYTJ;
    }

}