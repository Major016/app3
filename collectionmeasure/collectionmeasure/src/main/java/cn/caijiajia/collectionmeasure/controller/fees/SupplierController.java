package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoCommonService;
import cn.caijiajia.collectionmeasure.application.service.fees.FeeTypeService;
import cn.caijiajia.collectionmeasure.application.service.fees.SupplierService;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/09/08
 */
@RestController
@Api(value = "供应商管理")
@RequestMapping("/fee/supplier")
@Slf4j
public class SupplierController {

    @Autowired
    private SupplierService supplierService;
    @Autowired
    private FeeTypeService feeTypeService;
    @Autowired
    private FeeCheckInfoCommonService commonService;

    @PostMapping("/add")
    @ApiOperation(value = "添加供应商")
    public CommonResult addSupplier(@Validated @RequestBody SupplierAddOrUpdateReq supplierAddOrUpdateReq) {
        log.info("addSupplier req:{}", JSON.toJSONString(supplierAddOrUpdateReq));
        supplierService.addSupplier(supplierAddOrUpdateReq);
        return CommonResult.ok();
    }

    @GetMapping("/checkSupplier")
    @ApiOperation(value = "根据供应商简称和编码查询是否重复")
    public CommonResult checkSupplier(@RequestParam(required = false) String supplierCode,@RequestParam(required = false) String supplierShortName,@RequestParam(required = false) Long id){
        Boolean isRepetition =supplierService.checkSupplier(supplierCode,supplierShortName,id);
        return CommonResult.ok(isRepetition);
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询供应商")
    public CommonResult page(@RequestBody@Validated SupplierPageReq req) {
        PageResponse<SupplierListResp> res = supplierService.page(req);
        return CommonResult.ok(res);
    }

    @GetMapping("/{supplierCode}")
    @ApiOperation(value = "根据供应商编码查询供应商信息")
    public CommonResult querySupplierInfo(@PathVariable String supplierCode) {
        SupplierInfoResp res =supplierService.querySupplierInfo(supplierCode);
        return CommonResult.ok(res);
    }

    @PutMapping("/update")
    @ApiOperation(value = "修改供应商")
    public CommonResult updateSupplier(@Validated @RequestBody SupplierAddOrUpdateReq supplierAddOrUpdateReq) {
        //2024/4/22 FXDHYF-1451 费用单价类型发生新增的时候，异步删除redis缓存中feeType数据
        CompletableFuture.runAsync(()->{
            SupplierBasicInfoReq supplierBasicInfo = supplierAddOrUpdateReq.getSupplierBasicInfo();
            if(supplierBasicInfo != null){
                commonService.deleteFeeTypeInRedis(RedisCacheKey.FEE_TYPE_INFO.getCode(), null, supplierBasicInfo.getSupplierShortName(), null);
            }
        });
        supplierService.updateSupplier(supplierAddOrUpdateReq);
        return CommonResult.ok();
    }

    @GetMapping("/supplierShortNames")
    @ApiOperation(value = "新增费用类型时展示供应商信息")
    public CommonResult supplierShortNames(@RequestParam String supplierShortName) throws UnsupportedEncodingException {
        URLDecoder.decode(supplierShortName, "UTF-8");
        List<SupplierShortNameResp> resp =supplierService.supplierShortNames(supplierShortName);
        return CommonResult.ok(resp);
    }

    @GetMapping("/getSupplierByFeeCode")
    @ApiOperation(value = "根据费用类型反显供应商信息")
    public CommonResult querySupplierByFeeCode(@RequestParam String feeCode){
        SupplierByFeeCodeResp res = feeTypeService.querySupplierByFeeCode(feeCode);
        return CommonResult.ok(res);
    }

    @PostMapping("/suppliers")
    @ApiOperation(value = "查询oaplus的供应商信息")
    public CommonResult suppliers(@RequestBody SuppliersReq req){
        PageResponse<SuppliersResp> resp=supplierService.suppliers(req);
        return CommonResult.ok(resp);
    }

    @GetMapping("/details")
    public CommonResult details(@RequestParam String supplierId){
        SupplierDetailsResp res =supplierService.details(supplierId);
        return CommonResult.ok(res);
    }
}
