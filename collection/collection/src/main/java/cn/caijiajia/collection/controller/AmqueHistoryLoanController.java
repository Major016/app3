package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.amque.AmqueHistoryCustReq;
import cn.caijiajia.collection.common.resp.amque.AmqueHistoryCaseInfoResp;
import cn.caijiajia.collection.common.resp.amque.AmqueHistoryCustResp;
import cn.caijiajia.collection.service.AmqueHistoryCustService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/amque/historyLoan")
@Api(description = "查询amque历史订单信息")
public class AmqueHistoryLoanController {

//    @Autowired
//    AmqueHistoryLoanService amqueHistoryCustService;
//
//    @ApiOperation(value = "查询amque历史订单信息", notes = "查询amque历史订单信息", httpMethod = "GET")
//    @RequestMapping(value = "/queryLoanByReq", method = RequestMethod.GET)
//    public List<AmqueHistoryCustResp> queryLoanByReq(@RequestParam("customerCode") String customerCode) {
//        return amqueHistoryCustService.queryCustByReq(customerCode);
//    }

}
