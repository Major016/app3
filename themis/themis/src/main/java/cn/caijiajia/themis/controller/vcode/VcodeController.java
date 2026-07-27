package cn.caijiajia.themis.controller.vcode;

import cn.caijiajia.themis.application.service.vcode.VcodeService;
import cn.caijiajia.themis.dto.req.vcode.VcodeReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.vcode.VcodeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 验证码相关接口
 *
 * @author qiumingli
 */
@Api(value = "验证码相关接口")
@Slf4j
@RestController
@RequestMapping("/vcode")
public class VcodeController {
    @Resource
    private VcodeService vcodeService;

    /**
     * 获取验证码
     * @param req VcodeReq
     * @return CommonResp<VcodeResp>
     */
    @ApiOperation(value = "获取验证码", notes = "获取验证码")
    @PostMapping("/send")
    public CommonResp<VcodeResp> send(@Valid @RequestBody VcodeReq req) {
        return CommonResp.ok(vcodeService.sendVCode(req));
    }
}
