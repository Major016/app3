package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.system.TenantAddReq;
import cn.caijiajia.aresplus.dto.req.system.TenantGetReq;
import cn.caijiajia.aresplus.dto.req.system.TenantListReq;
import cn.caijiajia.aresplus.dto.req.system.TenantUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.system.TenantAddResp;
import cn.caijiajia.aresplus.dto.resp.system.TenantGetResp;
import cn.caijiajia.aresplus.dto.resp.system.TenantListResp;
import cn.caijiajia.aresplus.dto.resp.system.TenantUpdateResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.TenantAndRoleRequest;
import cn.fintecher.fplms.service.model.request.TenantSelectRequest;
import cn.fintecher.fplms.service.model.response.TenantRuleInfoResponse;
import cn.fintecher.fplms.service.service.TenantService;
import cn.fintecher.fplms.service.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/tenantController")
@Api(value = "租户对接操作")
public class TenantController {

    @Autowired
    private TenantService tenantService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    @PostMapping("/selectTenantByUid")
    @ApiOperation(value = "切换租户", notes = "切换租户")
    public void selectTenantByUid(@Valid @RequestBody TenantSelectRequest tenantSelectRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        tenantService.selectTenantByUid(tenantSelectRequest.getTenantCode(),userModel);
    }

    @GetMapping("/getTenantByRole")
    @ApiOperation(value = "根据角色获取租户列表", notes = "根据角色获取租户列表")
    public TenantRuleInfoResponse getTenantByRole(@RequestParam Long roleId, @ApiIgnore @CurrentOperator UserModel userModel){
        return tenantService.selectTenantByUid(roleId);
    }

    @PostMapping("/setTenantAndRole")
    @ApiOperation(value = "设置角色和租户的关系", notes = "设置角色和租户的关系")
    public void setTenantAndRole(@Valid @RequestBody TenantAndRoleRequest tenantAndRoleRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        tenantService.setTenantAndRole(tenantAndRoleRequest.getRoleId(), tenantAndRoleRequest.getTenants());
    }

    /**
     * 租户配置
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<TenantAddResp>
     */
    @ApiOperation("租户配置新增")
    @PostMapping("/tenant/add")
    public CommonResult<TenantAddResp> addTenant(@Valid @RequestBody TenantAddReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return systemBasisFeignClient.addTenant(req);
    }

    /**
     * 租户配置更新
     *
     * @param req req
     * @param userModel userModel
     * @return CommonResult<TenantUpdateResp>
     */
    @ApiOperation("租户配置更新")
    @PostMapping("/tenant/update")
    public CommonResult<TenantUpdateResp> updateTenant(@Valid @RequestBody TenantUpdateReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return systemBasisFeignClient.updateTenant(req);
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
        return systemBasisFeignClient.getTenant(req);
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
        return systemBasisFeignClient.getTenantList(req);
    }

}
