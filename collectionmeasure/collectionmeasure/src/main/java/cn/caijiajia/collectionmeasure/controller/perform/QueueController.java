package cn.caijiajia.collectionmeasure.controller.perform;

import cn.caijiajia.collectionmeasure.application.service.perform.QueueService;
import cn.caijiajia.collectionmeasure.dto.req.QueueChooseListReq;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.QueueListResp;
import cn.caijiajia.collectionmeasure.dto.resp.QueueObjectListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 队列
 *
 * @author shijianpeng
 */
@Api(value = "队列")
@RestController
@RequestMapping("/queue")
public class QueueController {
    @Resource
    private QueueService queueService;

    /**
     * 队列接口
     *
     * @param tenantCode 租户编码
     * @return 队列列表
     */
    @ApiOperation(value = "队列接口", notes = "队列接口")
    @GetMapping("/list")
    public CommonResult<QueueListResp> getQueueList(@RequestParam(name = "tenantCode", required = false) String tenantCode) {
        QueueListResp queueListResp = queueService.getQueueList(tenantCode);
        return CommonResult.ok(queueListResp);
    }

    /**
     * 查询所有队列对象的接口
     *
     * @param tenantCode 租户编码
     * @return 队列对象列表
     */
    @ApiOperation(value = "队列编码及名称接口", notes = "查询所有队列对象的接口")
    @GetMapping("/queueObjectList")
    public CommonResult<QueueObjectListResp> getQueueObjectList(@RequestParam(name = "tenantCode", required = false) String tenantCode) {
        QueueObjectListResp queueListResp = queueService.getQueueObjectList(tenantCode);
        return CommonResult.ok(queueListResp);
    }

    /**
     * 指标选择队列接口
     *
     * @param req 指标选择队列参数
     * @return 队列列表
     */
    @ApiOperation(value = "指标选择队列接口", notes = "指标选择队列接口-废弃")
    @GetMapping("/indexChooseList")
    public CommonResult<QueueListResp> indexChooseList(@RequestBody @Valid QueueChooseListReq req) {
        QueueListResp queueListResp = queueService.indexChooseList(req);
        return CommonResult.ok(queueListResp);
    }
}
