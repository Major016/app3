package cn.caijiajia.collectionmeasure.controller.measure;

import cn.caijiajia.collectionmeasure.application.service.measure.IndexInfoMgrService;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Auther: Vinson
 * @Description: 测算指标管理相关接口
 * @Date: 15:57 2023/07/14
 */

@RestController
@RequestMapping("/indexinfo")
@Api(value = "测算指标管理相关接口")
public class IndexInfoController {
    @Resource
    private IndexInfoMgrService indexInfoMgrService;

    @PostMapping("/list")
    @ApiOperation(value = "指标列表查询接口", notes = "指标列表查询")
    public CommonResult<PageResponse<MeasureIndexInfoResp>> indexInfoList(@RequestBody @Valid MeasureIndexInfoQueryReq req) {
        return CommonResult.ok(indexInfoMgrService.queryIndexInfoPage(req));
    }

    @PostMapping("/chooseList")
    @ApiOperation(value = "选择指标列表查询接口", notes = "指标选择查询")
    public CommonResult<PageResponse<MeasureIndexInfoResp>> chooseList(@RequestBody @Valid IndexInfoChooseReq req) {
        return CommonResult.ok(indexInfoMgrService.chooseIndexInfoPage(req));
    }

    @PostMapping("/add")
    @ApiOperation(value = "指标信息新增接口", notes = "指标信息新增")
    public CommonResult indexInfoAdd(@RequestBody @Valid IndexInfoAddReq req) {
        indexInfoMgrService.indexInfoAdd(req);
        return CommonResult.ok();
    }

    @PutMapping("/modify")
    @ApiOperation(value = "指标信息编辑接口", notes = "指标信息编辑")
    public CommonResult indexInfoModify(@RequestBody @Valid IndexInfoModifyReq req) {
        indexInfoMgrService.indexInfoModify(req);
        return CommonResult.ok();
    }

    @GetMapping("/detail")
    @ApiOperation(value = "指标信息详情接口", notes = "指标信息详情")
    public CommonResult<MeasureIndexDetailResp> indexInfoDetail(@RequestParam("indexCode") String indexCode) {
        return CommonResult.ok(indexInfoMgrService.indexInfoDetail(indexCode));
    }

    @PostMapping("/getIndexAllList")
    @ApiOperation(value = "根据指标code集合查询所有指标信息树接口", notes = "根据指标code集合查询指标信息树")
    public CommonResult<List<MeasureIndexInfoResp>> queryIndexTreeList(@RequestBody @Valid IndexInfoAllListReq req) {
        return CommonResult.ok(indexInfoMgrService.getIndexAllListByIndexCodes(req.getIndexCodes()));
    }

    @GetMapping("/generateCode")
    @ApiOperation(value = "指标代码自动生成接口", notes = "指标代码自动生成接口")
    public CommonResult<String> generateIndexCode(@RequestParam(value = "indexSource", required = false) String indexSource) {
        return CommonResult.ok(indexInfoMgrService.generateIndexCode(indexSource));
    }

}

