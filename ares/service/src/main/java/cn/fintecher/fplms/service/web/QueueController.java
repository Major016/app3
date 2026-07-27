package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.domain.vo.QueueNameRuleCodeVo;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 队列
 *
 * @author shijianpeng
 */
@Api(value = "队列相关接口")
@RestController
@RequestMapping("/api/queue")
public class QueueController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    @ApiOperation(value = "获取队列名称-规则码映射关系", notes = "获取队列名称-规则码映射关系")
    @GetMapping(value = "/queueName/ruleCode/list")
    public CommonResult<List<QueueNameRuleCodeVo>> getQueueNameRuleCodeList() {
        return caseInfoFeignClient.getQueueNameRuleCodeList();
    }
}
