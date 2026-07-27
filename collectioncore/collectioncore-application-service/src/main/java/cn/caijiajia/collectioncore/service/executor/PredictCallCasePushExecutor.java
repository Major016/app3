package cn.caijiajia.collectioncore.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.resp.PredictCallPushCase2YiXunResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseConfigBo;
import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseContext;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import cn.caijiajia.collectioncore.repository.PredictCallPushCaseInfoBoRepository;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallPushCaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.*;


/**
 * @author xiongzixuan.
 * @date 2022/2/20.
 */
@Service
@Slf4j
public class PredictCallCasePushExecutor extends BatchExecutor<PredictCallPushCaseInfo, PredictCallPushCaseContext> {

    @Autowired
    private Configs configs;

    @Autowired
    private PredictCallPushCaseInfoBoRepository predictCallPushCaseInfoBoRepository;

    @Autowired
    private PredictCallPushCaseService predictCallPushCaseService;

    @Override
    public BatchData<PredictCallPushCaseInfo, PredictCallPushCaseContext> getBatchData(BatchData<PredictCallPushCaseInfo, PredictCallPushCaseContext> data) {
        PredictCallPushCaseContext context = data.getParam();
        PredictCallPushCaseConfigBo configBo = configs.getPredictCallPushCaseConfigBo();
        List<PredictCallPushCaseInfo> pushCaseInfos = predictCallPushCaseInfoBoRepository.select(new Date(), context.getBatchNo(), WAIT_PUSH.name(), configBo.getPageSize());
        data.setData(pushCaseInfos);
        return data;//predict_call_push_case_info ： 小于当天，批次号，待推送，分页数
    }


    /**
     * 批量案件处理
     *
     * @param data
     */
    @Override
    public void execute(BatchData<PredictCallPushCaseInfo, PredictCallPushCaseContext> data) {
        // 并发批量处理案件，最后会调用handle方法
        super.execute(data);
        // 组装文件：增加两个字段：city、activeFlag  根据客户号获取城市?
        File file = predictCallPushCaseService.buildPushFile(data.getParam());

        if (file != null) {
            // 调用亿讯接口推送文件
            PredictCallPushCase2YiXunResp resp = predictCallPushCaseService.pushCase(file);
            // 推送完文件的后置处理
            predictCallPushCaseService.postPushCase(data.getParam(), resp, file);
        }
    }


    /**
     * 过滤推送案件
     *
     * @param predictCallPushCaseInfo predictCallPushCaseInfo
     * @param batchData batchData
     * @throws Exception Exception
     */
    @Override
    public void handle(PredictCallPushCaseInfo predictCallPushCaseInfo, BatchData<PredictCallPushCaseInfo, PredictCallPushCaseContext> batchData) throws Exception {
        predictCallPushCaseService.filterPushCase(predictCallPushCaseInfo, batchData.getParam());
    }


    @Override
    protected int getThreadNum() {
        return configs.getPredictCallPushCaseConfigBo().getThreadNum();
    }



}
