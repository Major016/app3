package cn.caijiajia.collectioncore.controller.aisms;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.service.aisms.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 交互式短信权限接口
 * @author liuxiang2640
 * @date 2024/5/07
 * description: 交互式短信权限接口
 */
@RestController
@Slf4j
@Api(tags = "交互式短信权限接口")
@RequestMapping("/ai/sms/auth")
public class AiSmsAuthController {

    @Resource
    private AuthService authService;

    /**
     * 查询当前人已申请某资源树下的资源（租户），当前接口也要加到权限配置关联api中，不然查不到
     * @param resourceTypeCode 资源树code ，机器人平台资源树（AI_ROBOT_PLAT_RESURCE_TREE）
     * @param httpServletRequest httpServletRequest
     * @return result
     */
    @GetMapping("/tenant/{resourceTypeCode}")
    @ApiOperation(value = "查询当前人已申请某资源树下的资源（租户）")
    public ResultDto myApplyTenants(@Validated @PathVariable String resourceTypeCode, HttpServletRequest httpServletRequest) {
        log.info("myApplyResource req:{}", resourceTypeCode);
        return new ResultDto().setData(authService.myApplyTenants(resourceTypeCode,httpServletRequest));
    }


}
