package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.TaskType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.service.model.request.TaskLogRequest;
import cn.fintecher.fplms.service.model.response.TaskLogResponse;
import cn.fintecher.fplms.service.service.CaseTaskLogService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**

 * @Description 队列日志接口类
 * @Date 2020/11/19 13:36
 **/
@RestController
@RequestMapping("/api/taskLogController")
@Api(value = "分案任务日志")
public class TaskLogController {

    private static org.slf4j.Logger logger = LoggerFactory.getLogger(TaskLogController.class);

    @Autowired
    private CaseTaskLogService caseTaskLogService;


    @ApiOperation(value = "分页查询分案任务", notes = "分页查询分案任务")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    @GetMapping(value = "/getAll")
    public ResponseEntity<Page<TaskLogResponse>> getAll(@Valid TaskLogRequest taskLogRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to get all roles :{}", taskLogRequest);
        BooleanBuilder booleanBuilder = taskLogRequest.generateQueryBuilder();
        Sort sort  =new Sort(Sort.Direction.DESC,"createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return ResponseEntity.ok().body(caseTaskLogService.findAllTaskLog(booleanBuilder,pageable));
    }

    @ApiOperation(value = "试跑任务列表", notes = "试跑任务列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
        @GetMapping(value = "/tryToRunTaskLog")
    public ResponseEntity<Page<TaskLogResponse>> getTryToRunTaskLog(@Valid TaskLogRequest taskLogRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to get all roles :{}", taskLogRequest);
        BooleanBuilder booleanBuilder = taskLogRequest.generateQueryBuilder();
        Sort sort  =new Sort(Sort.Direction.DESC,"createdAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return ResponseEntity.ok().body(caseTaskLogService.findAllTaskLog(booleanBuilder,pageable));
    }
}
