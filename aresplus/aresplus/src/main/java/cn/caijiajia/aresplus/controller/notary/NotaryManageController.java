package cn.caijiajia.aresplus.controller.notary;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.notary.NotaryManageService;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.notary.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.notary.QueryRepayInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;

/**
 *公证-管理
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/notary/manage")
@Api(value = "公证-管理")
public class NotaryManageController {

    @Autowired
    private NotaryManageService notaryManageService;

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @PostMapping(value = "/queryNotaryList")
    public PageResponse reconContract(@RequestBody QueryNotaryListRequest queryNotaryListRequest){
        return notaryManageService.reconContract(queryNotaryListRequest);
    }


    @ApiOperation(value = "赋强公证签署进展", notes = "赋强公证签署进展")
    @GetMapping(value = "/queryNotaryStatus")
    public CommonResult queryContractByOrderNo(@RequestParam(value = "businessNo", required = true) String businessNo){
        return CommonResultUtil.success(notaryManageService.queryContractByOrderNo(businessNo));
    }



    @ApiOperation(value = "发短信", notes = "发短信")
    @PostMapping(value = "/sendSms")
    public CommonResult sendSms(@RequestBody SendSmsReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        return notaryManageService.sendSms(req.getBusinessNo(), userModel);
    }


    @ApiOperation(value = "还款信息查询", notes = "还款信息查询")
    @GetMapping(value = "/queryRepayInfoList")
    public PageResponse queryRepayInfoList(@RequestParam(value = "businessNo", required = true) String businessNo,
                                                      @RequestParam(value = "page", required = true) Integer page,
                                                      @RequestParam(value = "size", required = true) Integer size,
                                                      @ApiIgnore @CurrentOperator UserModel userModel){
        return notaryManageService.queryRepayInfoList(businessNo, userModel, page, size);
    }


    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/queryFileInfoList")
    public CommonResult queryFileInfoList(@RequestParam(value = "businessNo", required = true) String businessNo){
        return CommonResultUtil.success(notaryManageService.queryFileInfoList(businessNo));
    }

    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/queryFileInfo")
    public void queryFileInfo(@RequestParam(value = "id", required = true) Long id, HttpServletResponse response){
        notaryManageService.queryFileInfo(id, response);
    }

    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @PostMapping(value = "/queryFileInfoByAudit")
    public void queryFileInfoByAudit(@RequestBody NotaryFileInfoReq req, HttpServletResponse response){
        notaryManageService.queryFileInfo(req, response);
    }


    @ApiOperation(value = "补充材料上传", notes = "补充材料上传")
    @PostMapping(value = "/replenishFileInfo")
    public CommonResult replenishFileInfo(@RequestPart("file") MultipartFile file, @RequestParam("businessNo") String businessNo, @ApiIgnore @CurrentOperator UserModel userModel){
        notaryManageService.replenishFileInfo(file, businessNo, userModel);
        return CommonResultUtil.success();
    }

    @ApiOperation(value = "还款计划查询", notes = "还款计划查询")
    @GetMapping(value = "/queryRepayPlan")
    public CommonResult queryRepayPlan(RepayPlantRequest req){
        return CommonResultUtil.success(notaryManageService.queryRepayPlan(req.getBusinessNo(), req.getOrderNo()));
    }


    @ApiOperation(value = "速猿-借据还款状态查询", notes = "速猿-借据还款状态查询")
    @PostMapping(value = "/queryRepayInfo")
    public QueryRepayInfoResponse queryRepayInfo(@RequestBody RepayInfoRequest req){
        return notaryManageService.queryRepayInfo(req.getBusId());
    }


    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/queryFileInfoUrl")
    public String queryFileInfoUrl(@RequestParam(value = "id") Long id){
        return notaryManageService.queryFileInfoUrl(id);
    }

    @ApiOperation(value = "公证申请阶段过期", notes = "公证申请阶段过期")
    @PostMapping(value = "/notaryApplyCancel")
    public CommonResult notaryApplyCancel(@RequestBody NotaryApplyCancelRequest req){
        notaryManageService.notaryApplyCancel(req.getBusId());
        return CommonResultUtil.success();
    }

}
