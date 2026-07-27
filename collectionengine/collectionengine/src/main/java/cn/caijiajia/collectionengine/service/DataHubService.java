package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelLabelResultDfExample;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushModelLabelResultDfMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 与数仓相关service
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
@Service
@Slf4j
public class DataHubService {
    @Resource
    private AdsAppCollectPushModelLabelResultDfMapper adsAppCollectPushModelLabelResultDfMapper;

    /**
     * 生成批次号
     * @param currentDate
     * @return
     */
    public static String generateBatchNo(Date currentDate){
        return DateUtils.convert2Str(currentDate,DateUtils.YMD)+"001";
    }

    /**
     * 数仓模型和标签两张表数据是否推送完成
     * @param batchNo
     * @return
     */
    public boolean modelAndLabelDataReady(String batchNo) {
        AdsAppCollectPushModelLabelResultDfExample example = new AdsAppCollectPushModelLabelResultDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andBatchStatusEqualTo("1");
        return adsAppCollectPushModelLabelResultDfMapper.countByExample(example)>0;
    }

}
