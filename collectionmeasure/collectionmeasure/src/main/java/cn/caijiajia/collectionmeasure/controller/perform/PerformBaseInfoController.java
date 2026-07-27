package cn.caijiajia.collectionmeasure.controller.perform;

import cn.caijiajia.collectionmeasure.application.service.perform.PerformBaseInfoService;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.resp.PerformBaseInfoDetailsResp;
import cn.caijiajia.collectionmeasure.dto.resp.PerformBaseInfoListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/performanceBase")
@Api(value = "绩效base")
public class PerformBaseInfoController {

    @Autowired
    private PerformBaseInfoService performBaseInfoService;

    @ApiOperation("绩效base列表查询")
    @GetMapping("/list")
    public CommonResult<PageResponse> list(@Valid PerformBaseInfoListReq req){
        PageResponse<PerformBaseInfoListResp> res = performBaseInfoService.list(req);
        return CommonResult.ok(res);
    }

    @ApiOperation("绩效base详情查询")
    @GetMapping("/details")
    public CommonResult<PerformBaseInfoDetailsResp> details(@Valid PerformBaseInfoDetailsReq req){
        PerformBaseInfoDetailsResp res = performBaseInfoService.details(req);
        return CommonResult.ok(res);
    }

    @ApiOperation("绩效base批量新增")
    @PostMapping("/batchAdd")
    public CommonResult batchAdd(@Valid @RequestBody PerformBaseInfoBatchAddReq req){
        performBaseInfoService.batchAdd(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效base批量修改")
    @PostMapping("/batchUpdate")
    public CommonResult batchUpdate(@Valid @RequestBody PerformBaseInfoBatchUpdateReq req){
        performBaseInfoService.batchUpdate(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效base批量删除")
    @PostMapping("/batchDelete")
    public CommonResult batchDelete(@Valid @RequestBody PerformBaseInfoBatchDeleteReq req){
        performBaseInfoService.batchDelete(req);
        return CommonResult.ok();
    }

    @ApiOperation("绩效base列表搜索条件队列")
    @GetMapping("/queryBaseQueueList")
    public CommonResult<List<String>> queryBaseQueueList(@RequestParam(name = "queueName", required = false) String queueName){
        List<String> list = performBaseInfoService.queryBaseQueueList(queueName);
        return CommonResult.ok(list);
    }

    @ApiOperation("绩效base新增队列")
    @GetMapping("/queryQueueList")
    public CommonResult<List<String>> queryQueueList(@RequestParam(name = "queueName", required = false) String queueName,
                                                     @RequestParam(name = "tenantCode", required = false) String tenantCode){
        List<String> list = performBaseInfoService.queryQueueList(queueName, tenantCode);
        return CommonResult.ok(list);
    }
}
