package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class CardService {

    @Autowired
    private CardengineFeignDelegator cardengineFeignDelegator;

    public DefaultDebitCardResp fetchDefaultDebitCard(OrdersInfo ordersInfo) {
        Map<String, String> defaultDebitCardReq = Maps.newHashMap();
        defaultDebitCardReq.put("systemNo", "HB");
        if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
            defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
        } else {
            defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
        }
        defaultDebitCardReq.put("uid", ordersInfo.getUid());
        defaultDebitCardReq.put("requestSource", "collection");
        defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
        return cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
    }
}
