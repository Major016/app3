package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.caseinfo.CaseInfoReq;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.OutSourceCustomer;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CasePoolAmountResponse;
import cn.fintecher.fplms.service.model.response.OutSourceBatchRecordResponse;
import cn.fintecher.fplms.service.model.response.OutSourceCasePoolResponse;
import cn.fintecher.fplms.service.model.response.OutSourceOperationPreResponse;
import cn.fintecher.fplms.service.service.OutSourceAllotService;
import cn.fintecher.fplms.service.service.OutSourceCaseService;
import cn.fintecher.fplms.service.service.OutSourceCustomerService;
import cn.fintecher.fplms.service.service.OutSourceManualAllotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**  委外管理
 * @Author: chenyuhu
 * @Date: 2021/8/13 19:07
 * @Description:
 */
@Api(value = "委外管理")
@RequestMapping("/api/outSourceCase")
@RestController
public class OutSourceCaseController {

    private final  Logger logger = LoggerFactory.getLogger(OutSourceCaseController.class);

    @Autowired
    private OutSourceCaseService outSourceCaseService;

    @Autowired
    private OutSourceAllotService outSourceAllotService;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private OutSourceManualAllotService outSourceManualAllotService;
    @Autowired
    private Configs configs;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    @ApiOperation(value = "委外待分配案件池", notes = "委外待分配案件池")
    @PostMapping(value = "/tobeDistributedForOutSource")
    public ResponseEntity<Page<OutSourceCasePoolResponse>> tobeDistributedForOutSourceCasePool(@RequestBody OutSourceBaseSearchRequest outSourceBaseSearchRequest,
                                                                                               @ApiIgnore @CurrentOperator UserModel userModel,
                                                                                               Pageable pageable) {
         logger.debug("REST request to get tobeDistributedForOutSource");
        Page<OutSourceCasePoolResponse> casePoolResponses = outSourceCaseService.tobeDistributedForOutSourceCasePool(outSourceBaseSearchRequest, userModel, pageable);
        return ResponseEntity.ok().body(casePoolResponses);
    }


    @ApiOperation(value = "委外待分配案件池-客户总数和欠款总金额", notes = "委外待分配案件池-客户和欠款总金额")
    @PostMapping(value = "/teamPoolCaseAndAmount")
    public ResponseEntity<CasePoolAmountResponse> teamPoolCaseAndAmount(@RequestBody OutSourceBaseSearchRequest outSourceBaseSearchRequest,@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get teamPoolCaseAndAmount");
        outSourceBaseSearchRequest.setTenantCode(userModel.getSelectTenantCode());
        return ResponseEntity.ok().body(outSourceCaseService.teamPoolCaseAndAmount(outSourceBaseSearchRequest));
    }

    @ApiOperation(value = "委外批次列表", notes = "委外批次列表")
    @PostMapping(value = "/viewOutSourceBatchRecord")
    public ResponseEntity<Page<OutSourceBatchRecordResponse>> viewOutSourceBatchRecord(@RequestBody OutSourceBatchRequest sourceBatchRequest,
                                                                                    @ApiIgnore @CurrentOperator UserModel userModel,
                                                                                    Pageable pageable) {
        logger.debug("REST request to get viewOutSourceBatchRecord");
        Page<OutSourceBatchRecordResponse> batchRecordResponses = outSourceCaseService.viewOutSourceBatchRecord(sourceBatchRequest, userModel, pageable);
        return ResponseEntity.ok().body(batchRecordResponses);
    }

    @ApiOperation(value = "委外客户列表", notes = "委外客户列表")
    @PostMapping(value = "/viewOutSourceCustomer")
    public ResponseEntity<Page<OutSourceCustomer>> viewOutSourceCustomer(@RequestBody OutSourceCustomerRequest customerRequest,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel,
                                                                         Pageable pageable) {
        logger.debug("REST request to get viewOutSourceCustomer");
        Page<OutSourceCustomer> outSourceCustomers = outSourceCaseService.viewOutSourceCustomer(customerRequest, userModel, pageable);
        return ResponseEntity.ok().body(outSourceCustomers);
    }

    @ApiOperation(value = "委外客户列表-客户总数和欠款总金额", notes = "委外客户列表-客户总数和欠款总金额")
    @PostMapping(value = "/customerCaseAndAmount")
    public ResponseEntity<CasePoolAmountResponse> customerCaseAndAmount(@RequestBody OutSourceCustomerRequest customerRequest,@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get customerCaseAndAmount");
        customerRequest.setTenantCode(userModel.getSelectTenantCode());
        return ResponseEntity.ok().body(outSourceCaseService.customerCaseAndAmount(customerRequest));
    }

    @ApiOperation(value = "消息进线查询案件池", notes = "消息进线查询案件池")
    @PostMapping(value = "/msgInComeQueryCasePool")
    public Map<String, Object> msgInComeQueryCasePool(@RequestBody CaseInfoReq caseInfoReq, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.getCaseInfoRecordSimple(caseInfoReq, userModel.getToken());
    }

    @ApiOperation(value = "委外个人案件池", notes = "委外个人案件池")
    @PostMapping(value = "/viewOutSourcePersonageCasePool")
    public ResponseEntity<?> personalCasePool(Pageable pageable,
                                              @RequestBody OutSourceCasePoolRequest casePoolRequest,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(outSourceCaseService.personalCasePool(pageable, casePoolRequest, userModel));

    }

