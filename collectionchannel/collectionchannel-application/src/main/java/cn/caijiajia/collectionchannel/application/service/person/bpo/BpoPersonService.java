package cn.caijiajia.collectionchannel.application.service.person.bpo;

import cn.caijiajia.collectionchannel.application.service.person.PersonStrategy;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobCustomerInfoDfExample;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * 客户信息-Bpo模式
 *
 * @author shijianpeng
 */
@Service
public class BpoPersonService extends PersonStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;

    @Override
    public PersonResp getPerson(PersonReq personReq) {

        String uid = personReq.getUid();
        AdsAppCollectPushTobCustomerInfoDfExample adsAppCollectPushTobCustomerInfoDfExample=new AdsAppCollectPushTobCustomerInfoDfExample();
        adsAppCollectPushTobCustomerInfoDfExample.createCriteria().andCuidEqualTo(uid).andTenantCodeEqualTo(super.getTenantCode());
        List<AdsAppCollectPushTobCustomerInfoDf> adsAppCollectPushTobCustomerInfoDfs=adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(adsAppCollectPushTobCustomerInfoDfExample);
        if (CollectionUtils.isEmpty(adsAppCollectPushTobCustomerInfoDfs)) {
            logger.info("你我贷用户未查询到用户信息uid:{}",uid);
            return null;
        }
        //从离线数据获取
        PersonResp personResp = new PersonResp();
        Optional.ofNullable(adsAppCollectPushTobCustomerInfoDfs.get(0).getCustomerAge()).ifPresent(age -> personResp.setAge(String.valueOf(age)));
        personResp.setMarriage(adsAppCollectPushTobCustomerInfoDfs.get(0).getCustomerMarriage());
        personResp.setIdCardAddress(adsAppCollectPushTobCustomerInfoDfs.get(0).getIdAddress());
        personResp.setCompanyName(adsAppCollectPushTobCustomerInfoDfs.get(0).getCompanyName());
        personResp.setVerifyTime(DateUtils.formatDate(adsAppCollectPushTobCustomerInfoDfs.get(0).getApplyAuditAcceptedTime(),
                DateUtils.YMDHMS2));
        personResp.setDefaultDeductBankName(adsAppCollectPushTobCustomerInfoDfs.get(0).getDefaultDeductBankName());
        personResp.setDefaultDeductCardNo(adsAppCollectPushTobCustomerInfoDfs.get(0).getDefaultDeductCardNo());
        personResp.setEmail(adsAppCollectPushTobCustomerInfoDfs.get(0).getEmail());
        return personResp;
    }

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }
}
