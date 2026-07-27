package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushOrderInfoDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushOrderInfoDfExample;
import cn.caijiajia.collectionengine.domain.ares.MtOrderInfo;
import cn.caijiajia.collectionengine.mapper.ares.MtOrderInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushOrderInfoDfMapper;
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
public class OrderInfoMigrateExecutor extends BatchExecutor<AdsAppCollectPushOrderInfoDf, MigrateDateContext> {



    @Resource
    private AdsAppCollectPushOrderInfoDfMapper adsAppCollectPushOrderInfoDfMapper;

    @Resource
    private MtOrderInfoMapper mtOrderInfoMapper;


    @Override
    public BatchData<AdsAppCollectPushOrderInfoDf, MigrateDateContext> getBatchData(BatchData<AdsAppCollectPushOrderInfoDf, MigrateDateContext> data) {
        MigrateDateContext migrateDateContext = data.getParam();
        AdsAppCollectPushOrderInfoDfExample example = new AdsAppCollectPushOrderInfoDfExample();
        example.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andEtlIdGreaterThan(getLastItem(data)!=null?getLastItem(data).getEtlId():0);
        example.setOrderByClause("etl_id asc limit "+migrateDateContext.getPageSize());
        long startTime = System.currentTimeMillis();
        List<AdsAppCollectPushOrderInfoDf> orderInfos = adsAppCollectPushOrderInfoDfMapper.selectByExample(example);
        long endTime = System.currentTimeMillis();
        log.info("查询订单信息耗费时间:{}ms",endTime-startTime);
        data.setData(orderInfos);
        return data;
    }


    @Override
    public void execute(BatchData<AdsAppCollectPushOrderInfoDf, MigrateDateContext> data) {
        List<AdsAppCollectPushOrderInfoDf> orderInfos = data.getData();
        List<MtOrderInfo> mtOrderInfos = orderInfos.stream().map(orderInfo -> {
            MtOrderInfo mtOrderInfo = new MtOrderInfo();
            BeanUtils.copyProperties(orderInfo, mtOrderInfo);
            mtOrderInfo.setCreatedAt(new Date());
            mtOrderInfo.setUpdatedAt(new Date());
            return mtOrderInfo;
        }).collect(Collectors.toList());
        long startTime = System.currentTimeMillis();
        mtOrderInfoMapper.batchInsert(mtOrderInfos);
        long endTime = System.currentTimeMillis();
        log.info("批量插入订单信息耗费时间:{}ms",endTime-startTime);
        log.info("已处理订单数据,分页范围,etl_id:{}~{}",orderInfos.get(0).getEtlId(),orderInfos.get(orderInfos.size()-1).getEtlId());
    }
}
