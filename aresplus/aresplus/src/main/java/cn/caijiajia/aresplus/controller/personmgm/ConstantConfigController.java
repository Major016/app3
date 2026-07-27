package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.system.ConstantAddRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantDeleteRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.req.system.ConstantUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.system.ConstantDeleteResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/constantconfig")
public class ConstantConfigController {

    @Resource
    private ConstantConfigService constantConfigService;

    @ApiOperation(value = "常量查询-缓存", notes = "常量查询-缓存")
    @PostMapping(value = "/list")
    public List<ConstantConfigResponse> queryConstantByParamCache(@Valid @RequestBody ConstantRequest req) {
        return constantConfigService.queryConstantByParamCache(req);
    }

    @ApiOperation(value = "常量新增", notes = "常量新增")
    @PostMapping(value = "/add")
    public void addConstantConfig(@Valid @RequestBody ConstantAddRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        constantConfigService.addConstantConfig(req, userModel);
    }

    @ApiOperation(value = "常量删除", notes = "常量删除")
    @PostMapping(value = "/delete")
    public CommonResult<ConstantDeleteResponse> deleteConstantConfig(@Valid @RequestBody ConstantDeleteRequest req,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(constantConfigService.deleteConstantConfig(req, userModel));
    }

    @ApiOperation(value = "常量编辑", notes = "常量编辑")
    @PostMapping(value = "/update")
    public void updateConstantConfig(@Valid @RequestBody ConstantUpdateRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        constantConfigService.updateConstantConfig(req, userModel);
    }

}
