package cn.caijiajia.collectionmeasure.controller.measure;


import cn.caijiajia.collectionmeasure.application.service.compute.ComputeExpressionService;
import cn.caijiajia.collectionmeasure.dto.req.ComputeExpressionInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @Auther: Vinson
 * @Description: 测算指标管理相关接口
 * @Date: 15:57 2023/07/18
 */

@RestController
@RequestMapping("/compute")
@Api(value = "测算表达式相关接口")
public class ComputeExpressionController {
    @Resource
    private ComputeExpressionService computeExpressionService;

    @PostMapping("/expression/compile")
    @ApiOperation(value = "表达式编译", notes = "表达式编译接口")
    public CommonResult expressionCompile(@RequestBody @Valid ComputeExpressionInfoReq req) {
        computeExpressionService.expressionCompile(req);
        return CommonResult.ok();
    }

}
