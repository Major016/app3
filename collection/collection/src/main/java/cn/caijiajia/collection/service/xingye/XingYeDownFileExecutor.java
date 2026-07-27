package cn.caijiajia.collection.service.xingye;

import cn.caijiajia.collection.bo.XingYeBeginTaskBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionFCollectionAvayaRecordXingye;
import cn.caijiajia.collection.datahub.domain.CollectionFCollectionAvayaRecordXingyeExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionAvayaRecordXingyeMapper;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaRecordXingye;
import cn.caijiajia.collection.domain.AvayaRecordXingyeExample;
import cn.caijiajia.collection.mapper.AvayaRecordXingyeMapper;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 */
@Component
@Slf4j
public class XingYeDownFileExecutor extends BatchExecutor<CollectionFCollectionAvayaRecordXingye, XingYeBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    CollectionFCollectionAvayaRecordXingyeMapper collectionFCollectionAvayaRecordXingyeMapper;

    @Autowired
    AvayaRecordXingyeMapper avayaRecordXingyeMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Override
    protected int getThreadNum() {
        return configs.getXingYePackConf().getThreadNum();
    }

    @Override
    public BatchData<CollectionFCollectionAvayaRecordXingye, XingYeBeginTaskBo> getBatchData(BatchData<CollectionFCollectionAvayaRecordXingye, XingYeBeginTaskBo> batchData) {
        // 配置参数
        XingYeBeginTaskBo xingYeBeginTaskBo = batchData.getParam();
        // 上次处理的数据
        List<CollectionFCollectionAvayaRecordXingye> beforeData = batchData.getData();
        // 分页大小
        Integer pageSize = configs.getXingYePackConf().getPageSize();

        // 获取上次处理的最大EtlId，进行下一页查询
        Integer lastEtlId = 0;
        if (CollectionUtils.isNotEmpty(beforeData)) {
            lastEtlId = beforeData.get(beforeData.size() - 1).getEtlId();
        }

        CollectionFCollectionAvayaRecordXingyeExample example = new CollectionFCollectionAvayaRecordXingyeExample();
        example.setOrderByClause(" etl_id ASC LIMIT " + pageSize);
        example.createCriteria().andDayEqualTo(xingYeBeginTaskBo.getDay()).andEtlIdGreaterThan(lastEtlId);
        List<CollectionFCollectionAvayaRecordXingye> currData = collectionFCollectionAvayaRecordXingyeMapper.selectByExample(example);

        // 送下一页数据去处理
        batchData.setData(currData);

        return batchData;
    }

    @Override
    public void handle(CollectionFCollectionAvayaRecordXingye data, BatchData<CollectionFCollectionAvayaRecordXingye, XingYeBeginTaskBo> batchData) throws Exception {
        // 数据从datahub搬运到collection库中
        String key = CollectionConstants.XINGYE_PACK_KEY + data.getEtlId().toString();
        distributedLock.lock(key);

        try {
            AvayaRecordXingyeExample avayaRecordXingyeExample = new AvayaRecordXingyeExample();
            avayaRecordXingyeExample.createCriteria().andEtlIdEqualTo(data.getEtlId());
            List<AvayaRecordXingye> avayaRecordXingyes = avayaRecordXingyeMapper.selectByExample(avayaRecordXingyeExample);

            AvayaRecordXingye temp = new AvayaRecordXingye();

            // collection库为空，就保存一下
            if (CollectionUtils.isEmpty(avayaRecordXingyes)) {

                BeanUtils.copyProperties(data, temp);
                temp.setStatus("INIT");

                avayaRecordXingyeMapper.insertSelective(temp);
            } else {
                // 不为空转改置为初始化
                temp = avayaRecordXingyes.get(0);
                temp.setStatus("INIT");

                avayaRecordXingyeMapper.updateByPrimaryKeySelective(temp);
            }

            // 下载音频文件
            try {
                if (StringUtils.isNotEmpty(data.getRcd())) {
                    avayaDelegator.getRecordFile(data.getRcd(), CollectionConstants.XINGYE_FOLDER + "/" + data.getDay(), data.getCalId()+"_"+data.getCalEd()+"_"+data.getDvc()+".wav");
                    temp.setStatus("DOWN");
                } else {
                    temp.setStatus("ERROR");
                    temp.setReason("原始路径rcd为空");
                }

            } catch (Exception e) {
                log.error("下载avaya文件异常：{}", JSONObject.toJSON(data), e);
                temp.setStatus("ERROR");
                temp.setReason(e.getLocalizedMessage());
            }

            avayaRecordXingyeMapper.updateByExampleSelective(temp, avayaRecordXingyeExample);

        } finally {
            distributedLock.unlock(key);
        }

    }

}
