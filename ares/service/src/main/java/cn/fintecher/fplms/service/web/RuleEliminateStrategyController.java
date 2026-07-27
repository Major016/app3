package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RuleEliminateStrategy;
import cn.fintecher.fplms.entity.domain.RuleEliminateStrategyLog;
import cn.fintecher.fplms.service.model.request.RuleEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.response.EntityStrategyFieldModel;
import cn.fintecher.fplms.service.service.RuleEliminateStrategyService;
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
 * @ClassName: RuleEliminateStrategyController
 * @Author: xixi.wang
 * @Date: 2020/11/24 10:51
 * @Version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/ruleEliminateStrategyController")
@Api(value = "规则剔除策略")
public class RuleEliminateStrategyController {

    @Autowired
    RuleEliminateStrategyService ruleEliminateStrategyService;

    @GetMapping("/queryAllRuleEliminateStrategyPage")
    @ApiOperation(value = "分页查询所有规则剔除策略", notes = "条件分页查询规则剔除策略")
    public ResponseEntity<Page<RuleEliminateStrategy>> queryAllRuleEliminateStrategyPage(Pageable pageable, RuleEliminateStrategyRequest request){
        log.debug("REST request to find all rule eliminate strategy ,{}", request);
        return ResponseEntity.ok().body(ruleEliminateStrategyService.queryRuleEliminateStrategyPage(pageable, request));
    }

    @GetMapping("/queryRuleEliminateStrategy")
    @ApiOperation(value = "查询某个规则剔除策略", notes = "查询某个规则剔除策略")
    public ResponseEntity<RuleEliminateStrategy> queryRuleEliminateStrategy(RuleEliminateStrategy ruleEliminateStrategy){
        log.debug("REST request to find rule eliminate strategy by id ,{}", ruleEliminateStrategy.getId());
        return ResponseEntity.ok().body(ruleEliminateStrategyService.queryRuleEliminateStrategyById(ruleEliminateStrategy.getId()));
    }

    @PostMapping("/saveRuleEliminateStrategy")
    @ApiOperation(value = "新增规则剔除策略", notes = "新增规则剔除策略")
    public ResponseEntity<RuleEliminateStrategy> saveRuleEliminateStrategy(@RequestBody RuleEliminateStrategy ruleEliminateStrategy, @ApiIgnore @CurrentOperator UserModel userModel){
        log.debug("REST request to add rule eliminate strategy ,{}", ruleEliminateStrategy);
        return ResponseEntity.ok().body(ruleEliminateStrategyService.saveRuleEliminateStrategy(ruleEliminateStrategy, userModel));
    }

    @GetMapping("/queryRuleEliminateStrategyLog")
    @ApiOperation(value = "通过Id查询规则剔除审批记录详情", notes = "通过Id查询规则剔除审批记录详情")
    public ResponseEntity<RuleEliminateStrategyLog> queryRuleEliminateStrategyLog(Long id){
        return ResponseEntity.ok(ruleEliminateStrategyService.queryRuleEliminateStrategyLog(id));
    }

    @PutMapping("/updateRuleEliminateStrategy")
    @ApiOperation(value = "修改规则剔除策略", notes = "修改规则剔除策略")
    public ResponseEntity<RuleEliminateStrategy> updateRuleEliminateStrategy(@RequestBody RuleEliminateStrategy ruleEliminateStrategy, @ApiIgnore @CurrentOperator UserModel userModel){
        log.debug("REST request to update rule eliminate strategy ,{}", ruleEliminateStrategy);
        return ResponseEntity.ok().body(ruleEliminateStrategyService.saveRuleEliminateStrategy(ruleEliminateStrategy, userModel));
    }

    @PutMapping("/stopOrStartRuleEliminateStrategy")
    @ApiOperation(value = "停/启用规则剔除策略", notes = "停/启用规则剔除策略")
    public ResponseEntity<Void> stopOrStartRuleEliminateStrategy(@RequestBody RuleEliminateStrategy ruleEliminateStrategy, UserModel userModel){
        log.debug("REST request to stop rule eliminate strategy ,{}", ruleEliminateStrategy.getId());
        ruleEliminateStrategyService.stopOrStartRuleEliminateStrategy(ruleEliminateStrategy.getId(), userModel);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/queryRuleEliminateStrategyLogList")
    @ApiOperation(value = "通过规则剔除id查询审批记录", notes = "通过规则剔除id查询审批记录")
    public ResponseEntity<Page<RuleEliminateStrategyLog>> queryRuleEliminateStrategyLogList(Pageable pageable, RuleEliminateStrategy ruleEliminateStrategy){
        return ResponseEntity.ok().body(ruleEliminateStrategyService.queryRuleEliminateStrategyLogList(ruleEliminateStrategy.getId(), pageable));
    }

    @ApiOperation(value = "获取支持的规则剔除字段", notes = "获取支持的规则剔除字段")
    @GetMapping(value = "/getRuleEliminateFields")
    public ResponseEntity<List<EntityStrategyFieldModel>> getRuleEliminateFields( @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to getEntityFields");
        List<EntityStrategyFieldModel> modelList = ruleEliminateStrategyService.getEntityFields(userModel);
        return ResponseEntity.ok(modelList);
    }
}
