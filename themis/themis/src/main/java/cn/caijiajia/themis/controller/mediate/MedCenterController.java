package cn.caijiajia.themis.controller.mediate;

import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 调解中心相关接口
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/med/center")
@Api(value = "调解中心相关接口")
public class MedCenterController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 数据权限：可看调解中心列表
     *
     * @return CommonResp<DictVO>
     */
    @PostMapping("/auth/list")
    @ApiOperation("数据权限：可看调解中心列表")
    public CommonResp<List<DictVO>> listAuthCenter() {
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        return CommonResp.ok(sysUserService.listAuthCenter(userId));
    }

}
