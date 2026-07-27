package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDfExample;
import cn.caijiajia.collectionengine.domain.ares.MtCustInfo;
import cn.caijiajia.collectionengine.mapper.ares.MtCustInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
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
public class CustomerInfoMigrateExecutor extends BatchExecutor<AdsAppCollectPushCustomerInfoDf, MigrateDateContext> {




    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;

    @Resource
    private MtCustInfoMapper mtCustInfoMapper;


    @Override
    public BatchData<AdsAppCollectPushCustomerInfoDf, MigrateDateContext> getBatchData(BatchData<AdsAppCollectPushCustomerInfoDf, MigrateDateContext> data) {
        MigrateDateContext migrateDateContext = data.getParam();
        AdsAppCollectPushCustomerInfoDfExample custInfoExample = new AdsAppCollectPushCustomerInfoDfExample();
        custInfoExample.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andEtlIdGreaterThan(getLastItem(data)!=null?getLastItem(data).getEtlId():0);
        custInfoExample.setOrderByClause("etl_id asc limit "+migrateDateContext.getPageSize());
        long startTime = System.currentTimeMillis();
        List<AdsAppCollectPushCustomerInfoDf> customerInfos = adsAppCollectPushCustomerInfoDfMapper.selectByExample(custInfoExample);
        long endTime = System.currentTimeMillis();
        log.info("查询客户信息耗费时间:{}ms",endTime-startTime);
        data.setData(customerInfos);
        return data;
    }


    @Override
    public void execute(BatchData<AdsAppCollectPushCustomerInfoDf, MigrateDateContext> data) {
        List<AdsAppCollectPushCustomerInfoDf> customerInfos = data.getData();
        List<MtCustInfo> mtCustInfos = customerInfos.stream().map(customerInfo -> {
            MtCustInfo mtCustInfo = new MtCustInfo();
            BeanUtils.copyProperties(customerInfo, mtCustInfo);
            mtCustInfo.setCreatedAt(new Date());
            mtCustInfo.setUpdatedAt(new Date());
            return mtCustInfo;
        }).collect(Collectors.toList());
        long startTime = System.currentTimeMillis();
        mtCustInfoMapper.batchInsert(mtCustInfos);
        long endTime = System.currentTimeMillis();
        log.info("批量插入客户信息耗费时间:{}ms",endTime-startTime);
        log.info("已处理客户信息数据,分页范围,etl_id:{}~{}",customerInfos.get(0).getEtlId(),customerInfos.get(customerInfos.size()-1).getEtlId());
    }
}
