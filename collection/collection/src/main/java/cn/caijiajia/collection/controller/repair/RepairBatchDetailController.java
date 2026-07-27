package cn.caijiajia.collection.controller.repair;

import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.BatchDetailBindReq;
import cn.caijiajia.collection.form.req.BatchDetailListReq;
import cn.caijiajia.collection.form.req.VirtualListReq;
import cn.caijiajia.collection.form.resp.BatchDetailListResp;
import cn.caijiajia.collection.service.repair.RepairBatchDetailService;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Splitter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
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
@RequestMapping(value = "/repair/batchdetail")
public class RepairBatchDetailController{

    @Resource
    private RepairBatchDetailService repairBatchDetailService;
    @RequestMapping("")
    public CommonResp<PageInfo<BatchDetailListResp>> list(@RequestBody BatchDetailListReq listReq){
        listReq.splitter();
        PageInfo<BatchDetailListResp> pageInfo=repairBatchDetailService.list(listReq);
        return CommonResp.success(pageInfo);
    }
    @RequestMapping("/virtual")
    public CommonResp  virtualList(@RequestBody @Validated VirtualListReq req, @RequestHeader("X-Token") String token){
        return repairBatchDetailService.virtualList(token,req);
    }
    @RequestMapping("/bind")
    public CommonResp bind(@RequestBody @Validated BatchDetailBindReq bindReq){
        return repairBatchDetailService.bind(bindReq);
    }
    @RequestMapping("/unbind")
    public CommonResp unbind(@RequestBody Map<String,String> param){
        String batchId=param.get("batchId");
        if(StringUtils.isBlank(batchId)){
            return CommonResp.failure("batchId不能为空");
        }
        return repairBatchDetailService.unBind(batchId);
    }
}
