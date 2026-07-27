package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoCommonService;
import cn.caijiajia.collectionmeasure.application.service.fees.FeePriceService;
import cn.caijiajia.collectionmeasure.application.utils.OssUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.dto.req.FeePriceAddReq;
import cn.caijiajia.collectionmeasure.dto.req.FeePricePageReq;
import cn.caijiajia.collectionmeasure.dto.req.FeePriceUpdateReq;
import cn.caijiajia.collectionmeasure.dto.resp.CommonResult;
import cn.caijiajia.collectionmeasure.dto.resp.FeePricePageResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.concurrent.CompletableFuture;

/**
 * @author admin
 */
@RestController
@Api(value = "单价信息管理")
@RequestMapping("/fee/price")
@Slf4j
public class FeePriceController {

   @Autowired
   private FeePriceService priceService;
   @Autowired
   private FeeCheckInfoCommonService commonService;
   @Resource
   private OssUtil ossUtil;
   @Value("${collectionmeasure.oss.bucketName}")
   private String bucketName;

   @PostMapping("/add")
   @ApiOperation(value = "添加单价")
   public CommonResult add(@RequestBody@Validated FeePriceAddReq feePriceAddReq){
      //2024/4/22 FXDHYF-1451 费用单价类型发生新增的时候，异步删除redis缓存中feePrice数据
      CompletableFuture.runAsync(()->{
         commonService.deleteFeeTypeInRedis(RedisCacheKey.FEE_PRICE_INFO.getCode(), feePriceAddReq.getFeeCode(), null, null);
      });
      priceService.add(feePriceAddReq);
      return CommonResult.ok();
   }

   @PostMapping("/page")
   @ApiOperation(value = "单价列表")
   public CommonResult page(@RequestBody@Validated FeePricePageReq req){
      PageResponse<FeePricePageResp> res= priceService.page(req);
      return CommonResult.ok(res);
   }

   @PutMapping("/update")
   @ApiOperation(value = "修改单价")
   public CommonResult update(@RequestBody@Validated FeePriceUpdateReq req){
      //2024/4/22 FXDHYF-1451 费用单价类型发生修改的时候，异步删除redis缓存中feePrice数据
      CompletableFuture.runAsync(()->{
         commonService.deleteFeeTypeInRedis(RedisCacheKey.FEE_PRICE_INFO.getCode(), req.getFeeCode(), null, null);
      });
       priceService.update(req);
       return CommonResult.ok();
   }

   @ApiOperation("单价导入")
   @PostMapping("/import")
   public CommonResult importPrice(@RequestPart(value = "file") MultipartFile file) throws IOException {
      priceService.importPrice(file);
      return CommonResult.ok();
   }

   @ApiOperation("导入模板下载")
   @GetMapping("/download/{fileName}")
   public void download(@PathVariable String fileName, HttpServletResponse response) throws IOException {
      InputStream inputStream = ossUtil.tryDownloadFile(Constants.HUAN_BEI, bucketName, Constants.PRICE_NAME, fileName);
      OutputStream out = response.getOutputStream();
      byte[] bytes = IOUtils.toByteArray(inputStream);
      response.reset();
      response.setContentType("application/octet-stream; charset=utf-8");
      response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(fileName, "utf-8"));
      out.write(bytes);
      out.flush();
      inputStream.close();
      out.close();
   }
}
