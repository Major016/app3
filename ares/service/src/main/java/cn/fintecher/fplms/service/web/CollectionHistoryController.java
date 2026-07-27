package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.service.CollectionHistoryService;
import cn.fintecher.fplms.service.utils.AESUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/collectionHistory")
@Api(value = "工作台-历史催记")
public class CollectionHistoryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CollectionHistoryController.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${repay.uri}")
    private String repayUri;
    @Value("${collection.uri}")
    private String collectionUri;
    @Autowired
    private PrivacyUtil privacyUtil;
    @Autowired
    private Configs configs;
    @Resource
    private CollectionHistoryService collectionHistoryService;
    @Resource
    private CollectionFeignClient collectionFeignClient;

    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    @ApiOperation(value = "查询历史催记", notes = "查询历史催记")
    @PostMapping(value = "/queryHistory")
    public ResponseEntity<QueryHistoryResponse> queryHistory(
            @RequestBody QueryHistoryRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to queryHistory ");

        String baseUrl = collectionUri;
        String url = baseUrl + "/collection/amque/oplabel/queryHistory";

        LOGGER.info("历史催记查询请求:{}", request);
        ResponseEntity<QueryHistoryResponse> responseEntity = restTemplate.postForEntity(url, request, QueryHistoryResponse.class);
        LOGGER.info("历史催记查询响应:{}", responseEntity.getBody());

        QueryHistoryResponse response = responseEntity.getBody();

        if (null != response) {
            List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
            response.getData().forEach(data ->{
                data.setContactPhoneNum(PrivacyUtil.encryptMobile(data.getContactPhoneNum()));
                data.setRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(data.getRemark(), aresPersonContactSpecialSymbols));
                //录音地址加密
                if(!StringUtils.isEmpty(data.getPhoneRecordSid())){
                    data.setPhoneRecordSid(privacyUtil.encryptPhoneRecordSid(data.getPhoneRecordSid()));
                }
                data.setContactPersonName(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(data.getContactPersonName(), aresPersonContactSpecialSymbols));
            });
        }

        return ResponseEntity.ok().body(response);
    }

    /**
     * 查询AI催记-智催平台
     *
     * @param aiCallRecordRequest req
     * @return ResponseEntity<AiCallRecordResponse>
     */
    @ApiOperation(value = "查询AI催记-智催平台", notes = "查询AI催记-智催平台")
    @PostMapping("/queryAiCallRecord")
    public ResponseEntity<AiCallRecordResponse> queryAiCallRecord(@Valid @RequestBody AiCallRecordRequest aiCallRecordRequest) {
        if (aiCallRecordRequest.getCurrentPage() == null) {
            aiCallRecordRequest.setCurrentPage(1L);
        }
        if (aiCallRecordRequest.getPageSize() == null) {
            aiCallRecordRequest.setPageSize(10L);
        }
        return ResponseEntity.ok().body(collectionHistoryService.getAiCallRecord(aiCallRecordRequest));
    }

    /**
     * 查询AI催记-催收平台（历史工作台用）
     *
     * @param request request
     * @return ResponseEntity<AiCallRecordResponse>
     */
    @ApiOperation(value = "查询AI催记-催收平台", notes = "查询AI催记-催收平台")
    @PostMapping("/outsourcing/records")
    public OutsourcingRecordsResponse getOutsourcingRecords(@RequestBody QueryOutsourcingRequest request) {
        return collectionFeignClient.getOutsourcingRecords(request);
    }

    /**
     * 查询AI催记-催收平台
     *
     * @param request request
     * @return ResponseEntity<AiCallRecordResponse>
     */
    @ApiOperation(value = "查询AI催记-催收平台", notes = "查询AI催记-催收平台")
    @PostMapping("/outsourcing/realTimeRecords")
    public OutsourcingRecordsResponse getOutsourcingRealTimeRecords(@RequestBody QueryOutsourcingRequest request) {
        return collectionFeignClient.getOutsourcingRealTimeRecords(request);
    }

    @ApiOperation(value = "录音库AI/智催录音调听", notes = "录音库AI/智催录音调听")
    @GetMapping("/queryAiCallRecordFile")
    public void queryAiCallRecordFile(@RequestParam(value = "bizSerial") String bizSerial, HttpServletResponse response) {
        collectionHistoryService.queryAiCallRecordFile(bizSerial, response);
    }

    @ApiOperation(value = "查询历史催记录音文件", notes = "查询历史催记录音文件")
    @GetMapping(value = "/queryRecord/{userName}/{phoneRecordSid}")
    public ResponseEntity<CollectionHistoryRecord> queryRecord(
            @PathVariable String userName,
            @PathVariable String phoneRecordSid,
            HttpServletResponse httpServletResponse) {
        LOGGER.debug("REST request to queryRecord ");

        if (!phoneRecordSid.contains("-")) {
            return ResponseEntity.ok().body(null);
        }
        if (phoneRecordSid.split("-").length < 3) {
            return ResponseEntity.ok().body(null);
        }

        String callId = phoneRecordSid.split("-")[0];
        String called = AESUtils.AESDecode(phoneRecordSid.split("-")[2],configs.getRecordSidPassword());
        String device = phoneRecordSid.split("-")[1];

        String baseUrl = collectionUri;

        String urlBuilder = baseUrl +
                "/collection/record" +
                "?callId=" + callId +
                "&called=" + called +
                "&device=" + device +
                "&userName=" + userName;

        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder()
                .url(urlBuilder)
                .build();

        Call call = client.newCall(req);
        Response response;
        try {
            response = call.execute();
            InputStream inputStream = response.body().byteStream();

            OutputStream out = httpServletResponse.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            httpServletResponse.reset();
            httpServletResponse.setContentType("audio/wav; charset=utf-8");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok().body(null);
    }


    @ApiOperation(value = "还款交易查询", notes = "还款交易查询")
    @PostMapping(value = "/applyInfoQuery")
    public ResponseEntity<ApplyInfoResponse> applyInfoQuery(
            @RequestBody ApplyInfoQueryRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to applyInfoQuery ");

        String baseUrl = repayUri;

        String urlBuilder = baseUrl +
                "/customersystem/repay/apply_info" +
                "?uid=" + request.getUid() +
                "&pageNum=" + (Integer.parseInt(request.getPage()) + 1) +
                "&pageSize=" + request.getSize();

        if (!StringUtils.isEmpty(request.getRepayStatus())) {
            urlBuilder += "&repayStatus=" + request.getRepayStatus();
        }
        if (null != request.getStartTime()) {
            urlBuilder += "&startTime=" + request.getStartTime().getTime();
        }
        if (null != request.getEndTime()) {
            urlBuilder += "&endTime=" + request.getEndTime().getTime();
        }

        ApplyInfoResponse response = null;

        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder()
                .url(urlBuilder)
                .build();

        Call call = client.newCall(req);

        Response queryResponse;
        try {
            LOGGER.info("还款交易请求:{}", urlBuilder);
            queryResponse = call.execute();
            if (200 == queryResponse.code()) {
                response = JSON.parseObject(queryResponse.body().string(), ApplyInfoResponse.class);

                if (null != response) {
                    response.setTotalElements(response.getTotalNum());

                    Integer totalRow = response.getTotalNum();
                    Integer pageSize = Integer.parseInt(request.getSize());
                    Integer totalPages = totalRow % pageSize == 0 ? totalRow / pageSize : totalRow / pageSize + 1;
                    response.setTotalPages(totalPages);

                    response.setContent(response.getList());
                }

                LOGGER.info("还款交易响应:{}", response);
            } else {
                LOGGER.info("还款交易响应:{}", queryResponse.code());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok().body(response);
    }


    @ApiOperation(value = "还款交易流水", notes = "还款交易流水")
    @PostMapping(value = "/deductBillQuery")
    public ResponseEntity<DeductBillResponse> deductBillQuery(
            @RequestBody ApplyInfoQueryRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to applyInfoQuery ");

        String baseUrl = repayUri;

        String urlBuilder = baseUrl +
                "/customersystem/repay/" +
                request.getRepayApplyNo() +
                "/deduct_bill" +
                "?pageNum=" + (Integer.parseInt(request.getPage()) + 1) +
                "&pageSize=" + request.getSize();

        if (null != request.getStartTime()) {
            urlBuilder += "&startTime=" + request.getStartTime().getTime();
        }
        if (null != request.getEndTime()) {
            urlBuilder += "&endTime=" + request.getEndTime().getTime();
        }

        DeductBillResponse response = null;

        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder()
                .url(urlBuilder)
                .build();

        Call call = client.newCall(req);

        Response queryResponse;
        try {
            LOGGER.info("还款交易流水请求:{}", urlBuilder);
            queryResponse = call.execute();
            if (200 == queryResponse.code()) {
                response = JSON.parseObject(queryResponse.body().string(), DeductBillResponse.class);

                if (null != response) {
                    response.setTotalElements(response.getTotalNum());

                    Integer totalRow = response.getTotalNum();
                    Integer pageSize = Integer.parseInt(request.getSize());
                    Integer totalPages = totalRow % pageSize == 0 ? totalRow / pageSize : totalRow / pageSize + 1;
                    response.setTotalPages(totalPages);

                    response.setContent(response.getList());
                }

                LOGGER.info("还款交易流水响应:{}", response);
            } else {
                LOGGER.info("还款交易流水响应:{}", queryResponse.code());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "还款交易信息查询", notes = "还款交易信息查询")
    @PostMapping(value = "/repaymentInfoQuery")
    public ResponseEntity<RepaymentInfoResponse> repaymentInfoQuery(
            @RequestBody ApplyInfoQueryRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to applyInfoQuery ");

        String baseUrl = repayUri;

        String urlBuilder = baseUrl +
                "/customersystem/repay/getRepaymentInfoLpV2" +
                "?uid=" + request.getUid() +
                "&pageNo=" + (Integer.parseInt(request.getPage()) + 1) +
                "&pageSize=" + request.getSize();

        if (null != request.getStartTime()) {
            urlBuilder += "&startTime=" + request.getStartTime().getTime();
        }
        if (null != request.getEndTime()) {
            urlBuilder += "&endTime=" + request.getEndTime().getTime();
        }
        if (null != request.getRepayStatus()) {
            urlBuilder += "&repayStatus=" + request.getRepayStatus();
        }

        RepaymentInfoResponse response = null;

        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder()
                .url(urlBuilder)
                .build();

        Call call = client.newCall(req);
        Response queryResponse;

        try {
            LOGGER.info("还款交易信息查询请求:{}", urlBuilder);
            queryResponse = call.execute();
            if (200 == queryResponse.code()) {
                response = JSON.parseObject(queryResponse.body().string(), RepaymentInfoResponse.class);

                if (null != response) {
                    response.setTotalElements(response.getTotalNum());

                    Integer totalRow = response.getTotalNum();
                    Integer pageSize = Integer.parseInt(request.getSize());
                    Integer totalPages = totalRow % pageSize == 0 ? totalRow / pageSize : totalRow / pageSize + 1;
                    response.setTotalPages(totalPages);

                    response.setContent(response.getList());
                }

                LOGGER.info("还款交易信息查询响应:{}", response);
            } else {
                LOGGER.info("还款交易信息查询响应:{}", queryResponse.code());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "信用卡还款记录查询", notes = "信用卡还款记录查询")
    @PostMapping(value = "/creditCardInfoQuery")
    public ResponseEntity<List<CreditCardInfoQueryResponse>> creditCardInfoQuery(
            @RequestBody ApplyInfoQueryRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to creditCardInfoQuery ");

        String baseUrl = repayUri;

        String urlBuilder = baseUrl +
                "/customersystem/repay/creditCard_info" +
                "?uid=" + request.getUid();

        List<CreditCardInfoQueryResponse> response = new ArrayList<>();

        OkHttpClient client = new OkHttpClient();
        Request req = new Request.Builder()
                .url(urlBuilder)
                .build();

        Call call = client.newCall(req);

        Response queryResponse;
        try {
            LOGGER.info("信用卡还款记录查询请求:{}", urlBuilder);
            queryResponse = call.execute();

            response = JSON.parseArray(queryResponse.body().string(), CreditCardInfoQueryResponse.class);
            LOGGER.info("信用卡还款记录查询响应:{}", response);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok().body(response);
    }


    @GetMapping("/queryOutSourceAiFollowup")
    public ResponseEntity<Object> queryOutSourceAiFollowup(@RequestParam("currentPage") Integer currentPage,
                                                           @RequestParam("pageSize") Integer pageSize,
                                                           @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                                           @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                                           @RequestParam("custNo") String custNo,
                                                           @RequestParam(value = "collectionStatus", required = false) String collectionStatus,
                                                           @RequestParam(value = "collectionType", required = false) String collectionType,
                                                           @RequestParam(value = "contactsName", required = false) String contactsName,
                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        cn.caijiajia.aresplus.dto.resp.outsource.OutsourcingRecordsResponse outsourcingRecordsResponse
                = aresPlusFeignClient.queryOutSourceAiFollowup( currentPage,
                                                                pageSize,
                                                                collectionStartAt,
                                                                collectionEndAt,
                                                                custNo,
                                                                collectionStatus,
                                                                collectionType,
                                                                contactsName,
                                                                userModel.getToken());
        return ResponseEntity.ok(outsourcingRecordsResponse);
    }


}
