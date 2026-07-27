package cn.caijiajia.collectionchannel.application.service.person.wytj;

import cn.caijiajia.collectionchannel.application.service.person.shuhe.ShuHePersonStrategy;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 客户信息-万音调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WytjPersonStrategy extends ShuHePersonStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.WYTJ;
    }

    @Override
    public PersonResp getPerson(PersonReq personReq) {
        // 渠道客户唯一标识
        String channelCustNo = personReq.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", personReq);
            return null;
        }
        // 替换Uid
        personReq.setUid(channelCustNo);
        return super.getPerson(personReq);
    }

}
