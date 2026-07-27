package cn.caijiajia.collectionmeasure.controller.perform;

import cn.caijiajia.collectionmeasure.application.service.perform.ComparisonService;
import cn.caijiajia.collectionmeasure.dto.req.ComparisonAddReq;
import cn.caijiajia.collectionmeasure.dto.req.ComparisonInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.ComparisonInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 对照管理
 *
 * @author duanchengmin
 * @version 1.0
 */
@Api(value = "对照管理")
@RestController
@RequestMapping("/comparison")
public class ComparisonController {
    @Resource
    private ComparisonService comparisonService;

    @ApiOperation("添加对照")
    @PostMapping("/add")
    public CommonResult<?> add(@Valid @RequestBody ComparisonAddReq req) {
        comparisonService.addComparison(req);
        return CommonResult.ok();
    }

    @ApiOperation("对照编辑")
    @PostMapping("/update")
    public CommonResult<?> update(@Valid @RequestBody ComparisonAddReq req) {
        comparisonService.updateComparison(req);
        return CommonResult.ok();
    }

    @ApiOperation("查看、复制")
    @GetMapping("/detail")
    public CommonResult<ComparisonInfoResp> comparisonDetail(@RequestParam("comparisonCode") String comparisonCode) {
        ComparisonInfoResp comparisonInfoResp = comparisonService.getComparisonInfo(comparisonCode);
        return CommonResult.ok(comparisonInfoResp);
    }

    @ApiOperation("删除")
    @GetMapping("/delete")
    public CommonResult<?> deleteComparison(@RequestParam("comparisonCode") String comparisonCode) {
        comparisonService.deleteComparison(comparisonCode);
        return CommonResult.ok();
    }

    @ApiOperation("对照列表查询")
    @GetMapping("/list")
    public CommonResult<PageResponse<ComparisonInfoResp>> listComparison(ComparisonInfoReq req) {
        return CommonResult.ok(comparisonService.listComparison(req));
    }
}
