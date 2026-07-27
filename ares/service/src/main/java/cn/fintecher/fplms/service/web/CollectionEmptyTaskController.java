package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.service.feign.CollectionEngineFeignClient;
import cn.fintecher.fplms.service.model.request.AddEmptyTaskRequest;
import cn.fintecher.fplms.service.model.request.CollectionEmptyTask;
import cn.fintecher.fplms.service.model.request.EmptyTaskRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import cn.fintecher.fplms.service.model.response.PageBean;
import cn.fintecher.fplms.service.model.response.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import cn.fintecher.fplms.service.model.request.*;

@RestController
@RequestMapping("/collectionEmptyTask")
@Api("分案空跑接口")
public class CollectionEmptyTaskController {

    @Autowired
    private CollectionEngineFeignClient collectionEngineFeignClient;

    @ApiOperation(value = "查询空跑任务", notes = "查询空跑任务", httpMethod = "POST")
    @PostMapping(value = "/taskList")
    public PageBean<CollectionEmptyTask> taskList(@RequestBody EmptyTaskRequest emptyTaskRequest) throws Exception {
        return collectionEngineFeignClient.taskList(emptyTaskRequest);
    }


    @ApiOperation(value = "新增空跑任务", notes = "新增空跑任务", httpMethod = "POST")
    @PostMapping(value = "/addTask")
    public Object addtask(@RequestBody AddEmptyTaskRequest addEmptyTaskRequest) throws Exception {

        return  collectionEngineFeignClient.addtask(addEmptyTaskRequest);
    }

    @ApiOperation(value = "查询空跑流程配置", notes = "查询空跑流程配置", httpMethod = "GET")
    @GetMapping(value = "/getBizKey")
    public Object addtask() throws Exception {
        return collectionEngineFeignClient.addtask();
    }

    @ApiOperation(value = "查询空跑下的任务明细", notes = "查询空跑下的任务明细", httpMethod = "POST")
    @PostMapping(value = "/getTaskDetails")
    public PageBean<CollectionEmptyDetail> getTaskDetails(@RequestBody EmptyTaskDetailsQueryRequest emptyTaskDetailsQueryRequest ) throws Exception {
        return collectionEngineFeignClient.getTaskDetails(emptyTaskDetailsQueryRequest);
    }
}
