package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.collection.amque.domain.MtCustInfo;
import cn.caijiajia.collection.common.req.daihoubang.DhbCase;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import static cn.caijiajia.collection.constant.OutSourceChannelEnum.DAI_HOU_BANG;

@Component
public class DhbContentBuilder extends AbstractOutSourceContentBuilder {

    @Override
    public Pair<String, String> buildCollectionInfo(OutSourceCustomer sourceCustomer, OutSourceBatch sourceBatch, CustomerResp customerResp) {
        String uid = sourceCustomer.getUid();
        MtCustInfo mtCustInfo = getMtCustInfoByUid(uid);
        DhbCase dhbCase = DhbCase.builder()
                .originCaseId(DAI_HOU_BANG.genCaseCode(customerResp.getCustomerNo(), sourceBatch.getOutSourceBatchId()))
                .originCustomerId(StringUtils.EMPTY)
                .debtorName(customerResp.getName())
                .debtorPhone(customerResp.getMobile())
                .debtorCid(customerResp.getIdentificationNo())
                .overdueLevel("M" + mtCustInfo.getExceedStatus())
                .contractAmount(getTotalOrderAmountByUid(uid))
                .outsourceAmount(mtCustInfo.getTotalLoanAmount().doubleValue())
                .overdueDays(mtCustInfo.getExceedDay())
                .build();

        return Pair.of(JSON.toJSONString(dhbCase), dhbCase.getOriginCaseId());
    }


}
