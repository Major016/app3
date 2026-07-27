package cn.caijiajia.collectioncore.service.feign;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.resp.cycle.*;
import cn.caijiajia.collectioncore.domain.bo.PushQualityMsg;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author xiongzixuan.
 * @date 2022/2/21.
 */
@FeignClient(name = "ares", path = "/ares")
public interface AresFeignClient {

    /**
     * 查询案件最近的电话码
     *
     * @param caseNumber
     * @param phone
     * @return
     */
    @GetMapping("/predict/call/common/latest/phone/code")
    String getLatestPhoneCode(@RequestParam("caseNumber") String caseNumber, @RequestParam("phone") String phone);

    @GetMapping("/predict/call/common/black/list/judge")
    PredictCallBlackListResultResp getBlackListResult(@RequestParam("caseNumber") String caseNumber, @RequestParam("phone") String phone,@RequestParam("contactType") String contactType);

    @GetMapping("/api/phoneCode/phoneCodesList")
    List<PhoneCodeResp> getPhoneCode(@RequestParam("phoneCodes") List<String> phoneCodes);

    @PostMapping("/api/PlcCallRecordController/queryRecordsUrl")
    JSONObject queryRecordsUrl(@RequestBody QueryRecordsUrlReq recordsUrlReq);

    @GetMapping("/api/departmentController/queryAllDepartments")
    List<SubDepartmentResponse> queryAllDepartment();

    @GetMapping("/api/PlcCallRecordController/queryCallRecordForQI")
    QICallRecordResponse queryCallRecordByCallId(@RequestParam("callId") String callId);

    @GetMapping("/api/mobileAccount/queryAccountInfoByAccount")
    MobileAccountMainResponse queryAccountInfoByDeviceOwnerId(@RequestParam("account") String account, @RequestParam("createTime") String createTime);

    @GetMapping(value = "/api/userController/getAllUsersByDept")
    String getAllUsersByDept(@RequestParam("deptCode") String deptCode);

    @GetMapping(value = "/api/PlcCallRecordController/queryUidByPhone")
    String queryUidByPhone(@RequestParam("phone") String phone);

    @GetMapping(value = "/api/departmentController/queryDepartmentByCode")
    List<SubDepartmentResponse> queryDepartmentByCode(@RequestParam("deptCode") String deptCode);

    @GetMapping(value = "/api/userController/getUserByUserName")
    DeptStaffResp getUserByUserName(@RequestParam("userName") String userName);

    @GetMapping(value = "/api/caseInfoController/queryInfoByUid")
    CustomerInfoVo queryInfoByUid(@RequestParam("uid") String uid);

    @GetMapping(value = "/api/personalContactController/queryContactByUidAndPhone")
    List<ContactInfoVo> queryContactByUidAndPhone(@RequestParam("phone") String phone,@RequestParam("uid") String uid);

    @PostMapping("/api/caseImport/toManual")
    CaseImportManualResponse toManual(@RequestBody CaseImportManualRequest caseImportManualRequest);

    /**
     * 案件停催
     */
    @PostMapping("/api/caseStopService/feign/caseStop")
    CaseStopFeignResponse caseStop(@RequestBody CaseStopFeignRequest request);

    /**
     * 案件解除停催
     */
    @PostMapping("/api/caseStopService/feign/caseStopRemove")
    CaseStopFeignResponse caseStopRemove(@RequestBody CaseStopRemoveFeignRequest request);

    @GetMapping(value = "/api/PlcCallRecordController/queryCallRecordForQIByCall")
    PushQualityMsg queryCallRecordForQIByCall(@RequestParam("callId") String callId);

    @GetMapping("/predict/call/common/case/getZhuCuiCity/{caseNumber}")
    String getZhuCuiCity(@PathVariable("caseNumber")String caseNumber);

    @PostMapping("/api/workPhone/queryAllMobileDevice")
    QueryAllMobileResponse queryAllMobileDevice();


    /**
     * 查询停催案件信息
     *
     * @param request request
     * @return CaseStopInfoResponse
     */
    @PostMapping("/api/caseStopService/feign/queryCaseStopInfo")
    CaseStopInfoResponse queryCaseStopInfo(@RequestBody CaseStopInfoRequest request);

}
