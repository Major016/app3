package cn.fintecher.fplms.service.web;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/12/30 15:25
 */
@RestController
@RequestMapping("/api/eliminateStrategyController")
@Api(value = "规则剔除策略执行")
public class EliminateStrategyController {

    private static final Logger logger = LoggerFactory.getLogger(EliminateStrategyController.class);






    @ApiOperation(value = "执行规则剔除策略", notes = "执行规则剔除策略")
    @GetMapping(value = "/executeRuleEliminateStrategy")
    public ResponseEntity<Void> executeRuleEliminateStrategy() {
        logger.info("REST request to executeRuleEliminateStrategy");

        return ResponseEntity.ok().build();
    }
    @ApiOperation(value = "执行所有实体ID策略", notes = "执行所有实体ID策略")
    @GetMapping(value = "/executeAllEntityIdStrategy")
    public ResponseEntity<Void> executeAllEntityIdStrategy() {
        logger.info("REST request to executeAllEntityIdStrategy");
        return ResponseEntity.ok().build();
    }
}
