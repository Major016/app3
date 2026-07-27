package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.service.fees.FeeTypeService;
import cn.caijiajia.collectionmeasure.application.service.fees.SupplierService;
import cn.caijiajia.collectionmeasure.dto.req.ShowAttachmentReq;
import cn.caijiajia.collectionmeasure.dto.req.UploadAttachmentReq;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.FeeTypeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author admin
 */
@RestController
@Api(value = "费用管理")
@RequestMapping("/fee")
@Slf4j
public class FeeController {

    @Resource
    private SupplierService supplierService;
    @Resource
    private FeeTypeService feeTypeService;

    @PostMapping("/uploadAttachment")
    @ApiOperation(value = "OSS分片上传附件")
    public CommonResult uploadAttachment(@Validated UploadAttachmentReq uploadAttachmentReq){
        return supplierService.uploadAttachment(uploadAttachmentReq);
    }

    @PostMapping("/attachment/show")
    @ApiOperation(value = "展示附件")
    public CommonResult showAttachment(@Validated@RequestBody ShowAttachmentReq showAttachmentReq){
        List<String> ossUrlList = supplierService.showAttachment(showAttachmentReq);
        return CommonResult.ok(ossUrlList);
    }

    @GetMapping("/attachment/download")
    @ApiOperation(value = "下载附件")
    public void downloadAttachment(@RequestParam String ossUrl, HttpServletResponse response){
         supplierService.downloadAttachment(ossUrl,response);
    }

    @GetMapping("/feeTypes")
    @ApiOperation(value = "查询费用类型列表")
    public CommonResult feeTypes(@RequestParam String feeName,String type){
        List<FeeTypeResp> res=feeTypeService.feeTypes(feeName,type);
        return CommonResult.ok(res);
    }
}
