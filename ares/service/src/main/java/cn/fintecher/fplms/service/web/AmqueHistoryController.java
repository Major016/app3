package cn.fintecher.fplms.service.web;

import cn.caijiajia.collection.common.bo.amque.QueryCustPhoneDetailBo;
import cn.caijiajia.collection.common.resp.amque.*;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.AddAmqCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AmqueHistoryAddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AmqueHistoryAddfollowuprecord;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.service.AmqueHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/amqueHistoryController")
@Api(value = "amque历史客户")
public class AmqueHistoryController {
    @Autowired
    private AmqueHistoryService amqueHistoryService;
    @Resource
    private CollectionFeignClient collectionFeignClient;

    @ApiModelProperty("amque历史客户电话转虚拟码")
    @PostMapping("/saveCallRecordNumber")
    public CallRecordResponse saveCallRecordNumber(@RequestBody AddAmqCallRecordRequest addCallRecordReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        return amqueHistoryService.saveCallRecordNumber(addCallRecordReq, userModel);
    }


    @ApiModelProperty("amque历史客户催记")
    @PostMapping("/addfollowup")
    public ResponseEntity<Void> addfollowup(@RequestBody AmqueHistoryAddfollowuprecord request, @ApiIgnore @CurrentOperator UserModel userModel) {
        amqueHistoryService.addfollowup(request, userModel);
        return ResponseEntity.ok().build();
    }

