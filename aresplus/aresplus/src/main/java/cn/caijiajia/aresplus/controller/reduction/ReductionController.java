package cn.caijiajia.aresplus.controller.reduction;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.reduction.ReductionService;
import cn.caijiajia.aresplus.application.service.reduction.ReductionSmsService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.reduction.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.reduction.*;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api("减免")
@RestController
@RequestMapping("/reduction")
public class ReductionController {
    @Resource
    private ReductionService reductionService;
    @Resource
    private ReductionSmsService reductionSmsService;

    @ApiOperation("获取减免额度")
    @PostMapping("/getAmount")
    public CommonResult<GetAmountRes> getAmount(@Valid @RequestBody GetAmountReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(reductionService.getAmount(req, userModel));
    }

    @ApiOperation("试算")
    @PostMapping("/trial")
    public CommonResult<List<TrialRes>> trial(@Valid @RequestBody TrialReq req, @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        return CommonResultUtil.success(reductionService.trial(req, userModel));
    }

    @ApiOperation("发起减免申请")
    @PostMapping("/apply")
    public CommonResult<?> apply(@Valid @RequestBody ApplyReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        reductionService.checkBeforeApply(req, userModel);
        return reductionService.apply(req, userModel);
    }

    @ApiOperation("Job同步减免状态")
    @PostMapping("/sync/status")
    public void syncReductionStatus(@RequestParam("applyNo") String applyNo, @RequestParam("status") String status) {
        reductionService.syncReductionStatus(applyNo, status);
    }

    @ApiOperation("减免申请查询")
    @PostMapping("/getApplyRecord")
    public PageInfo<ReductionRecordResponse> getApplyRecord(@Valid @RequestBody ApplyRecordReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return reductionService.getApplyRecord(req, userModel);
    }

    @ApiOperation("减免申请详情")
    @PostMapping("/getApplyDetail")
    public ApplyDetailResp getApplyDetail(@Valid @RequestBody ReductionReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return reductionService.getApplyDetail(req, userModel);
    }

    @ApiOperation("减免-申请补发签署协议短信")
    @PostMapping("/contract/sms/send")
    public CommonResult<?> sendContractSignSms(@Valid @RequestBody ReductionReq req,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        return reductionSmsService.trySendContractSignSmsLimit(req.getApplyNo());
    }

    @ApiOperation("减免-过期后处理")
    @PostMapping("/after/overdue")
    public void afterOverdueReduction(@Valid @RequestBody OverdueReq req) {
        reductionService.afterOverdueReduction(req);
    }

    @ApiOperation("查询枚举")
    @GetMapping("/getEnumConfig")
    public CommonResult<List<ApplyRecordRes>> getEnumConfig() {
        return CommonResultUtil.success(reductionService.getEnumConfig());
    }

    @ApiOperation("上传文件")
    @PostMapping("/uploadFile")
    public CommonResult<UploadFileResponse> uploadFile(@RequestPart("file") MultipartFile file,
                                                       @Valid @NotNull(message = "文件来源不能为空") @RequestParam("fileSource") String fileSource) {
        return CommonResultUtil.success(reductionService.uploadFile(file, fileSource));
    }

    @ApiOperation("下载文件")
    @GetMapping("/downloadFile")
    public void downloadFile(@RequestParam("id") Long id, HttpServletResponse response) {
        reductionService.downloadFile(id, response);
    }

    @ApiOperation("下载文件")
    @GetMapping("/downloadFileByFileIdEn")
    public void downloadFileByFileIdEn(@RequestParam("fileIdEn") String fileIdEn, HttpServletResponse response) {
        reductionService.downloadFileByFileIdEn(fileIdEn, response);
    }

    @ApiOperation("获取减免信息")
    @PostMapping("/sign/info")
    public ReductionSignInfoResp reductionSignInfo(@Valid @RequestBody ReductionSignInfoReq req) {
        return reductionService.reductionSignInfo(req);
    }

    @ApiOperation("获取协议信息")
    @PostMapping("/contract/info")
    public ReductionContractInfoResp reductionContractInfo(@Valid @RequestBody ReductionContractInfoReq req) {
        return reductionService.reductionContractInfo(req);
    }
}
