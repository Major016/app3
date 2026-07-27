package cn.caijiajia.collection.controller.repair;

import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.RepairVirtualListReq;
import cn.caijiajia.collection.form.req.RepairVirtualSaveReq;
import cn.caijiajia.collection.form.req.RepairVirtualUpdateReq;
import cn.caijiajia.collection.form.resp.RepairVirtualListResp;
import cn.caijiajia.collection.service.repair.RepairVirtualService;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author xun.wang
 * @description RepairBatchController
 * @date 2021/3/10 上午10:43
 */
@RestController
@RequestMapping(value = "/repair/virtual")
public class RepairVirtualController {

    @Resource
    private RepairVirtualService repairVirtualService;
    @RequestMapping("/list")
    public CommonResp<PageInfo<RepairVirtualListResp>> list(@RequestBody RepairVirtualListReq listReq){
        PageInfo<RepairVirtualListResp> pageInfo=repairVirtualService.list(listReq);
        return CommonResp.success(pageInfo);
    }
    @RequestMapping("/save")
    public CommonResp save(@RequestBody @Validated RepairVirtualSaveReq saveReq){
        return repairVirtualService.save(saveReq);
    }
    @RequestMapping("/update")
    public CommonResp update(@RequestBody @Validated RepairVirtualUpdateReq updateReq){
        return repairVirtualService.update(updateReq);
    }
    @RequestMapping("/delete")
    public CommonResp delete(@RequestBody Map<String,String> param){
        String id=param.get("id");
        if(StringUtils.isBlank(id)){
            return CommonResp.failure("id不能为空");
        }
        repairVirtualService.delete(id);
        return CommonResp.success();
    }
    @RequestMapping("/unbind")
    public CommonResp unbind(@RequestBody Map<String,String> param){
        String id=param.get("id");
        if(StringUtils.isBlank(id)){
            return CommonResp.failure("id不能为空");
        }
        return repairVirtualService.unbind(id);
    }
}
