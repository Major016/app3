package cn.caijiajia.aresplus.controller.negotiate;

import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyResultEvent;
import cn.caijiajia.aresplus.dto.model.event.NotaryCallBackEvent;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 协商还款手动补偿入口
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/negotiate/repayment")
public class NegotiateRepaymentCompensateController {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;

    @ApiOperation("协商还款-赋强公证申请结果-补偿")
    @PostMapping("/notary/apply/result")
    public CommonResult<?> notaryApplyResult(@Valid @RequestBody NotaryApplyResultEvent event) {
        negotiateRepaymentService.notaryApplyResult(event);
        return CommonResultUtil.success();
    }

    @ApiOperation("协商还款-赋强公证回调结果-补偿")
    @PostMapping("/notary/call/back")
    public CommonResult<?> notaryCallBack(@Valid @RequestBody NotaryCallBackEvent event) {
        negotiateRepaymentService.notaryCallBack(event);
        return CommonResultUtil.success();
    }

}
