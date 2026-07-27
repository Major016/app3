package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.DateStrategy;
import cn.fintecher.fplms.entity.domain.DateStrategyLog;
import cn.fintecher.fplms.service.model.request.DateStrategyRequest;
import cn.fintecher.fplms.service.service.DateStrategyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @ClassName: DateStratgyController
 * @Author: xixi.wang
 * @Date: 2020/11/20 15:42
 * @Version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/dateStrategyController")
@Api(value = "日期策略")
public class DateStrategyController {

    @Autowired
    DateStrategyService dateStrategyService;

    @GetMapping("/queryAllDateStrategyPage")
    @ApiOperation(value = "分页查询所有日期策略", notes = "条件分页查询日期策略")
    public ResponseEntity<Page<DateStrategy>> queryAllDateStrategyPage(Pageable pageable, DateStrategyRequest request){
        log.debug("REST request to find all date strategy ,{}", request);
        return ResponseEntity.ok().body(dateStrategyService.queryDateStrategyPage(pageable, request));
    }

    @GetMapping("/queryResponseEntityLogList")
    @ApiOperation(value = "查询某个日期策略的日志", notes = "查询某个日期策略的日志")
    public ResponseEntity<List<DateStrategyLog>> queryResponseEntityLogList(Long parentId){
        log.debug("REST request to find all date strategy log by parentId ,{}", parentId);
        return ResponseEntity.ok().body(dateStrategyService.queryDateStrategyLogList(parentId));
    }

    @GetMapping("/queryResponseEntityPassLogList")
    @ApiOperation(value = "查询某个日期策略已审批通过的日志", notes = "查询某个日期策略已审批通过的日志")
    public ResponseEntity<List<DateStrategyLog>> queryResponseEntityPassLogList(Long parentId){
        log.debug("REST request to find all date strategy pss log by parentId ,{}", parentId);
        return ResponseEntity.ok().body(dateStrategyService.queryResponseEntityPassLogList(parentId));
    }

    @GetMapping("/queryResponseEntityLogInfo")
    @ApiOperation(value = "查询某个日期策略的日志明细", notes = "查询某个日期策略的日志明细")
    public ResponseEntity<DateStrategyLog> queryResponseEntityLogInfo(Long id){
        log.debug("REST request to find date strategy log by id ,{}", id);
        return ResponseEntity.ok().body(dateStrategyService.queryDateStrategyLogInfo(id));
    }

    @PostMapping("/saveDateStrategy")
    @ApiOperation(value = "新增日期策略", notes = "新增日期策略")
    public ResponseEntity<DateStrategy> saveDateStrategy(@RequestBody DateStrategy dateStrategy, @ApiIgnore @CurrentOperator UserModel userModel){
        log.debug("REST request to add date strategy ,{}", dateStrategy);
        return ResponseEntity.ok().body(dateStrategyService.saveDateStrategy(dateStrategy, userModel));
    }

    @PutMapping("/updateDateStrategy")
    @ApiOperation(value = "修改日期策略", notes = "修改日期策略")
    public ResponseEntity<DateStrategy> updateDateStrategy(@RequestBody DateStrategy dateStrategy, @ApiIgnore @CurrentOperator UserModel userModel){
        log.debug("REST request to update date strategy ,{}", dateStrategy);
        return ResponseEntity.ok().body(dateStrategyService.saveDateStrategy(dateStrategy, userModel));
    }

    @PutMapping("/stopOrStartDateStrategy")
    @ApiOperation(value = "停/启用日期策略", notes = "停/启停用日期策略")
    public ResponseEntity<Void> stopOrStartDateStrategy(@RequestBody DateStrategy dateStrategy, UserModel userModel){
        log.debug("REST request to stop date strategy ,{}", dateStrategy.getId());
        dateStrategyService.stopOrStartDateStrategy(dateStrategy.getId(), userModel);
        return ResponseEntity.ok().build();
    }
}
