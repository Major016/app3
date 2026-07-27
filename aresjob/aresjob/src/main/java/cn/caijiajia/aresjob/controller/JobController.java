package cn.caijiajia.aresjob.controller;

import cn.caijiajia.aresjob.common.req.GetJobStatusReq;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * Job相关接口
 *
 * @author shijianpeng
 */
@Api(tags = "Job管理")
@RestController
@RequestMapping("/job")
public class JobController {
    @Resource
    private PlcBatchJobService plcBatchJobService;

    /**
     * 查询Job执行状态,使用方：DP
     *
     * @param req 查询请求
     * @return CommonResult<Integer>
     */
    @ApiOperation(value = "查询Job执行状态", notes = "根据批次号、任务类型和租户编码查询Job是否有已完成任务,返回1表示有已完成任务,0表示无已完成任务")
    @GetMapping("/status")
    public CommonResult<Integer> getJobStatus(@Valid GetJobStatusReq req) {
        return CommonResultUtil.success(plcBatchJobService.getJobStatus(req));
    }

}