    @ApiOperation(value = "委外团队案件池", notes = "委外团队案件池")
    @PostMapping(value = "/outSourceTeamCasePool")
    public ResponseEntity<?> teamCasePool(Pageable pageable,
                                          @RequestBody OutSourceCasePoolRequest casePoolRequest,
                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(outSourceCaseService.teamCasePool(pageable, casePoolRequest, userModel));

    }

    @ApiOperation(value = "委外全部案件池", notes = "委外全部案件池")
    @PostMapping(value = "/outSourceAllCasePool")
    public ResponseEntity<?> allCasePool(Pageable pageable,
                                         @RequestBody OutSourceAllCasePoolRequest request,
                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(outSourceCaseService.allCasePool(pageable, request, userModel));

    }

    @ApiOperation(value = "委外下一个客户号", notes = "委外下一个客户号")
    @GetMapping(value = "/queryNextCaseInfo")
    public ResponseEntity<?> queryNextCase(Pageable pageable,
                                           OutSourceCasePoolRequest request,
                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(outSourceCaseService.queryNextCase(pageable, request, userModel));

    }

    @ApiOperation(value = "委外团队案件池-取消分配", notes = "委外团队案件池-取消分配")
    @PostMapping(value = "/cancelAllot")
    public ResponseEntity<Void> cancelAllot(@RequestBody HandRecoveryRequest handRecoveryRequest,
                                      @ApiIgnore @CurrentOperator UserModel userModel){
        logger.debug("REST request to get cancelAllot");
        outSourceCaseService.cancelAllot(handRecoveryRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "委外待分配案件池- 委外分配试算", notes = "委外待分配案件池- 委外分配试算")
    @PostMapping(value = "/outSourceAllot")
    public ResponseEntity<OutSourceAllotRequest> allotToCompanyTrail(@Validated @RequestBody OutSourceAllotRequest outSourceAllotRequest,
                                                              @ApiIgnore @CurrentOperator UserModel userModel){

        outSourceAllotService.allotToCompanyTrail(outSourceAllotRequest, userModel);
        return ResponseEntity.ok().body(outSourceAllotRequest);
    }

    @ApiOperation(value = "委外待分配案件池- 委外分配前置校验", notes = "委外待分配案件池- 委外分配前置校验")
    @PostMapping(value = "/outSourceAllotJudge")
    public ResponseEntity<Map<String,Object>> outSourceAllotJudge(@RequestBody OutSourceAllotRequest outSourceAllotRequest,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(outSourceAllotService.outSourceAllotJudge(outSourceAllotRequest, userModel));
    }



    @ApiOperation(value = "委外待分配案件池- 确认操作", notes = "委外待分配案件池- 确认操作")
    @PostMapping(value = "/outSourceAllotConfirm")
    public ResponseEntity<Void> outSourceAllotConfirm(@Validated @RequestBody OutSourceAllotRequest outSourceAllotRequest,
                                                                @ApiIgnore @CurrentOperator UserModel userModel){
        if(StringUtils.equalsIgnoreCase(configs.getAresOutsourceConfig(),"1")){
            outSourceAllotService.outSourceAllotConfirm(outSourceAllotRequest, userModel,true);
        }else{
            outSourceAllotService.outSourceAllotConfirmNew(outSourceAllotRequest, userModel,true);
        }
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "委外客户列表 - 收回 / 留案", notes = "委外客户列表 - 收回 / 留案")
    @PostMapping(value = "/customerOperation")
    public ResponseEntity<Void> outSourceCustomer(@Validated @RequestBody OutSourceCustomerRequest outSourceCustomerRequest,
                                                @ApiIgnore @CurrentOperator UserModel userModel){
        outSourceCustomerService.outCustomerOperation(outSourceCustomerRequest,userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "委外客户列表 - 全量收回 / 全量留案 操作接口", notes = "委外客户列表 - 全量收回 / 全量留案  操作接口")
    @PostMapping(value = "/customerOperationBatch")
    public ResponseEntity<Void> outSourceCustomerBatch(@Validated @RequestBody OutSourceCustomerRequest outSourceCustomerRequest,
                                                  @ApiIgnore @CurrentOperator UserModel userModel){
        outSourceCustomerService.outSourceAllOperation(outSourceCustomerRequest,userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "委外客户列表 - 全量收回 / 全量留案 操作预查询接口，主要查操作案件数，以及最小留案时间", notes = "委外客户列表 - 全量收回 / 全量留案  操作预查询接口，主要查操作案件数，以及最小留案时间")
    @PostMapping(value = "/customerOperationBatchPre")
    public ResponseEntity<OutSourceOperationPreResponse> outSourceCustomerBatchPre(@Validated @RequestBody OutSourceCustomerRequest outSourceCustomerRequest,
                                                                                   @ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(outSourceCustomerService.outSourceAllOperationPre(outSourceCustomerRequest,userModel));
    }


    @ApiOperation(value = "委外手动分配", notes = "委外手动分配")
    @PostMapping("/outerManualAllot")
    public void outerManualAllot(@Validated @RequestBody ManualAllotCaseRequest request,
                                @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to manualAllotCase {}", request);
        outSourceManualAllotService.outSourceManualAllot(request, userModel);
    }

}
