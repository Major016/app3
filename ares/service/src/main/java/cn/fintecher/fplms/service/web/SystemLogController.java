package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.entity.managentment.QSystemLog;
import cn.fintecher.fplms.entity.managentment.SystemLog;
import cn.fintecher.fplms.service.model.request.SystemLogRequestBase;
import cn.fintecher.fplms.service.repository.SystemLogRepository;
import cn.fintecher.fplms.service.service.SystemLogService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 18:14
 * @Description:
 */

@RestController
@RequestMapping("api/systemLogController")
@Api(value = "系统日志管理")
public class SystemLogController {

    private static final Logger logger = LoggerFactory.getLogger(SystemLogController.class);

    @Autowired
    SystemLogRepository systemLogRepository;

    @Autowired
    private SystemLogService systemLogService;

    @ApiOperation(value = "根据条件查询所有的日志信息", notes = "根据条件查询所有的日志信息")
    @GetMapping(value = "/getAllSystemLogs")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query", value = "页数(0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query", value = "每页大小"),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序:属性名(asc|desc)")
    })
    public ResponseEntity<Page<SystemLog>> getAllSystemLogs(SystemLogRequestBase systemLogRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to get all system logs : {}", systemLogRequest);
        BooleanBuilder booleanBuilder = systemLogRequest.generateQueryBuilder();
        if (!OperatorUtil.isAdministrator(userModel)) {
            booleanBuilder.and(QSystemLog.systemLog.companyCode.eq(userModel.getCompanyCode()));
        }
        Sort sort = Sort.by(Sort.Direction.DESC, "operateTime");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SystemLog> systemLogRepositoryAll = systemLogRepository.findAll(booleanBuilder, pageable);
        return ResponseEntity.ok().body(systemLogRepositoryAll);
    }


    @ApiOperation(value = "获取session过期剩余时间", notes = "获取session过期剩余时间")
    @GetMapping(value = "/getSessionExpireTime")
    public ResponseEntity<Long> getSessionExpireTime(HttpServletRequest request) {
        return ResponseEntity.ok().body(systemLogService.getSessionExpireTime(request));
    }



}
