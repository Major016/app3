package cn.fintecher.fplms.service.feign;

import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.model.response.PageBean;
import cn.fintecher.fplms.service.model.response.RecommendFeignCaseInfoVO;
import cn.fintecher.fplms.service.model.response.RecommendFeignPollCaseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionEngineFeignClient
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:46 PM
 * @description:
 */
@FeignClient(value = "collectionengine", path = "collectionengine")
public interface CollectionEngineFeignClient {

    /**
     * 获取推荐案件
     * @param collectorId 催收员id(即user表主键)
     * @return
     */
    @GetMapping("case/recommend/{collectorId}")
    RecommendFeignPollCaseVO getRecommend(@PathVariable(value = "collectorId") Long collectorId);

    /**
     * 更新案件信息
     * @return {"code":200,"message":"成功"}
     */
    @PutMapping("recommend/caseinfo")
    String updateCase(@RequestBody RecommendUpdateCaseInfoRequest request);

    /**
     * 查询推荐案件信息
     * @param caseNumber 催收员id(即user表主键)
     * @return
     */
    @GetMapping("recommend/caseinfo")
    RecommendFeignCaseInfoVO queryCaseInfo(@RequestParam(value = "caseNumber") String caseNumber);


    @ApiOperation(value = "查询空跑任务", notes = "查询空跑任务", httpMethod = "POST")
    @PostMapping(value = "collectionEmptyTask/taskList")
    public PageBean<CollectionEmptyTask> taskList(@RequestBody EmptyTaskRequest emptyTaskRequest);


    @ApiOperation(value = "新增空跑任务", notes = "新增空跑任务", httpMethod = "POST")
    @PostMapping(value = "collectionEmptyTask/addTask")
    public CommonResult addtask(@RequestBody AddEmptyTaskRequest addEmptyTaskRequest) ;

    @ApiOperation(value = "查询空跑流程配置", notes = "查询空跑流程配置", httpMethod = "GET")
    @GetMapping(value = "collectionEmptyTask/getBizKey")
    public Map<String,String> addtask() ;

    @ApiOperation(value = "查询空跑下的任务明细", notes = "查询空跑下的任务明细", httpMethod = "POST")
    @PostMapping(value = "collectionEmptyTask/getTaskDetails")
    public PageBean<CollectionEmptyDetail> getTaskDetails(@RequestBody EmptyTaskDetailsQueryRequest emptyTaskDetailsQueryRequest ) ;
}