    @ApiModelProperty("amque历史客户流水")
    @PostMapping("/saveCallRecord")
    public ResponseEntity<Void> saveCallRecord(@RequestBody AmqueHistoryAddCallRecordRequest request,  @ApiIgnore @CurrentOperator UserModel userModel) {
        amqueHistoryService.saveCallRecord(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 查询AmQue历史案件信息
     *
     * @param pageNum           pageNum
     * @param pageSize          pageSize
     * @param customerCode      customerCode
     * @param uid               uid
     * @param name              name
     * @param phoneNumber       phoneNumber
     * @param collectionStartAt collectionStartAt
     * @param collectionEndAt   collectionEndAt
     * @param collectionType    collectionType
     * @param contactsName      contactsName
     * @param collectionStatus  collectionStatus
     * @return AmqueHistoryCaseInfoResp
     */
    @ApiOperation(value = "查询AmQue历史案件信息", notes = "查询AmQue历史案件信息", httpMethod = "GET")
    @RequestMapping(value = "/queryHistoryCaseInfo", method = RequestMethod.GET)
    public AmqueHistoryCaseInfoResp queryHistoryCaseInfo(@RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                         @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                         @RequestParam(value = "customerCode", required = false) String customerCode,
                                                         @RequestParam(value = "uid", required = false) String uid,
                                                         @RequestParam(value = "name", required = false) String name,
                                                         @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                                                         @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                                         @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                                         @RequestParam(value = "collectionType", required = false) String collectionType,
                                                         @RequestParam(value = "contactsName", required = false) String contactsName,
                                                         @RequestParam(value = "collectionStatus", required = false) String collectionStatus) {
        return collectionFeignClient.queryHistoryCaseInfo(pageNum,
                pageSize,
                customerCode,
                uid,
                name,
                phoneNumber,
                collectionStartAt,
                collectionEndAt,
                collectionType,
                contactsName,
                collectionStatus);
    }

    /**
     * 客户订单查询
     *
     * @param custId   custId
     * @param uid      uid
     * @param userName userName
     * @param pageSize pageSize
     * @param pageNum  pageNum
     * @return QueryCustLoanDetailResp
     */
    @ApiOperation(value = "客户订单查询", notes = "客户订单查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustLoanDetail")
    public QueryCustLoanDetailResp queryCustLoanDetail(@RequestParam(value = "custId", required = false) String custId,
                                                       @RequestParam(value = "uid", required = false) String uid,
                                                       @RequestParam(value = "userName", required = false) String userName,
                                                       @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                       @RequestParam(value = "pageNum", required = false) Integer pageNum) {
        return collectionFeignClient.queryCustLoanDetail(custId,
                uid,
                userName,
                pageSize,
                pageNum);
    }

    /**
     * 客户注记查询
     *
     * @param custId    custId
     * @param uid       uid
     * @param pageSize  pageSize
     * @param pageNum   pageNum
     * @param startDate startDate
     * @param endDate   endDate
     * @return QueryCustMarkDetailResp
     */
    @ApiOperation(value = "客户注记查询", notes = "客户注记查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustMarkDetail")
    public QueryCustMarkDetailResp queryCustMarkDetail(@RequestParam(value = "custId", required = false) String custId,
                                                       @RequestParam(value = "uid", required = false) String uid,
                                                       @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                       @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                       @RequestParam(value = "startDate", required = false) String startDate,
                                                       @RequestParam(value = "endDate", required = false) String endDate) {
        return collectionFeignClient.queryCustMarkDetail(custId,
                uid,
                pageSize,
                pageNum,
                startDate,
                endDate);
    }

    /**
     * 客户历史催记查询
     *
     * @param custId    custId
     * @param uid       uid
     * @param pageSize  pageSize
     * @param pageNum   pageNum
     * @param startDate startDate
     * @param endDate   endDate
     * @return QueryCollectionHistoryCustDetailResp
     */
    @ApiOperation(value = "客户历史催记查询", notes = "客户历史催记查询", httpMethod = "GET")
    @GetMapping(value = "/queryCollectionHistoryCustDetail")
    public QueryCollectionHistoryCustDetailResp queryCollectionHistoryCustDetail(@RequestParam(value = "custId", required = false) String custId,
                                                                                 @RequestParam(value = "uid", required = false) String uid,
                                                                                 @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                                                 @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                                                 @RequestParam(value = "startDate", required = false) String startDate,
                                                                                 @RequestParam(value = "endDate", required = false) String endDate) {
        return collectionFeignClient.queryCollectionHistoryCustDetail(custId,
                uid,
                pageSize,
                pageNum,
                startDate,
                endDate);
    }

    /**
     * 客户历史委外查询
     *
     * @param custId    custId
     * @param uid       uid
     * @param pageSize  pageSize
     * @param pageNum   pageNum
     * @param startDate startDate
     * @param endDate   endDate
     * @return QueryOutHistoryCustDetailResp
     */
    @ApiOperation(value = "客户历史委外查询", notes = "客户历史委外查询", httpMethod = "GET")
    @GetMapping(value = "/queryOutHistoryCustDetail")
    public QueryOutHistoryCustDetailResp queryOutHistoryCustDetail(@RequestParam(value = "custId", required = false) String custId,
                                                                   @RequestParam(value = "uid", required = false) String uid,
                                                                   @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                                   @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                                   @RequestParam(value = "startDate", required = false) String startDate,
                                                                   @RequestParam(value = "endDate", required = false) String endDate) {
        return collectionFeignClient.queryOutHistoryCustDetail(custId,
                uid,
                pageSize,
                pageNum,
                startDate,
                endDate);
    }

    /**
     * 客户联系人查询
     *
     * @param custId custId
     * @param uid    uid
     * @return List<QueryCustPhoneDetailBo>
     */
    @ApiOperation(value = "客户联系人查询", notes = "客户联系人查询", httpMethod = "GET")
    @GetMapping(value = "/queryCustPhoneDetail")
    public List<QueryCustPhoneDetailBo> queryCustPhoneDetail(@RequestParam(value = "custId", required = false) String custId,
                                                             @RequestParam(value = "uid", required = false) String uid) {
        return collectionFeignClient.queryCustPhoneDetail(custId,
                uid);
    }

    /**
     * 查询amque历史客户信息
     *
     * @param pageNum           pageNum
     * @param pageSize          pageSize
     * @param customerCode      customerCode
     * @param uid               uid
     * @param name              name
     * @param phoneNumber       phoneNumber
     * @param collectionStartAt collectionStartAt
     * @param collectionEndAt   collectionEndAt
     * @param collectionType    collectionType
     * @param contactsName      contactsName
     * @param collectionStatus  collectionStatus
     * @return AmqueHistoryCustResp
     */
    @ApiOperation(value = "查询amque历史客户信息", notes = "查询amque历史客户信息", httpMethod = "GET")
    @RequestMapping(value = "/queryCustByReq", method = RequestMethod.GET)
    public AmqueHistoryCustResp queryCustByReq(@RequestParam(value = "pageNum", required = false) Integer pageNum,
                                               @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                               @RequestParam(value = "customerCode", required = false) String customerCode,
                                               @RequestParam(value = "uid", required = false) String uid,
                                               @RequestParam(value = "name", required = false) String name,
                                               @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                                               @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                               @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                               @RequestParam(value = "collectionType", required = false) String collectionType,
                                               @RequestParam(value = "contactsName", required = false) String contactsName,
                                               @RequestParam(value = "collectionStatus", required = false) String collectionStatus) {
        return collectionFeignClient.queryCustByReq(pageNum,
                pageSize,
                customerCode,
                uid,
                name,
                phoneNumber,
                collectionStartAt,
                collectionEndAt,
                collectionType,
                contactsName,
                collectionStatus);
    }

}
