package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentGetReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentListReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.ConsultRepaymentUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentGetResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentListResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.ConsultRepaymentUpdateResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.utils.UserUtil;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 协商还款
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api")
public class ConsultRepaymentController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 协商还款列表查询
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse < ConsultRepaymentListResp>>
     */
    @ApiOperation("协商还款列表查询")
    @PostMapping("/consult/repayment/list")
    public CommonResult<PageResponse<ConsultRepaymentListResp>> listConsultRepayment(@Valid @RequestBody ConsultRepaymentListReq req,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.listConsultRepayment(req);
    }

    /**
     * 协商还款详情查询
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    @ApiOperation("协商还款详情")
    @PostMapping("/consult/repayment/get")
    public CommonResult<ConsultRepaymentGetResp> getConsultRepayment(@Valid @RequestBody ConsultRepaymentGetReq req,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getConsultRepayment(req);
    }

    /**
     * 协商还款更新
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @ApiOperation("协商还款更新")
    @PostMapping("/consult/repayment/update")
    public CommonResult<ConsultRepaymentUpdateResp> updateConsultRepayment(@Valid @RequestBody ConsultRepaymentUpdateReq req,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.updateConsultRepayment(req);
    }

}