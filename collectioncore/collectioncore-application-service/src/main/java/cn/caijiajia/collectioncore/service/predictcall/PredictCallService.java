package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.config.structmap.PredictCallStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.*;
import cn.caijiajia.collectioncore.repository.*;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.BatchJobStatusAddReq;
import cn.caijiajia.collectionengine.req.PredictCallExecuteRoundStrategyReq;
import cn.caijiajia.collectionengine.resp.BatchJobStatusResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.TnqBillClientV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.constants.CollectioncoreConstants.PREDICT_CALL_CASE_PUSH_JOB;
import static cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants.*;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.*;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.DONE;


@Service
@Slf4j
public class PredictCallService {

    @Autowired
    private PredictCallStructMapper predictCallStructMapper;

    @Autowired
    private PredictCallPushCaseInfoBoRepository predictCallPushCaseInfoBoRepository;

    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;







    /**
     * 保存预测外呼案件
     *
     * @param predictCallPushCaseInfoAddReqs
     */
    public void saveCase(List<PredictCallPushCaseInfoAddReq> predictCallPushCaseInfoAddReqs) {
        List<PredictCallPushCaseInfo> pushCaseInfos = predictCallPushCaseInfoAddReqs.stream().map(e -> {
            PredictCallPushCaseInfo predictCallPushCaseInfo = predictCallStructMapper.mapPredictCallPushCaseInfo(e);
            Date now = new Date();
            predictCallPushCaseInfo.setCreatedAt(now);
            predictCallPushCaseInfo.setUpdatedAt(now);
            return predictCallPushCaseInfo;
        }).collect(Collectors.toList());
        predictCallPushCaseInfoBoRepository.saveAllIgnore(pushCaseInfos);
    }



    /**
     * 预测外呼补跑策略及名单
     * @param strategyCode
     * @param newBatchNo
     */
    public void runAgainPredictCallStrategy(String strategyCode, String newBatchNo) {
        // 查询策略执行job是否已完成
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String nowStr = DateUtils.convert2Str(currentDate, DateUtils.YMDHMS2);
        // 查询上一批次执行策略job是否完成
        BatchJobStatusResp strategyJob = collectionengineFeignClient.getBatchJobStatus(nowStr, JobTypeEnum.PREDICT_CALL_STRATEGY_JOB.name());
        if (strategyJob == null || !StringUtils.equals(strategyJob.getStatus(), DONE.name())) {
            throw new CjjClientException(PREDICT_CALL_STRATEGY_JOB_RUNNING_CODE, PREDICT_CALL_STRATEGY_JOB_RUNNING_MSG);
        }
        // 将今日上一批次待推送案件置为失效
        predictCallPushCaseInfoBoRepository.update(currentDate, INVALID.name(), strategyJob.getBatchNo());
        // 将推送job状态改为done
        BatchJobStatusAddReq req = BatchJobStatusAddReq.builder()
                .jobType(PREDICT_CALL_CASE_PUSH_JOB)
                .batchNo(strategyJob.getBatchNo())
                .targetStatus(DONE.name())
                .build();
        collectionengineFeignClient.updateBatchJobStatus(req);
        // 生成新的策略执行任务
        PredictCallExecuteRoundStrategyReq predictCallExecuteRoundStrategyReq = PredictCallExecuteRoundStrategyReq.builder()
                .strategyCode(strategyCode)
                .batchNo(newBatchNo)
                .build();
        collectionengineFeignClient.executePredictCallRoundStrategy(predictCallExecuteRoundStrategyReq);
    }































}
