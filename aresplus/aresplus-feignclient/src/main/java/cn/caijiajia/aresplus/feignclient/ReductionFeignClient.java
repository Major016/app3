package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.req.reduction.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.reduction.*;
import com.github.pagehelper.PageInfo;
import feign.Response;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * 减免
 *
 * @author wangdayong
 */
@FeignClient(name = "aresplus", path = "/aresplus/reduction")
public interface ReductionFeignClient {

    @ApiOperation("获取减免额度")
    @PostMapping("/getAmount")
    CommonResult<GetAmountRes> getAmount(@RequestBody GetAmountReq req,
                                         @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("试算")
    @PostMapping("/trial")
    CommonResult<List<TrialRes>> trial(@RequestBody TrialReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("发起减免申请")
    @PostMapping("/apply")
    CommonResult<?> apply(@RequestBody ApplyReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("Job同步减免状态")
    @PostMapping("/sync/status")
    void syncReductionStatus(@RequestParam("applyNo") String applyNo, @RequestParam("status") String status);

    @ApiOperation("减免申请查询")
    @PostMapping("/getApplyRecord")
    PageInfo<ReductionRecordResponse> getApplyRecord(@RequestBody ApplyRecordReq req,
                                                     @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("减免申请详情")
    @PostMapping("/getApplyDetail")
    ApplyDetailResp getApplyDetail(@Valid @RequestBody ReductionReq req,
                                   @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("减免-申请补发签署协议短信")
    @PostMapping("/contract/sms/send")
    CommonResult<?> sendContractSignSms(@Valid @RequestBody ReductionReq req,
                                        @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("减免-过期后处理")
    @PostMapping("/after/overdue")
    void afterOverdueReduction(@Valid @RequestBody OverdueReq req);

    @ApiOperation("查询枚举")
    @GetMapping("/getEnumConfig")
    CommonResult<List<ApplyRecordRes>> getEnumConfig();

    @ApiOperation("上传文件")
    @PostMapping(value = "/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CommonResult<UploadFileResponse> uploadFile(@RequestPart("file") MultipartFile file, @RequestParam("fileSource") String fileSource);

    @ApiOperation("下载文件")
    @GetMapping("/downloadFile")
    Response downloadFile(@RequestParam("id") Long id);

    @ApiOperation("下载文件")
    @GetMapping("/downloadFileByFileIdEn")
    Response downloadFileByFileIdEn(@RequestParam("fileIdEn") String fileIdEn);

    @ApiOperation("获取减免信息")
    @PostMapping("/sign/info")
    ReductionSignInfoResp reductionSignInfo(@Valid @RequestBody ReductionSignInfoReq req);

    @ApiOperation("获取协议信息")
    @PostMapping("/contract/info")
    ReductionContractInfoResp reductionContractInfo(@Valid @RequestBody ReductionContractInfoReq req);
}
