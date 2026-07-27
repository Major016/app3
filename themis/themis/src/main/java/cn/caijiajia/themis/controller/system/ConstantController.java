package cn.caijiajia.themis.controller.system;

import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.themis.application.service.system.ConstantService;
import cn.caijiajia.themis.dto.resp.CommonResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


/**
 * 系统常量相关接口
 *
 * @author shijianpeng
 */
@Api(value = "系统常量相关接口")
@Slf4j
@RestController
@RequestMapping("/constant")
public class ConstantController {
    @Resource
    private ConstantService constantService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 系统常量
     *
     * @param code 代码
     * @return CommonResp<List < DictVO>>
     */
    @ApiOperation(value = "系统常量", notes = "系统常量")
    @GetMapping("/config/get")
    public CommonResp<Object> queryWorkOrderList(@RequestParam("code") String code) {
        return CommonResp.ok(constantService.getConfig(code));
    }

    /**
     * 常量查询/子常量进入接口
     * @param req req
     * @return List<ConstantConfigResponse>
     */
    @ApiOperation(value = "常量查询/子常量进入接口", notes = "常量查询/子常量进入接口")
    @GetMapping(value = "/constantconfig/query")
    public List<ConstantConfigResponse> query(ConstantRequest req) {
        return systemBasisFeignClient.queryConstantByParamCache(req);
    }

}
