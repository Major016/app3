package cn.caijiajia.collectionchannel.application.service.caseinfo.wytj;

import cn.caijiajia.collectionchannel.application.service.caseinfo.shuhe.ShuHeCaseInfoStrategy;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 案件信息-万音调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WytjCaseInfoStrategy extends ShuHeCaseInfoStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.WYTJ;
    }

    @Override
    public CaseInfoResp getCaseInfo(CaseInfoReq caseInfoReq) {
        // 渠道客户唯一标识
        String channelCustNo = caseInfoReq.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", caseInfoReq);
            return null;
        }
        // 替换Uid
        caseInfoReq.setUid(channelCustNo);
        // 万音调解租户，不过滤标签
        caseInfoReq.setFilterTagType(false);
        return super.getCaseInfo(caseInfoReq);
    }

}
