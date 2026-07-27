package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.bo.amque.QueryCustPhoneDetailBo;
import cn.caijiajia.collection.common.req.amque.AmqueHistoryCustReq;
import cn.caijiajia.collection.common.resp.amque.*;
import cn.caijiajia.collection.dto.QueryCollectionHistoryCustDetailReq;
import cn.caijiajia.collection.dto.QueryCustLoanDetailReq;
import cn.caijiajia.collection.dto.QueryCustPhoneDetailReq;
import cn.caijiajia.collection.dto.QueryHistoryCustDetailReq;
import cn.caijiajia.collection.service.AmqueHistoryCustService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping(value = "/amque/historyCust")
@Api(description = "查询amque历史信息")
public class AmqueHistoryCustController {

    @Autowired
    AmqueHistoryCustService amqueHistoryCustService;

    @ApiOperation(value = "查询amque历史客户信息", notes = "查询amque历史客户信息", httpMethod = "GET")
    @RequestMapping(value = "/queryCustByReq", method = RequestMethod.GET)
    public AmqueHistoryCustResp receiveRecord(AmqueHistoryCustReq amqueHistoryCustReq) {
        return amqueHistoryCustService.queryCustByReq(amqueHistoryCustReq);
    }

    @ApiOperation(value = "查询AmQue历史案件信息", notes = "查询AmQue历史案件信息", httpMethod = "GET")
    @RequestMapping(value = "/queryHistoryCaseInfo", method = RequestMethod.GET)
    public AmqueHistoryCaseInfoResp queryHistoryCaseInfo(AmqueHistoryCustReq req) {
        return amqueHistoryCustService.queryHistoryCaseInfo(req);
    }



    @ApiOperation(value = "客户历史委外查询", notes = "客户历史委外查询", httpMethod = "GET")
    @GetMapping(value = "/queryOutHistoryCustDetail")
    public QueryOutHistoryCustDetailResp queryOutHistoryCustDetail(QueryHistoryCustDetailReq req) {
        return amqueHistoryCustService.queryOutHistoryCustDetail(req);
    }


    @ApiOperation(value = "客户历史催记查询", notes = "客户历史催记查询", httpMethod = "GET")
    @GetMapping(value = "/queryCollectionHistoryCustDetail")
    public QueryCollectionHistoryCustDetailResp queryCollectionHistoryCustDetail(QueryCollectionHistoryCustDetailReq req) {
        return amqueHistoryCustService.queryCollectionHistoryCustDetail(req);
    }

    @ApiOperation(value = "客户联系人查询", notes = "客户联系人查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustPhoneDetail")
    public List<QueryCustPhoneDetailBo> queryCustPhoneDetail(QueryCustPhoneDetailReq req) {
        return amqueHistoryCustService.queryCustPhoneDetail(req);
    }

    @ApiOperation(value = "客户注记查询", notes = "客户注记查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustMarkDetail")
    public QueryCustMarkDetailResp queryCustMarkDetail(QueryCollectionHistoryCustDetailReq req) {
        return amqueHistoryCustService.queryCustMarkDetail(req);
    }


    @ApiOperation(value = "客户订单查询", notes = "客户订单查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustLoanDetail")
    public QueryCustLoanDetailResp queryCustLoanDetail(QueryCustLoanDetailReq req) {
        return amqueHistoryCustService.queryCustLoanDetail(req);
    }

    @ApiOperation(value = "查询联系方式", notes = "查询联系方式", httpMethod = "GET")
    @GetMapping(value = "/queryPhoneNumber")
    public QueryPhoneNumberResp queryPhoneNumber(@RequestParam("id") @Validated @NotNull Long id, @RequestParam("isSelf") @Validated @NotNull String isSelf) {
        return amqueHistoryCustService.queryPhoneNumber(id, isSelf);
    }


    @ApiOperation(value = "查询社会关系-是否本人", notes = "查询社会关系-是否本人", httpMethod = "GET")
    @GetMapping(value = "/querySocialRelation")
    public QuerySocialRelationResp querySocialRelation(@RequestParam("customerCode") @Validated @NotNull String customerCode, @RequestParam("phone") @Validated @NotNull String phone) {
        return amqueHistoryCustService.querySocialRelation(customerCode, phone);
    }

}
