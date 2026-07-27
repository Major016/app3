package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.bo.RecommendJobConfigBo;
import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.service.RecommendCaseInfoService;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfo;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/15
 */
@Slf4j
@JobInfo(jobName = "recommendCaseStatusResetJob")
public class RecommendCaseStatusResetJob extends JobExecutor {
    @Autowired
    private Configs configs;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private RecommendCaseInfoService recommendCaseInfoService;

    @Override
    public JobResult execute(String externalData) {
        RecommendJobConfigBo recommendJobConfigBo = configs.getRecommendJobConfigBo();
        Date date = DateUtils.addMinutes(new Date(), recommendJobConfigBo.getCaseStatusResetInterval() * (-1));
        log.info("【RecommendCaseStatusResetJob】开始处理 {} 之前的PROCESSING状态将被重置", date);
        int updateCount = 0;
        List<RecommendCaseInfo> allRecommendCaseInfoList = recommendCaseInfoMapper.selectByCaseStatusAndUpdatedAt(CaseStatusEnum.PROCESSING.name(), date);
        if (CollectionUtils.isNotEmpty(allRecommendCaseInfoList)) {
            List<List<RecommendCaseInfo>> recommendCaseInfoPageList = Lists.partition(allRecommendCaseInfoList, configs.getSqlBatchSaveMaxSize());
            recommendCaseInfoPageList.forEach(recommendCaseInfoList -> {
                List<RecommendCaseInfo> list = recommendCaseInfoList.stream()
                        .map(recommendCaseInfoService::autoReleaseCaseWhenProcessing)
                        .collect(Collectors.toList());
                recommendCaseInfoMapper.batchUpdate(list);
            });
            updateCount = allRecommendCaseInfoList.size();
        }
        log.info("【RecommendCaseStatusResetJob】 执行完成 更新数目count:{} ", updateCount);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
