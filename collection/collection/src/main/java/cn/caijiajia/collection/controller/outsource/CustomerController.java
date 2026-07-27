package cn.caijiajia.collection.controller.outsource;

import cn.caijiajia.collection.common.req.outsource.CustomerBatchDeleteReq;
import cn.caijiajia.collection.common.req.outsource.OutsourceCustomerReq;
import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping(value = "/outsource")
@Api(description = "委外自动化-客户功能管理")
public class CustomerController {

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @ApiOperation(value = "获得指定批次客户的分页数据", notes = "获得指定批次客户的分页数据", httpMethod = "GET")
    @RequestMapping(value = "/customers", method = RequestMethod.GET)
    public Object getCustomerDataPage(
            @RequestParam(value = "batchCode", required = false) String batchCode,
            @RequestParam(value = "customerNo", required = false) String customerNo,
            @RequestParam(value = "mobile", required = false) String mobile,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "leftExceedDay", required = false) Integer leftExceedDay,
            @RequestParam(value = "rightExceedDay", required = false) Integer rightExceedDay,
            @RequestParam(value = "handCount", required = false) Integer handCount,
            @RequestParam(value = "sendTimeStart", required = false) Long startTime,
            @RequestParam(value = "sendTimeEnd", required = false) Long endTime,
            @RequestParam(value = "pages", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo
    ) {
        

        return outSourceCollectionService.getCustomerDataPage(batchCode, customerNo, mobile, status, leftExceedDay, rightExceedDay, handCount, startTime, endTime, pageSize, pageNo);
    }

    @ApiOperation(value = "获得指定客户数据", notes = "获得指定客户数据", httpMethod = "GET")
    @RequestMapping(value = "/customers/{id}", method = RequestMethod.GET)
    public Object getCustomer(
            @PathVariable("id") Long id
    ) {
        return outSourceCollectionService.getCustomerById(id);
    }

    @ApiOperation(value = "同步指定客户数据", notes = "同步指定客户数据", httpMethod = "POST")
    @RequestMapping(value = "/sync/{id}/customers", method = RequestMethod.POST)
    public Object syncCustomer(
            @PathVariable("id") Long id
    ) {
        return outSourceCollectionService.syncCustomer(id);
    }


    @ApiOperation(value = "编辑指定客户数据", notes = "编辑指定客户数据", httpMethod = "POST")
    @RequestMapping(value = "/customers/{id}", method = RequestMethod.POST)
    public Object updateCustomer(
            @PathVariable("id") Long id,
            @RequestBody OutsourceCustomerReq req
    ) {
        return outSourceCollectionService.updateCustomer(id, req);
    }

    @ApiOperation(value = "删除指定客户数据", notes = "删除指定客户数据", httpMethod = "DELETE")
    @RequestMapping(value = "/customers/{id}", method = RequestMethod.DELETE)
    public Object deleteCustomer(@PathVariable("id") Long id) {
        return outSourceCollectionService.deleteCustomer(id);
    }

    @ApiOperation(value = "批量删除指定客户数据", notes = "删除指定客户数据", httpMethod = "POST")
    @RequestMapping(value = "/customers", method = RequestMethod.POST)
    public Object batchDeleteCustomer(
            @RequestBody CustomerBatchDeleteReq customerBatchDeleteReq
    ) {
        return outSourceCollectionService.batchDeleteCustomer(customerBatchDeleteReq);
    }

    @ApiOperation(value = "获取客户专项标签", notes = "获取客户专项标签", httpMethod = "GET")
    @RequestMapping(value = "/queryCustSpecialFlag", method = RequestMethod.GET)
    public String queryCustSpecialFlag(@RequestParam(value = "uid", required = false) String uid) {
        return outSourceCollectionService.queryCustSpecialFlag(uid);
    }

    @ApiOperation(value = "获取客户投诉", notes = "获取客户投诉", httpMethod = "GET")
    @RequestMapping(value = "/queryCustComplainPoint", method = RequestMethod.GET)
    public String queryCustComplainPoint(@RequestParam(value = "uid", required = false) String uid) {
        return outSourceCollectionService.queryCustComplainPoint(uid);
    }

    @ApiOperation(value = "获取委外客户信息", notes = "获取委外客户信息", httpMethod = "GET")
    @RequestMapping(value = "/queryAmqOutCaseInfo", method = RequestMethod.GET)
    public Map<String,Object> queryAmqOutCaseInfo(@RequestParam(value = "uid", required = true) String uid){
        return outSourceCollectionService.queryOutCaseInfo(uid);
    }

}
