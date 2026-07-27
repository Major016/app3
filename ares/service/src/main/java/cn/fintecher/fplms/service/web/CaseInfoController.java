package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseInfoNoteBookResponse;
import cn.fintecher.fplms.service.model.response.CaseTransferModel;
import cn.fintecher.fplms.service.model.response.CaseWaitDistributeResponse;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.CaseInfoRecordService;
import cn.fintecher.fplms.service.service.CaseInfoService;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.TelCaseTransferService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @Author: qijigui
 * @Date: 2018-09-11 10:26
 * @Description:
 */
@RestController
@RequestMapping("/api/caseInfoController")
@Api(value = "案件操作记录处理")
public class CaseInfoController {

    private static final Logger logger = LoggerFactory.getLogger(CaseInfoController.class);
    @Autowired
    CaseInfoService caseInfoService;

    @Autowired
    private TelCaseTransferService telCaseTransferService;
    @Autowired
    private CaseInfoRecordService caseInfoRecordService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseStopService caseStopService;

    @ApiOperation(value = "案件导入-查询所有待分配案件", notes = "案件导入-查询所有待分配案件")
    @GetMapping(value = "/getAllDistributeCaseInfos")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseWaitDistributeResponse>> getAllDistributeCaseInfos(CaseBaseSearchRequest caseSearchRequest,
                                                                                      @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to get all distribute case infos : {} ", caseSearchRequest);
        Page<CaseWaitDistributeResponse> result = caseInfoService.getAllDistributeCaseInfos(caseSearchRequest, userModel, pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "待分配案件金额统计", notes = "待分配案件金额统计")
    @GetMapping(value = "/getAllDistributeCaseInfosAmount")
    public ResponseEntity<Map<String, String>> getAllDistributeCaseInfosAmount(CaseBaseSearchRequest caseSearchRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get getAllDistributeCaseInfosAmount");
        Map<String, String> map = caseInfoService.getAllDistributeCaseInfosAmount(caseSearchRequest, userModel);
        return ResponseEntity.ok().body(map);
    }

    @ApiOperation(value = "待分配案件分案金额统计", notes = "待分配案件分案金额统计")
    @PostMapping(value = "/distributeCaseTransferCaseAmount")
    public ResponseEntity<Map<String, String>> distributeCaseTransferCaseAmount(@RequestBody DistributeTransferAmountRequest caseSearchRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get distributeCaseTransferCaseAmount");
        Map<String, String> map = caseInfoService.distributeCaseTransferCaseAmount(caseSearchRequest, userModel);
        return ResponseEntity.ok().body(map);
    }

    @ApiOperation(value = "待分配案件分案下一步", notes = "待分配案件分案下一步")
    @PostMapping(value = "/distributeCaseNext")
    public ResponseEntity<List<CaseTransferModel>> distributeCaseNext(@RequestBody @Valid ManualDistributeCaseRequest request,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distributeCaseNext {}", request);
        if (request.getIsFullData() && Objects.nonNull(request.getCaseSearchRequest())) {
            request.setCaseIds(caseInfoService.getAllDistributeCaseIds(request.getCaseSearchRequest()));
        }
        List<CaseTransferModel> distribute = telCaseTransferService.distribute(request, userModel, true, false);
        return ResponseEntity.ok().body(distribute);
    }

    @ApiOperation(value = "待分配案件分案确定", notes = "待分配案件分案确定")
    @PostMapping(value = "/distributeCaseConfirm")
    public ResponseEntity<Void> distributeCaseConfirm(@RequestBody @Valid ManualDistributeCaseRequest request,
                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distributeCaseConfirm {}", request);
        if (request.getIsFullData() && Objects.nonNull(request.getCaseSearchRequest())) {
            request.setCaseIds(caseInfoService.getAllDistributeCaseIds(request.getCaseSearchRequest()));
        }
        telCaseTransferService.distribute(request, userModel, false, false);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "待分配案件-案件导出", notes = "待分配案件-案件导出")
    @GetMapping(value = "/distributeCaseInfosExport")
    public ResponseEntity<String> distributeCaseInfosExport(CaseBaseSearchRequest request,
                                                       @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        String url = caseInfoService.distributeCaseInfosExport(request, userModel);
        return ResponseEntity.ok().body(url);
    }

    @ApiOperation(value = "待分配案件-跟进导出", notes = "待分配案件-跟进导出")
    @GetMapping(value = "/distributeCaseInfosExportFollow")
    public ResponseEntity<String> distributeCaseInfosExportFollow(CaseBaseSearchRequest request,
                                                         @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        String url = caseInfoService.distributeCaseInfosExportFollow(request, userModel);

        return ResponseEntity.ok().body(url);
    }

    @ApiOperation(value = "案件导入-待分配案件-手工分配-按条件分配", notes = "案件导入-查询所有待分配案件")
    @PostMapping(value = "/distributeCaseInfoByRequest")
    public ResponseEntity<Void> distributeCaseInfoByRequest(@RequestBody CaseBaseSearchRequest caseSearchRequest,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distributeCaseInfoByRequest : {} ", caseSearchRequest);
        caseInfoService.distributeCaseInfoByRequest(caseSearchRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "案件导入-待分配案件-手工分配-按条件分配-查询要分配案件个数", notes = "案件导入-查询所有待分配案件")
    @PostMapping(value = "/getCaseCount")
    public ResponseEntity<Integer> getCaseCount(@RequestBody CaseBaseSearchRequest caseSearchRequest) {
        logger.debug("REST request to getCaseCount : {} ", caseSearchRequest);
        Integer caseCount = caseInfoService.getCaseCount(caseSearchRequest);
        return ResponseEntity.ok().body(caseCount);
    }

    @ApiOperation(value = "案件导入-待分配案件-手工分配-按条件分配-查询要分配案件总金额", notes = "案件导入-查询所有待分配案件")
    @PostMapping(value = "/getOverdueAmount")
    public ResponseEntity<BigDecimal> getOverdueAmount(@RequestBody CaseBaseSearchRequest caseSearchRequest) {
        logger.debug("REST request to getOverdueAmount : {} ", caseSearchRequest);
        BigDecimal overdueAmount = caseInfoService.getOverdueAmount(caseSearchRequest);
        return ResponseEntity.ok().body(overdueAmount);
    }

    @ApiOperation(value = "案件导入-待分配案件-手工分配", notes = "案件导入-待分配案件-手工分配")
    @PostMapping(value = "/distributeCaseInfo")
    public ResponseEntity<Void> distributeCaseInfo(@RequestBody CaseDistributeRequest caseDistributeRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distribute dataimp case : {} ", caseDistributeRequest);
        caseInfoService.distributeCaseInfo(caseDistributeRequest, userModel);
        logger.info("分配完成");
        return ResponseEntity.ok().body(null);
    }



    @ApiOperation(value = "案件导入-待分配案件-手工分配-查询系统参数中部门催收天数", notes = "案件导入-查询所有待分配案件")
    @GetMapping(value = "/getCollectionDays")
    public ResponseEntity<Integer> getCollectionDays(@RequestParam DepartmentType distributeType, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to getCollectionDays : {} ", distributeType);
        Integer caseCount = caseInfoService.getCollectionDays(distributeType, userModel.getCompanyCode());
        return ResponseEntity.ok().body(caseCount);
    }

    @PostMapping("/caseInfoMarkColor")
    @ApiOperation(value = "案件颜色打标", notes = "案件颜色打标")
    public ResponseEntity<Void> caseInfoMarkColor(@RequestBody CaseMarkParams caseMarkParams,
                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to mark color");
        caseInfoRecordService.markCaseColor(caseMarkParams);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/caseInfoNoteBook")
    @ApiOperation(value = "案件记事本", notes = "案件记事本")
    public ResponseEntity<Void> caseInfoNoteBook(@RequestBody CaseNoteBookRequest noteBookRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        if(noteBookRequest.getNoteBook() != null && noteBookRequest.getNoteBook().length() > 500){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"文本太长");
        }
        caseInfoRecordService.addNoteBook(noteBookRequest.getCaseInfoRecordId(),noteBookRequest.getNoteBook());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/getCaseInfoRecordById")
    @ApiOperation(value = "查询分案信息", notes = "查询分案信息")
    public ResponseEntity<CaseInfoNoteBookResponse> getCaseInfoRecordById(@RequestParam Long caseInfoRecordId){
        CaseInfoNoteBookResponse caseInfoRecordById = caseInfoRecordService.getCaseInfoRecordById(caseInfoRecordId);
        return ResponseEntity.ok().body(caseInfoRecordById);
    }

    @PostMapping("/caseInfoHandWorkCode")
    @ApiOperation(value = "案件手工标识", notes = "案件手工标识")
    public ResponseEntity<Void> caseInfoHandWorkCode(@RequestBody CaseHandWorkRequest handWorkRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        caseInfoRecordService.addHandWork(handWorkRequest.getCaseNumber(),handWorkRequest.getHandworkCode());
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "手动分案下一步", notes = "手动分案下一步")
    @PostMapping(value = "/allotCaseNext")
    public ResponseEntity<List<CaseTransferModel>> allotCaseNext(@RequestBody @Valid ManualDistributeCaseRequest request,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distributeCaseNext {}", request);
        if (request.getIsFullData() && Objects.nonNull(request.getCaseSearchRequest())) {
            request.setCaseIds(caseInfoService.getAllDistributeCaseIds(request.getCaseSearchRequest()));
        }
        List<CaseTransferModel> distribute = telCaseTransferService.allotCase(request, userModel, true, false);
        return ResponseEntity.ok().body(distribute);
    }


    @ApiOperation(value = "停催解除", notes = "停催解除")
    @PostMapping(value = "/Stoprushlift")
    public ResponseEntity<List<String>> stoprushlift(@RequestBody CaseInfoRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "查询停催状态", notes = "查询停催状态")
    @GetMapping(value = "/queryStopCaseStatus")
    public CommonResult queryStopCaseStatus(@Valid CaseStopQueryRequest request) {
        return caseStopService.queryStopCaseStatus(request.getUid(),request.getMobile(),request.getType());
    }

    @ApiOperation(value = "查询案件信息(质检）", notes = "查询案件信息(质检）")
    @GetMapping(value = "/queryInfoByUid")
    public ResponseEntity queryInfoByUid(String uid) {
        CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
        if(caseInfo != null ){
            return ResponseEntity.ok(caseInfo);
        }
        return null;
    }


    @ApiOperation(value = "输入项查询委外到期日", notes = "输入项查询委外到期日")
    @GetMapping(value = "/queryEntrustEndDate")
    public JSONObject queryEntrustEndDate(@RequestParam("uid") String uid) {
        return caseInfoService.queryEntrustEndDate(uid);
    }

    @ApiOperation(value = "输入项查询客户留存到期日", notes = "输入项查询客户留存到期日")
    @GetMapping(value = "/queryCaseExpireDate")
    public JSONObject queryCaseExpireDate(@RequestParam("uid") String uid) {
        return caseInfoService.queryCaseExpireDate(uid);
    }

}

