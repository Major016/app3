package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDfExample;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobOrderInfoDf;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobOrderInfoDfExample;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobOrderInfoDfMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class AdsAppCollectPushTobOrderInfoDfService {

    @Autowired
    private AdsAppCollectPushTobOrderInfoDfMapper adsAppCollectPushTobOrderInfoDfMapper;

    public List<AdsAppCollectPushTobOrderInfoDf> selectByIds(List<Long> list,String tenantCode){
        AdsAppCollectPushTobOrderInfoDfExample ex = new AdsAppCollectPushTobOrderInfoDfExample();
        ex.createCriteria().andIdIn(list).andTenantCodeEqualTo(tenantCode);
        List<AdsAppCollectPushTobOrderInfoDf> adsCustomerInfoDfs=adsAppCollectPushTobOrderInfoDfMapper.selectByExample(ex);
        return  adsCustomerInfoDfs;
    }

    public int countByBatchNo(String batchNo,String tenantCode){
        AdsAppCollectPushTobOrderInfoDfExample ex1 = new AdsAppCollectPushTobOrderInfoDfExample();
        ex1.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode);
        int caseInfoIds = adsAppCollectPushTobOrderInfoDfMapper.countByExample(ex1);
        return  caseInfoIds;
    }
}
