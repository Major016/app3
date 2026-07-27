package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoCommonService;
import cn.caijiajia.collectionmeasure.application.service.fees.FeeTypeService;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypeAddReq;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypePageReq;
import cn.caijiajia.collectionmeasure.dto.req.FeeTypeUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.SupplierBasicInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author admin
 */
@RestController
@Api(value = "费用类型管理")
@RequestMapping("/fee/feeType")
@Slf4j
public class FeeTypeController {

    @Autowired
    private FeeTypeService feeTypeService;
    @Autowired
    private FeeCheckInfoCommonService commonService;

    @PostMapping("/add")
    @ApiOperation(value = "添加费用类型")
    public CommonResult add(@RequestBody@Validated FeeTypeAddReq req){
        feeTypeService.add(req);
        return CommonResult.ok();
    }

    @PostMapping("/page")
    @ApiOperation(value = "分页查询费用类型")
    public CommonResult page(@RequestBody@Validated FeeTypePageReq req){
        PageResponse<FeeTypePageResp> res = feeTypeService.page(req);
        return CommonResult.ok(res);
    }

    @GetMapping("/{feeCode}")
    @ApiOperation(value = "费用类型编码查询费用类型详情")
    public CommonResult queryFeeTypeInfo(@PathVariable String feeCode){
        FeeTypePageResp res= feeTypeService.queryFeeTypeInfo(feeCode);
        return CommonResult.ok(res);
    }

    @PutMapping("/update")
    @ApiOperation(value = "更新费用类型以及设置单价配置")
    public CommonResult update(@RequestBody@Validated FeeTypeUpdateReq req){
        //2024/4/22 FXDHYF-1451 费用单价类型发生新增的时候，异步删除redis缓存中feeType数据
        CompletableFuture.runAsync(()->{
            commonService.deleteFeeTypeInRedis(RedisCacheKey.FEE_TYPE_INFO.getCode(), null, req.getSupplierShortName(), req.getFeeName());
        });
        feeTypeService.update(req);
        return CommonResult.ok();
    }

   @GetMapping("/businessItems")
   @ApiOperation(value = "查询关联事项列表")
   public CommonResult businessItems(@RequestParam(required = false) String feeName){
       BusinessItemsResp res=feeTypeService.businessItems(feeName);
       return CommonResult.ok(res);
   }

   @GetMapping("/reconciliationFrequency")
   @ApiOperation(value = "查询对账频率为手动对账的所有费用类型")
   public CommonResult reconciliationFrequency(){
       List<ReconciliationFrequencyResp> res=feeTypeService.reconciliationFrequency();
       return CommonResult.ok(res);
   }
}
