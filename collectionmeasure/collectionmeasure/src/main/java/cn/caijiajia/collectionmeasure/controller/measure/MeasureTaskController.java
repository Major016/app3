package cn.caijiajia.collectionmeasure.controller.measure;

import cn.caijiajia.collectionmeasure.application.service.measure.MeasureTaskService;
import cn.caijiajia.collectionmeasure.application.utils.DownloadUtil;
import cn.caijiajia.collectionmeasure.application.utils.EasyExcelUtil;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Map;


/**
 * 测算结果
 *
 * @author duanchengmin
 * @version 1.0
 */
@Api(value = "测算结果管理")
@RestController
@RequestMapping("/task")
public class MeasureTaskController {
    @Resource
    private MeasureTaskService measureTaskService;

    @ApiOperation("方案实跑任务列表")
    @PostMapping("/list")
    public CommonResult<PageResponse<TaskListResp>> getTaskList(@Valid @RequestBody TaskListQueryReq req) {
        return CommonResult.ok(measureTaskService.getTaskList(req));
    }

    @ApiOperation("方案试跑任务列表")
    @PostMapping("/trial/list")
    public CommonResult<PageResponse<TaskListResp>> getTrialTaskList(@Valid @RequestBody TaskListQueryReq measureTaskQueryReq) {
        return CommonResult.ok(measureTaskService.getTrialTaskList(measureTaskQueryReq));
    }

    @ApiOperation("方案试跑任务明细")
    @PostMapping("/trial/detail")
    public CommonResult<TaskResultDetailPageResp<Map<String, String>>> getTrialTaskDetail(@Valid @RequestBody TaskDetailQueryReq taskDetailQueryReq) {
        return CommonResult.ok(measureTaskService.getTrialTaskDetailForView(taskDetailQueryReq));
    }

    @ApiOperation("方案实跑任务删除")
    @PostMapping("/delete")
    public CommonResult<?> deleteTask(@Valid @RequestBody TaskDeleteReq req) {
        measureTaskService.deleteTask(req);
        return CommonResult.ok();
    }

    @ApiOperation("方案试跑任务删除")
    @PostMapping("/trial/delete")
    public CommonResult<?> deleteTrialTask(@Valid @RequestBody TrialTaskDeleteReq req) {
        measureTaskService.deleteTrialTask(req);
        return CommonResult.ok();
    }

    @ApiOperation("方案实跑任务明细下载")
    @GetMapping("/detail/download")
    public void downloadTaskDetail(@Valid TaskResultDownloadReq req, HttpServletResponse response) {
        TaskResultDownloadResp resp;
        try {
            resp = measureTaskService.downloadTaskDetail(req);
        } catch (Exception e) {
            DownloadUtil.downloadStringAsTxt(response, "error", e.getMessage());
            return;
        }
        EasyExcelUtil.downloadCsv(response, resp.getFileName(), resp.getHead(), resp.getData());
    }

    @ApiOperation("方案试跑任务明细下载")
    @GetMapping("/trial/detail/download")
    public void downloadTrialTaskDetail(@Valid TaskResultDownloadReq req, HttpServletResponse response) {
        TaskResultDownloadResp resp;
        try {
            resp = measureTaskService.downloadTrialTaskDetail(req);
        } catch (Exception e) {
            DownloadUtil.downloadStringAsTxt(response, "error", e.getMessage());
            return;
        }
        EasyExcelUtil.downloadCsv(response, resp.getFileName(), resp.getHead(), resp.getData());
    }

    @ApiOperation("方案实跑任务明细发送")
    @PostMapping("/detail/send")
    public CommonResult<?> sendTaskDetail(@Valid @RequestBody TaskResultSendReq req) {
        measureTaskService.sendTaskDetail(req);
        return CommonResult.ok();
    }

    @ApiOperation("方案试跑任务明细发送")
    @PostMapping("/trial/detail/send")
    public CommonResult<?> sendTrialTaskDetail(@Valid @RequestBody TaskResultSendReq req) {
        measureTaskService.sendTrialTaskDetail(req);
        return CommonResult.ok();
    }

    @ApiOperation("方案任务重跑")
    @PostMapping("/rerun")
    public CommonResult<?> rerunTask(@Valid @RequestBody RerunTaskReq req) {
        measureTaskService.rerunTask(req);
        return CommonResult.ok();
    }

}
