package cn.caijiajia.aresplus.controller.rule;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.rule.RuleCodeService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeGetReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeListReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ruleController")
public class RuleController {
    @Resource
    private RuleCodeService ruleCodeService;

    @ApiOperation(value = "查询所有规则码", notes = "试跑规则码查询")
    @GetMapping(value = "/getEnableRule")
    public ResponseEntity<List<RuleCodeResponse>> getAllRuleCodes(@ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(ruleCodeService.getAllRuleCodes());
    }

    /**
     * 根据类型获取规则代码列表
     * 本方法通过HTTP请求参数中的类型来过滤并返回相应的规则代码列表
     * 使用了Spring的ResponseEntity来灵活控制返回的HTTP响应
     *
     * @param type 规则类型，用于过滤规则代码列表
     * @return 返回一个包含规则代码列表的ResponseEntity对象，包含HTTP状态码和数据体
     */
    @ApiOperation(value = "根据类型查询规则码", notes = "根据类型查询规则码")
    @GetMapping(value = "/getRuleCodesByType")
    public ResponseEntity<List<RuleCodeResponse>> getRuleCodesByType(@RequestParam("type")String type) {
        return ResponseEntity.ok().body(ruleCodeService.getRuleCodesByType(type));
    }

    /**
     * 协催规则码列表查询
     *
     * @param req       req
     * @return CommonResult<PageResponse < AssistRuleCodeListVo>>
     */
    @ApiOperation(value = "协催规则码列表查询", notes = "协催规则码列表查询")
    @PostMapping(value = "/assistRuleCode/list")
    public CommonResult<PageResponse<AssistRuleCodeListVo>> listAssistRuleCode(@Valid @RequestBody AssistRuleCodeListReq req) {
        PageResponse<AssistRuleCodeListVo> resultList = ruleCodeService.listAssistRuleCode(req);
        return new CommonResult<>(200, "", resultList);
    }

    /**
     * 新增协催规则码
     *
     * @param req       req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "新增协催规则码", notes = "新增协催规则码")
    @PostMapping(value = "/assistRuleCode/add")
    public CommonResult<?> addAssistRuleCode(@Valid @RequestBody AssistRuleCodeAddReq req) {
        ruleCodeService.addAssistRuleCode(req);
        return new CommonResult<>(true, 200, "新增成功");
    }

    /**
     * 更新协催规则码
     *
     * @param req       req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "更新协催规则码", notes = "更新协催规则码")
    @PostMapping(value = "/assistRuleCode/update")
    public CommonResult<?> updateAssistRuleCode(@Valid @RequestBody AssistRuleCodeUpdateReq req) {
        ruleCodeService.updateAssistRuleCode(req);
        return new CommonResult<>(true, 200, "更新成功");
    }

    /**
     * 协催规则码详情
     *
     * @param req       req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "协催规则码详情", notes = "协催规则码详情")
    @PostMapping(value = "/assistRuleCode/get")
    public CommonResult<AssistRuleCodeVo> getAssistRuleCode(@Valid @RequestBody AssistRuleCodeGetReq req) {
        AssistRuleCodeVo vo =  ruleCodeService.getAssistRuleCode(req);
        return new CommonResult<>(200, "", vo);
    }

}
