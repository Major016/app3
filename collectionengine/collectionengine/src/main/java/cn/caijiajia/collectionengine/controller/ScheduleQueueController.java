package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.form.BaseResponse;
import cn.caijiajia.collectionengine.form.schedule.AddQueueReq;
import cn.caijiajia.collectionengine.form.schedule.QueryQueueListReq;
import cn.caijiajia.collectionengine.form.schedule.UpdateQueueReq;
import cn.caijiajia.collectionengine.service.ScheduleQueueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/schedule")
@Api("排班队列业务接口")
public class ScheduleQueueController {

    @Autowired
    private ScheduleQueueService queueService;

    @PostMapping("/queue/list")
    @ApiOperation(value = "获取排班队列列表", notes = "获取排班队列列表", httpMethod = "POST")
    public BaseResponse queueList(@RequestBody @Valid QueryQueueListReq req) {
        return BaseResponse.success(queueService.queryQueueByPage(req));
    }

    @PostMapping("/queue")
    @ApiOperation(value = "新增排班队列", notes = "新增排班队列", httpMethod = "POST")
    public BaseResponse addQueue(@RequestBody @Valid AddQueueReq req) {
        queueService.addQueue(req);
        return BaseResponse.success();
    }

    @PutMapping("/queue")
    @ApiOperation(value = "修改排班队列", notes = "修改排班队列", httpMethod = "PUT")
    public BaseResponse updateQueue(@RequestBody @Valid UpdateQueueReq req) {
        queueService.updateQueue(req);
        return BaseResponse.success();
    }

    @DeleteMapping("/queue/{id}/{isPreCheck}")
    @ApiOperation(value = "删除排班队列", notes = "删除排班队列", httpMethod = "DELETE")
    public BaseResponse deleteQueue(@PathVariable(value = "id") Long id,
                                    @PathVariable(value = "isPreCheck") Boolean isPreCheck) {
        return BaseResponse.success(queueService.deleteQueue(id,isPreCheck));
    }

    


}
