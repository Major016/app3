package cn.caijiajia.collectionchannel.application.service.repay.wytj;

import cn.caijiajia.collectionchannel.application.service.repay.shuhe.ShuHeRepayStrategy;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 还款-万音调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WytjRepayStrategy extends ShuHeRepayStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.WYTJ;
    }

    @Override
    public RepayPageResp getRepayList(RepayPageReq req) {
        // 渠道客户唯一标识
        String channelCustNo = req.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", req);
            return null;
        }
        // 替换Uid
        req.setUid(channelCustNo);
        return super.getRepayList(req);
    }

    @Override
    public DeductBillResp getDeductBill(DeductBillReq deductBillReq) {
        DeductBillResp deductBillResp = new DeductBillResp();
        deductBillResp.initEmptyPage();
        return deductBillResp;
    }
}
