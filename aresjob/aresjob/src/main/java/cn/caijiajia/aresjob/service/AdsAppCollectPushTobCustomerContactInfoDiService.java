package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerContactInfoDi;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerContactInfoDiExample;

import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerContactInfoDiMapper;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdsAppCollectPushTobCustomerContactInfoDiService {
    @Autowired
    private AdsAppCollectPushTobCustomerContactInfoDiMapper adsAppCollectPushTobCustomerContactInfoDiMapper;


    public List<AdsAppCollectPushTobCustomerContactInfoDi> selectByIds(List<Long> list,String tenantCode){
        AdsAppCollectPushTobCustomerContactInfoDiExample ex1 =new AdsAppCollectPushTobCustomerContactInfoDiExample();
        ex1.createCriteria().andIdIn(list);
        List<AdsAppCollectPushTobCustomerContactInfoDi> listRe = adsAppCollectPushTobCustomerContactInfoDiMapper.selectByExample(ex1);
        return listRe;
    }

    public int countByBatchNo(String batchNo, String tenantCode){
        AdsAppCollectPushTobCustomerContactInfoDiExample ex1 = new AdsAppCollectPushTobCustomerContactInfoDiExample();
        ex1.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode);
        int caseInfoIds = adsAppCollectPushTobCustomerContactInfoDiMapper.countByExample(ex1);
        return  caseInfoIds;
    }


}
