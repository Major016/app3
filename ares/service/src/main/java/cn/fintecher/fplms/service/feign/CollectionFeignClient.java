package cn.fintecher.fplms.service.feign;


import cn.caijiajia.collection.common.bo.amque.QueryCustPhoneDetailBo;
import cn.caijiajia.collection.common.resp.amque.*;
import cn.caijiajia.coupon.common.support.ResponseResult;
import cn.fintecher.fplms.common.model.request.AIStopCallRequest;
import cn.fintecher.fplms.common.model.response.QueryPhoneNumberResp;
import cn.fintecher.fplms.common.model.response.QuerySocialRelationResp;
import cn.fintecher.fplms.service.model.request.QueryOutsourcingRequest;
import cn.fintecher.fplms.service.model.request.QueryValueListReq;
import cn.fintecher.fplms.service.model.request.UserMonitorRequest;
import cn.fintecher.fplms.service.model.response.OutsourcingRecordsResponse;
import cn.fintecher.fplms.service.model.response.PageBean;
import cn.fintecher.fplms.service.model.response.UserMonitorResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "collection", path = "/collection")
public interface CollectionFeignClient {

    /**
     * 获取客户专项标签
     */
    @GetMapping("/outsource/queryCustSpecialFlag")
    String queryCustSpecialFlag(@RequestParam("uid") String uid);

    /**
     * 获取客户投诉
     */
    @GetMapping("/outsource/queryCustComplainPoint")
    String queryCustComplainPoint(@RequestParam("uid") String uid);

    /**
     * ai停催
     */
    @PostMapping("/record/stopCall")
    String stopCall(@RequestBody AIStopCallRequest request);

    /**
     * ai停催 不判断供应商
     */
    @PostMapping("/record/stopCallByCaseNumber")
    public String stopCallByCaseNumber(@RequestBody AIStopCallRequest request);

    /**
     * 查询amque历史客户联系方式
     */
    @GetMapping(value = "/amque/historyCust/queryPhoneNumber")
    public QueryPhoneNumberResp queryPhoneNumber(@RequestParam("id") Long id, @RequestParam("isSelf")String isSelf);

    /**
     * 查询社会关系-是否本人
     */
    @GetMapping(value = "/amque/historyCust/querySocialRelation")
    public QuerySocialRelationResp querySocialRelation(@RequestParam("customerCode") String customerCode, @RequestParam("phone") String phone);

    /**
     * 查询系统自有标签
     */
    @PostMapping(value = "/queryValueListByUid")
    public Map<String,String> queryValueListByUid(@RequestBody QueryValueListReq req);

    /**
     * 获取催记信息
     *
     * @param req req
     * @return OutsourcingRecordsResponse
     */
    @PostMapping(value = "/outsourcing/collection/records")
    OutsourcingRecordsResponse getOutsourcingRecords(@RequestBody QueryOutsourcingRequest req);

    /**
     * 获取催记信息
     *
     * @param req req
     * @return OutsourcingRecordsResponse
     */
    @PostMapping(value = "/outsourcing/collection/realTimeRecords")
    OutsourcingRecordsResponse getOutsourcingRealTimeRecords(@RequestBody QueryOutsourcingRequest req);

    /**
     * 用户监控
     *
     * @param userMonitorRequest
     * @return OutsourcingRecordsResponse
     */
    @PostMapping(value = "/userMonitoring/query")
    PageBean<UserMonitorResponse> userMonitor(@RequestBody UserMonitorRequest userMonitorRequest);

    /**
     * 根据手机号查话务封卡
     * @param phone
     * @return
     */
    @RequestMapping(value = "/feature/new/getWorkPhoneCallSuspendStatus", method = RequestMethod.GET)
    ResponseResult<Map<String,String>> getWorkPhoneCallSuspendStatus(@RequestParam("phone") String phone);

    /**
     * 根据手机号查短信封卡
     * @param phone
     * @return
     */
    @RequestMapping(value = "/feature/new/getWorkPhoneSmsSuspendStatus", method = RequestMethod.GET)
    ResponseResult<Map<String,String>> getWorkPhoneSmsSuspendStatus( @RequestParam("phone") String phone);

    /**
     * 云手机根据手机号查话务封卡
     * @param phone
     * @return
     */
    @RequestMapping(value = "/feature/new/getCloudMobileCallSuspendStatus", method = RequestMethod.GET)
    ResponseResult<Map<String,String>> getCloudMobileCallSuspendStatus(@RequestParam("phone") String phone);

