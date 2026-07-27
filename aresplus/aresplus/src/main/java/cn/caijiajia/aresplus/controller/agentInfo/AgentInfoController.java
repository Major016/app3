package cn.caijiajia.aresplus.controller.agentInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.agentinfo.PlcUserAgentInfoService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.agentinfo.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.agentinfo.UserAgentInfoResponse;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@RequestMapping("/api/userAgentInfo")
public class AgentInfoController {

    @Autowired
    private PlcUserAgentInfoService plcUserAgentInfoService;

    @PostMapping("/getAllUserList")
    @ApiModelProperty("列表查询")
    public CommonResult getAllUserList(@RequestBody GetAllUserListRequest req){
        UserAgentInfoResponse res = plcUserAgentInfoService.getAllUserList(req);
        return CommonResultUtil.success(res);
    }

    @PostMapping("/batchAllocation")
    @ApiModelProperty("批量分配")
    public CommonResult batchAllocation(@RequestBody BatchAllocationRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        plcUserAgentInfoService.batchAllocation(req.getUserNames(), userModel);
        return CommonResultUtil.success();
    }

    @PostMapping("/batchRemove")
    @ApiModelProperty("批量移除")
    public CommonResult batchRemove(@RequestBody BatchRemoveRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        plcUserAgentInfoService.batchRemove(req.getUserNames(), userModel);
        return CommonResultUtil.success();
    }

    @PostMapping("/allocation")
    @ApiModelProperty("分配")
    public CommonResult allocation(@RequestBody AllocationRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        plcUserAgentInfoService.batchAllocation(Lists.newArrayList(req.getUserName()), userModel);
        return CommonResultUtil.success();
    }

    @PostMapping("/remove")
    @ApiModelProperty("移除")
    public CommonResult remove(@RequestBody RemoveRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        plcUserAgentInfoService.batchRemove(Lists.newArrayList(req.getUserName()), userModel);
        return CommonResultUtil.success();
    }
}
