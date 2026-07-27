package cn.caijiajia.aresplus.controller.system;

import cn.caijiajia.aresplus.application.service.msg.MsgService;
import cn.caijiajia.aresplus.application.service.tenant.TenantService;
import cn.caijiajia.aresplus.application.service.user.UserService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.system.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.system.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * SystemController
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/api/system")
public class SystemController {
    @Resource
    private UserService userService;
    @Resource
    private TenantService tenantService;
    @Resource
    private MsgService msgService;

    @ApiOperation("更改当前用户密码")
    @PostMapping("/password/update")
    public CommonResult updateUserPassword(@RequestBody UserModifyRequest req) {
        return userService.updateUserPassword(req);
    }

    @ApiOperation("获取密码过期天数")
    @GetMapping("/password/overdue/day")
    public CommonResult getPasswordOverdueDay(@Valid UserRequest req) {
        return userService.getPasswordOverdueDay(req);
    }

    /**
     * 租户配置
     *
     * @param req req
     * @return CommonResult<TenantAddResp>
     */
    @ApiOperation("租户配置新增")
    @PostMapping("/tenant/add")
    public CommonResult<TenantAddResp> addTenant(@Valid @RequestBody TenantAddReq req) {
        return tenantService.addTenant(req);
    }

    /**
     * 租户配置更新
     *
     * @param req req
     * @return CommonResult<TenantUpdateResp>
     */
    @ApiOperation("租户配置更新")
    @PostMapping("/tenant/update")
    public CommonResult<TenantUpdateResp> updateTenant(@Valid @RequestBody TenantUpdateReq req) {
        return tenantService.updateTenant(req);
    }

    /**
     * 租户配置获取
     *
     * @param req req
     * @return CommonResult<TenantGetResp>
     */
    @ApiOperation("租户配置获取")
    @PostMapping("/tenant/get")
    public CommonResult<TenantGetResp> getTenant(@Valid @RequestBody TenantGetReq req) {
        return tenantService.getTenant(req);
    }

    /**
     * 租户配置列表
     *
     * @param req req
     * @return CommonResult<PageResponse < TenantListResp>>
     */
    @ApiOperation("租户配置列表")
    @PostMapping("/tenant/list")
    public CommonResult<PageResponse<TenantListResp>> getTenantList(@Valid @RequestBody TenantListReq req) {
        return tenantService.getTenantList(req);
    }

    /**
     * 启用的租户配置列表
     *
     * @return CommonResult<List<TenantResp>>
     */
    @ApiOperation("启用的租户配置列表")
    @PostMapping("/tenant/enabled/list")
    public CommonResult<List<TenantResp>> getEnabledTenantList() {
        return tenantService.getEnabledTenantList();
    }

    /**
     * 根据user表id获取对应的所属租户
     *
     * @param id id
     * @return CommonResult<List<String>>
     */
    @ApiOperation("根据user表id获取对应的所属租户")
    @GetMapping("/getTenantByUserId")
    public CommonResult<List<String>> getTenantByUserId(@RequestParam(value = "id", required = true) Long id) {
        List<String> resList = userService.getTenantByUserId(id);
        return CommonResultUtil.success(resList);
    }

    /**
     * 消息标记已读/删除
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation("消息标记已读/删除")
    @PostMapping("/msg/mark")
    public CommonResult<?> msgMark(@Valid @RequestBody MsgMarkReq req) {
        msgService.tryMsgMark(req);
        return CommonResultUtil.success();
    }
}
