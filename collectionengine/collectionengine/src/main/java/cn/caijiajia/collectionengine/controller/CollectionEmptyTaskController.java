package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyDetail;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTask;
import cn.caijiajia.collectionengine.dto.AddEmptyTaskRequest;
import cn.caijiajia.collectionengine.dto.EmptyTaskDetailsQueryRequest;
import cn.caijiajia.collectionengine.dto.EmptyTaskRequest;
import cn.caijiajia.collectionengine.form.CommonResult;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.service.CollectionEmptyTaskDetailService;
import cn.caijiajia.collectionengine.service.CollectionEmptyTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 13:20
 */

@RestController
@RequestMapping("/collectionEmptyTask")
@Api("分案空跑接口")
public class CollectionEmptyTaskController {

    @Autowired
    private CollectionEmptyTaskService collectionEmptyTaskService;

    @Autowired
    private CollectionEmptyTaskDetailService collectionEmptyTaskDetailService;

    @ApiOperation(value = "查询空跑任务", notes = "查询空跑任务", httpMethod = "POST")
    @PostMapping(value = "/taskList")
    public PageBean<CollectionEmptyTask> taskList(@RequestBody EmptyTaskRequest emptyTaskRequest) throws Exception {
        return collectionEmptyTaskService.queryEmptyTask(emptyTaskRequest);
    }


    @ApiOperation(value = "新增空跑任务", notes = "新增空跑任务", httpMethod = "POST")
    @PostMapping(value = "/addTask")
    public Object addtask(@RequestBody AddEmptyTaskRequest addEmptyTaskRequest) throws Exception {
        collectionEmptyTaskService.addEmptyTask(addEmptyTaskRequest);
        return new CommonResult(true, 200, "创建分案空跑任务成功！");
    }

    @ApiOperation(value = "查询空跑流程配置", notes = "查询空跑流程配置", httpMethod = "GET")
    @GetMapping(value = "/getBizKey")
    public Object addtask() throws Exception {
        return collectionEmptyTaskService.getBizKey();
    }

    @ApiOperation(value = "查询空跑下的任务明细", notes = "查询空跑下的任务明细", httpMethod = "POST")
    @PostMapping(value = "/getTaskDetails")
    public PageBean<CollectionEmptyDetail> getTaskDetails(@RequestBody EmptyTaskDetailsQueryRequest emptyTaskDetailsQueryRequest ) throws Exception {
        return collectionEmptyTaskDetailService.queryEmptyTaskDetails(emptyTaskDetailsQueryRequest);
    }
}
