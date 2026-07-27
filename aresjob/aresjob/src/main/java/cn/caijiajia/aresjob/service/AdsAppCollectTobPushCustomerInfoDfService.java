package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDfExample;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class AdsAppCollectTobPushCustomerInfoDfService {

    @Autowired
    AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;

    public List<AdsAppCollectPushTobCustomerInfoDf> selectByIds(List<Long> list,String tenantCode){
        AdsAppCollectPushTobCustomerInfoDfExample ex = new AdsAppCollectPushTobCustomerInfoDfExample();
        ex.createCriteria().andIdIn(list).andTenantCodeEqualTo(tenantCode);
        List<AdsAppCollectPushTobCustomerInfoDf> adsCustomerInfoDfs=adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(ex);
        return  adsCustomerInfoDfs;
    }

    public int countByBatchNo(String batchNo,String tenantCode){
        AdsAppCollectPushTobCustomerInfoDfExample ex1 = new AdsAppCollectPushTobCustomerInfoDfExample();
        ex1.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode);
        int caseInfoIds = adsAppCollectPushTobCustomerInfoDfMapper.countByExample(ex1);
        return  caseInfoIds;
    }
}
