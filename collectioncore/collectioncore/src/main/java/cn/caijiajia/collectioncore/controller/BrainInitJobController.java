package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.aidecision.BrainInitJobExecuteRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.job.aidecision.BrainCaseInitJob;
import cn.caijiajia.collectioncore.job.aidecision.BrainScheduleInitJob;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 大脑初始化 Job 验证接口
 *
 * @author claude
 * @date 2026/05/22
 */
@Slf4j
@RestController
@RequestMapping("/aidecision/brain-init-job")
@Api(tags = "大脑初始化 Job 验证接口")
public class BrainInitJobController {

    @Autowired
    private BrainCaseInitJob brainCaseInitJob;

    @Autowired
    private BrainScheduleInitJob brainScheduleInitJob;

    /**
     * 手动执行大脑案件初始化 Job
     *
     * @param request 执行请求
     * @return Job 执行结果
     */
    @PostMapping("/case/execute")
    @ApiOperation("手动执行大脑案件初始化 Job")
    public ResultDto<JobResult> executeCaseInit(@RequestBody BrainInitJobExecuteRequest request) {
        ShardingContext shardingContext = buildShardingContext(request);
        String externalData = request == null ? null : request.getExternalData();
        JobResult jobResult = brainCaseInitJob.execute(shardingContext, externalData);
        return ResultDto.success(jobResult);
    }

    /**
     * 手动执行大脑 Schedule 初始化 Job
     *
     * @param request 执行请求
     * @return Job 执行结果
     */
    @PostMapping("/schedule/execute")
    @ApiOperation("手动执行大脑 Schedule 初始化 Job")
    public ResultDto<JobResult> executeScheduleInit(@RequestBody BrainInitJobExecuteRequest request) {
        ShardingContext shardingContext = buildShardingContext(request);
        String externalData = request == null ? null : request.getExternalData();
        JobResult jobResult = brainScheduleInitJob.execute(shardingContext, externalData);
        return ResultDto.success(jobResult);
    }

    private ShardingContext buildShardingContext(BrainInitJobExecuteRequest request) {
        if (request == null || request.getShardingContext() == null) {
            return null;
        }
        BrainInitJobExecuteRequest.ShardingContextReq contextReq = request.getShardingContext();
        return ShardingContext.builder()
                .shardingItem(defaultInt(contextReq.getShardingItem(), 0))
                .shardingTotal(defaultInt(contextReq.getShardingTotal(), 0))
                .compensationFlag(Boolean.TRUE.equals(contextReq.getCompensationFlag()))
                .shardingId(contextReq.getShardingId())
                .build();
    }

    private int defaultInt(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }
}
