package cn.caijiajia.aresplus.controller.login;

import cn.caijiajia.aresplus.application.service.login.ValidCodeService;
import cn.caijiajia.aresplus.dto.req.valid.ValidCodeReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * 验证码
 *
 * @author shijianpeng
 */
@RestController
public class ValidCodeController {
    @Resource
    private ValidCodeService validCodeService;

    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @PostMapping("/valid/code/generate")
    public ValidCodeGenerateResp generateValidCode() throws IOException {
        return validCodeService.generateValidCode();
    }

    @ApiOperation(value = "验证验证码", notes = "验证验证码")
    @PostMapping("/valid/code/valid")
    public CommonResult validCode(@RequestBody ValidCodeReq request) {
        boolean validResult = validCodeService.validCode(request.getCodeId(), request.getCode());
        return new CommonResult(validResult, HttpStatus.OK.value(), "");
    }

}
