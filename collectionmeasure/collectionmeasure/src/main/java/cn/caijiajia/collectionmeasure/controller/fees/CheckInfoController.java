package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.service.fees.CheckInfoService;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoPageReq;
import cn.caijiajia.collectionmeasure.dto.req.FeeCheckInfoCancelReq;
import cn.caijiajia.collectionmeasure.dto.resp.CheckInfoPageResp;
import cn.caijiajia.collectionmeasure.dto.resp.CheckInfoSumResp;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author admin
 */
@RestController
@Api(value = "账单管理")
@RequestMapping("/fee/check")
@Slf4j
public class CheckInfoController {

    @Autowired
    private CheckInfoService checkInfoService;

    /**
     * 新增账单
     * @param req CheckInfoAddOrUpdateReq
     * @return  CommonResult
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增账单")
    public CommonResult add(@RequestBody@Validated CheckInfoAddOrUpdateReq req){
        checkInfoService.add(req);
        return CommonResult.ok();
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询账单信息")
    public CommonResult<PageResponse<CheckInfoPageResp>> page(@RequestBody@Validated CheckInfoPageReq req){
        PageResponse<CheckInfoPageResp> res=checkInfoService.page(req);
        return CommonResult.ok(res);
    }

    /**
     * 修改账单
     * @param req CheckInfoAddOrUpdateReq
     * @return CommonResult
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改账单")
    public CommonResult update(@RequestBody@Validated CheckInfoAddOrUpdateReq req){
        checkInfoService.update(req);
        return CommonResult.ok();
    }

    /**
     * 作废账单
     * @param req FeeCheckInfoCancelReq
     * @return CommonResult
     */
    @PostMapping("/cancel")
    @ApiOperation(value = "作废账单")
    public CommonResult cancel(@RequestBody@Validated FeeCheckInfoCancelReq req){
        checkInfoService.cancel(req.getId());
        return CommonResult.ok();
    }
}
