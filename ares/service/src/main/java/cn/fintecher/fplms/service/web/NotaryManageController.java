package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.notary.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.QueryRepayInfoResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.fintecher.fplms.service.utils.FeignClientUtils;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/notary/manage")
@Api(value = "公证-管理")
public class NotaryManageController {

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @PostMapping(value = "/queryNotaryList")
    public PageResponse reconContract(@RequestBody QueryNotaryListRequest queryNotaryListRequest){
        return aresPlusFeignClient.reconContract(queryNotaryListRequest);
    }


    @ApiOperation(value = "赋强公证签署进展", notes = "赋强公证签署进展")
    @GetMapping(value = "/queryNotaryStatus")
    public CommonResult queryContractByOrderNo(@RequestParam(value = "businessNo") String businessNo){
        return aresPlusFeignClient.queryContractByOrderNo(businessNo);
    }



    @ApiOperation(value = "发短信", notes = "发短信")
    @PostMapping(value = "/sendSms")
    public CommonResult sendSms(@RequestBody SendSmsReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.sendSms(req, userModel.getToken());
    }


    @ApiOperation(value = "还款信息查询", notes = "还款信息查询")
    @GetMapping(value = "/queryRepayInfoList")
    public PageResponse queryRepayInfoList(@RequestParam(value = "businessNo") String businessNo,
                                                      @RequestParam(value = "page") Integer pageNum,
                                                      @RequestParam(value = "size") Integer pageSize,
                                                      @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.queryRepayInfoList(businessNo, pageNum, pageSize, userModel.getToken());
    }


    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/queryFileInfoList")
    public CommonResult queryFileInfoList(@RequestParam(value = "businessNo") String businessNo){
        return aresPlusFeignClient.queryFileInfoList(businessNo);
    }

    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/queryFileInfo")
    public void queryFileInfo(@RequestParam(value = "id") Long id, HttpServletResponse response, HttpServletRequest httpServletRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        NotaryFileInfoReq notaryFileInfoReq = new NotaryFileInfoReq();
        notaryFileInfoReq.setId(id);
        notaryFileInfoReq.setName(userModel.getRealName());
        notaryFileInfoReq.setIp(AddressUtils.getIpAddr(httpServletRequest));
        //有稽核信息
        Response feignResponse = aresPlusFeignClient.queryFileInfoByAudit(notaryFileInfoReq);
        FeignClientUtils.feignRes2ServletRes(feignResponse, response);
    }


    @ApiOperation(value = "补充材料上传", notes = "补充材料上传")
    @PostMapping(value = "/replenishFileInfo")
    public CommonResult replenishFileInfo(@RequestPart("file") MultipartFile file,
                                          @RequestParam("businessNo") String businessNo,
                                          @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.replenishFileInfo(file, businessNo, userModel.getToken());
    }

    @ApiOperation(value = "还款计划查询", notes = "还款计划查询")
    @GetMapping(value = "/queryRepayPlan")
    public CommonResult queryRepayPlan(RepayPlantRequest req){
        return aresPlusFeignClient.queryRepayPlan(req.getBusinessNo(), req.getOrderNo());
    }

}
