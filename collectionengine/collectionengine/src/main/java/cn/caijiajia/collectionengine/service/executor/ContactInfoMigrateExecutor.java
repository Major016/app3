package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.ares.MtContactInfo;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerContactInfoDi;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerContactInfoDiExample;
import cn.caijiajia.collectionengine.mapper.ares.MtContactInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerContactInfoDiMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan.
 * @date 2021/5/7.
 */
@Service
@Slf4j
public class ContactInfoMigrateExecutor extends BatchExecutor<AdsAppCollectPushCustomerContactInfoDi, MigrateDateContext> {

    @Resource
    private AdsAppCollectPushCustomerContactInfoDiMapper adsAppCollectPushCustomerContactInfoDiMapper;

    @Resource
    private MtContactInfoMapper mtContactInfoMapper;



    @Override
    public BatchData<AdsAppCollectPushCustomerContactInfoDi, MigrateDateContext> getBatchData(BatchData<AdsAppCollectPushCustomerContactInfoDi, MigrateDateContext> data) {
        MigrateDateContext migrateDateContext = data.getParam();
        AdsAppCollectPushCustomerContactInfoDiExample contactInfoExample = new AdsAppCollectPushCustomerContactInfoDiExample();
        contactInfoExample.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andEtlIdGreaterThan(getLastItem(data)!=null?getLastItem(data).getEtlId():0);
        contactInfoExample.setOrderByClause("etl_id asc limit "+migrateDateContext.getPageSize());
        List<AdsAppCollectPushCustomerContactInfoDi> contactInfos = adsAppCollectPushCustomerContactInfoDiMapper.selectByExample(contactInfoExample);
        data.setData(contactInfos);
        return data;
    }

    @Override
    public void execute(BatchData<AdsAppCollectPushCustomerContactInfoDi, MigrateDateContext> data) {
        List<AdsAppCollectPushCustomerContactInfoDi> contactInfos = data.getData();
        List<MtContactInfo> mtContactInfos = contactInfos.stream().map(contactInfo -> {
            MtContactInfo mtContactInfo = new MtContactInfo();
            BeanUtils.copyProperties(contactInfo, mtContactInfo);
            mtContactInfo.setCreatedAt(new Date());
            mtContactInfo.setUpdatedAt(new Date());
            return mtContactInfo;
        }).collect(Collectors.toList());
        mtContactInfoMapper.batchInsert(mtContactInfos);
        log.info("已处理联系人数据,分页范围,etl_id:{}~{}",contactInfos.get(0).getEtlId(),contactInfos.get(contactInfos.size()-1).getEtlId());
    }

}
