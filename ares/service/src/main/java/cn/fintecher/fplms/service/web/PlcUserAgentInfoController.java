package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.agentinfo.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@RequestMapping("/api/userAgentInfo")
public class PlcUserAgentInfoController {

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;


    @PostMapping("/getAllUserList")
    @ApiModelProperty("列表查询")
    public CommonResult getAllUserList(@RequestBody GetAllUserListRequest req, Pageable pageable){
        req.setPage(pageable.getPageNumber() + 1);
        req.setSize(pageable.getPageSize());
        return aresPlusFeignClient.getAllUserList(req);
    }

    @PostMapping("/batchAllocation")
    @ApiModelProperty("批量分配")
    public CommonResult batchAllocation(@RequestBody BatchAllocationRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.batchAllocation(req, userModel.getToken());
    }

    @PostMapping("/batchRemove")
    @ApiModelProperty("批量移除")
    public CommonResult batchRemove(@RequestBody BatchRemoveRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.batchRemove(req, userModel.getToken());
    }

    @PostMapping("/allocation")
    @ApiModelProperty("分配")
    public CommonResult allocation(@RequestBody AllocationRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.allocation(req, userModel.getToken());
    }

    @PostMapping("/remove")
    @ApiModelProperty("移除")
    public CommonResult remove(@RequestBody RemoveRequest req, @ApiIgnore @CurrentOperator UserModel userModel){
        return aresPlusFeignClient.remove(req, userModel.getToken());
    }

}