    /**
     * 云手机根据手机号查短信封卡
     * @param phone
     * @return
     */
    @RequestMapping(value = "/feature/new/getCloudMobileSmsSuspendStatus", method = RequestMethod.GET)
    ResponseResult<Map<String,String>> getCloudMobileSmsSuspendStatus( @RequestParam("phone") String phone);


    /**
     * 根据token查下载id
     * @param token
     * @return
     */
    @RequestMapping(value = "/api/uploadFileController/getDownloadIdByToken", method = RequestMethod.GET)
    String getDownloadIdByToken(@RequestParam("token") String token);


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
    @RequestMapping(value = "/amque/historyCust/queryHistoryCaseInfo", method = RequestMethod.GET)
    AmqueHistoryCaseInfoResp queryHistoryCaseInfo(@RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                  @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                  @RequestParam(value = "customerCode", required = false) String customerCode,
                                                  @RequestParam(value = "uid", required = false) String uid,
                                                  @RequestParam(value = "name", required = false) String name,
                                                  @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                                                  @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                                  @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                                  @RequestParam(value = "collectionType", required = false) String collectionType,
                                                  @RequestParam(value = "contactsName", required = false) String contactsName,
                                                  @RequestParam(value = "collectionStatus", required = false) String collectionStatus);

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
    @GetMapping(value = "/amque/historyCust/queryCustLoanDetail")
    QueryCustLoanDetailResp queryCustLoanDetail(@RequestParam(value = "custId", required = false) String custId,
                                                @RequestParam(value = "uid", required = false) String uid,
                                                @RequestParam(value = "userName", required = false) String userName,
                                                @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                @RequestParam(value = "pageNum", required = false) Integer pageNum);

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
    @GetMapping(value = "/amque/historyCust/queryCustMarkDetail")
    QueryCustMarkDetailResp queryCustMarkDetail(@RequestParam(value = "custId", required = false) String custId,
                                                @RequestParam(value = "uid", required = false) String uid,
                                                @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                @RequestParam(value = "startDate", required = false) String startDate,
                                                @RequestParam(value = "endDate", required = false) String endDate);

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
    @GetMapping(value = "/amque/historyCust/queryCollectionHistoryCustDetail")
    QueryCollectionHistoryCustDetailResp queryCollectionHistoryCustDetail(@RequestParam(value = "custId", required = false) String custId,
                                                                          @RequestParam(value = "uid", required = false) String uid,
                                                                          @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                                          @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                                          @RequestParam(value = "startDate", required = false) String startDate,
                                                                          @RequestParam(value = "endDate", required = false) String endDate);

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
    @GetMapping(value = "/amque/historyCust/queryOutHistoryCustDetail")
    QueryOutHistoryCustDetailResp queryOutHistoryCustDetail(@RequestParam(value = "custId", required = false) String custId,
                                                            @RequestParam(value = "uid", required = false) String uid,
                                                            @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                            @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                            @RequestParam(value = "startDate", required = false) String startDate,
                                                            @RequestParam(value = "endDate", required = false) String endDate);

    /**
     * 客户联系人查询
     *
     * @param custId custId
     * @param uid    uid
     * @return List<QueryCustPhoneDetailBo>
     */
    @ApiOperation(value = "客户联系人查询", notes = "客户联系人查询", httpMethod = "GET")
    @GetMapping(value = "/amque/historyCust/queryCustPhoneDetail")
    List<QueryCustPhoneDetailBo> queryCustPhoneDetail(@RequestParam(value = "custId", required = false) String custId,
                                                      @RequestParam(value = "uid", required = false) String uid);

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
    @RequestMapping(value = "/amque/historyCust/queryCustByReq", method = RequestMethod.GET)
    AmqueHistoryCustResp queryCustByReq(@RequestParam(value = "pageNum", required = false) Integer pageNum,
                                        @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                        @RequestParam(value = "customerCode", required = false) String customerCode,
                                        @RequestParam(value = "uid", required = false) String uid,
                                        @RequestParam(value = "name", required = false) String name,
                                        @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                                        @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                        @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                        @RequestParam(value = "collectionType", required = false) String collectionType,
                                        @RequestParam(value = "contactsName", required = false) String contactsName,
                                        @RequestParam(value = "collectionStatus", required = false) String collectionStatus);
}
