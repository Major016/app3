package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushOutInfoDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushOutInfoDfExample;
import cn.caijiajia.collectionengine.domain.ares.MtOutCollectionInfo;
import cn.caijiajia.collectionengine.mapper.ares.MtOutCollectionInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushOutInfoDfMapper;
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
public class OutCollectionInfoMigrateExecutor extends BatchExecutor<AdsAppCollectPushOutInfoDf, MigrateDateContext> {


    @Resource
    private AdsAppCollectPushOutInfoDfMapper adsAppCollectPushOutInfoDfMapper;

    @Resource
    private MtOutCollectionInfoMapper mtOutCollectionInfoMapper;

    @Override
    public BatchData<AdsAppCollectPushOutInfoDf, MigrateDateContext> getBatchData(BatchData<AdsAppCollectPushOutInfoDf, MigrateDateContext> data) {
        MigrateDateContext migrateDateContext = data.getParam();
        AdsAppCollectPushOutInfoDfExample outCollectionInfoExample = new AdsAppCollectPushOutInfoDfExample();
        outCollectionInfoExample.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andEtlIdGreaterThan(getLastItem(data)!=null?getLastItem(data).getEtlId():0);
        outCollectionInfoExample.setOrderByClause("etl_id asc limit "+migrateDateContext.getPageSize());
        List<AdsAppCollectPushOutInfoDf> outCollectionInfos = adsAppCollectPushOutInfoDfMapper.selectByExample(outCollectionInfoExample);
        data.setData(outCollectionInfos);
        return data;
    }


    @Override
    public void execute(BatchData<AdsAppCollectPushOutInfoDf, MigrateDateContext> data) {
        List<AdsAppCollectPushOutInfoDf> outCollectionInfos = data.getData();
        List<MtOutCollectionInfo> mtOutCollectionInfos = outCollectionInfos.stream().map(outCollectionInfo -> {
            MtOutCollectionInfo mtOutCollectionInfo = new MtOutCollectionInfo();
            BeanUtils.copyProperties(outCollectionInfo, mtOutCollectionInfo);
            mtOutCollectionInfo.setCreatedAt(new Date());
            mtOutCollectionInfo.setUpdatedAt(new Date());
            return mtOutCollectionInfo;
        }).collect(Collectors.toList());
        mtOutCollectionInfoMapper.batchInsert(mtOutCollectionInfos);
        log.info("已处理出催数据,分页范围,etl_id:{}~{}",outCollectionInfos.get(0).getEtlId(),outCollectionInfos.get(outCollectionInfos.size()-1).getEtlId());
    }
}
