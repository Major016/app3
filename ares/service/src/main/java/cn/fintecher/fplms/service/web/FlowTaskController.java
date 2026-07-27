package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.entity.domain.FlowTask;
import cn.fintecher.fplms.entity.domain.QFlowTask;
import cn.fintecher.fplms.service.model.request.FlowTaskAddRequest;
import cn.fintecher.fplms.service.model.request.FlowTaskQueryRequestBase;
import cn.fintecher.fplms.service.model.request.FlowTaskUpdateRequest;
import cn.fintecher.fplms.service.model.response.CheckCategoryResponse;
import cn.fintecher.fplms.service.model.response.FlowTaskQueryResponse;
import cn.fintecher.fplms.service.model.response.FlowTaskResponse;
import cn.fintecher.fplms.service.repository.FlowTaskRepository;
import cn.fintecher.fplms.service.service.FlowTaskService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: jian.li
 * @Description: 工作流相关接口
 * @Date 2018/10/18
 */
@RestController
@RequestMapping("/api/flowTask")
@Api(value = "审批管理相关接口")
public class FlowTaskController {
    private static final Logger logger = LoggerFactory.getLogger(FlowTaskController.class);
    @Autowired
    private FlowTaskRepository flowTaskRepository;
    @Autowired
    private FlowTaskService flowTaskService;

    @ApiOperation(value = "查询审批流列表", notes = "查询审批流列表")
    @GetMapping(value = "/queryFlowTaskList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public Page<FlowTaskQueryResponse> queryFlowTaskList(Pageable pageable, FlowTaskQueryRequestBase flowTaskQueryRequest) {
        return flowTaskService.queryFlowTaskList(pageable, flowTaskQueryRequest);
    }

    @ApiOperation(value = "查看审批流", notes = "查看审批流")
    @GetMapping(value = "/getFlowTask")
    public FlowTaskResponse getFlowTask(@RequestParam Long id) {
        return flowTaskService.getFlowTask(id);
    }

    @ApiOperation(value = "增加审批流", notes = "增加审批流")
    @PostMapping(value = "/addFlowTask")
    public ResponseEntity<Map<String, Object>> addFlowTask(@RequestBody @Valid FlowTaskAddRequest flowTaskAddRequest,
                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        Map<String, Object> result = new HashMap<>(2);
        Optional<FlowTask> taskOld = flowTaskRepository.findByApplyCategory(flowTaskAddRequest.getApplyCategory());
        if(!taskOld.isPresent()){
            flowTaskService.addFlowTask(flowTaskAddRequest, userModel);
            result.put("result","200");
            result.put("description","添加成功！");
        }else{
            result.put("result","201");
            result.put("description","该审批类型已有审批流程");
        }
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "更新审批流", notes = "更新审批流")
    @PutMapping(value = "/updateFlowTask")
    public ResponseEntity<Map<String, Object>> updateFlowTask(@RequestBody @Valid FlowTaskUpdateRequest flowTaskUpdateRequest,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        Map<String, Object> result = new HashMap<>();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QFlowTask qFlowTask = QFlowTask.flowTask;
        booleanBuilder.and(qFlowTask.applyCategory.eq(flowTaskUpdateRequest.getApplyCategory()));
        booleanBuilder.and(qFlowTask.id.ne(flowTaskUpdateRequest.getId()));
        Optional<FlowTask> taskOld = flowTaskRepository.findOne(booleanBuilder);
        if(!taskOld.isPresent()){
            flowTaskService.updateFlowTask(flowTaskUpdateRequest, userModel);
            result.put("result","200");
            result.put("description","添加成功！");
        }else{
            result.put("result","201");
            result.put("description","该审批类型已有审批流程");
        }
        return ResponseEntity.ok().body(result);
    }


    /**
     * 这个检查接口在申请的时候会预检查一下审批流，如果没有会让先配置审批流
     *
     * @param applyCategory
     * @param userModel
     * @return
     */
    @ApiOperation(value = "检查审批流", notes = "检查审批流")
    @GetMapping(value = "/checkApplyCategory")
    public ResponseEntity<CheckCategoryResponse> getFlowTask(@RequestParam ApplyCategory applyCategory,
                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }
}
