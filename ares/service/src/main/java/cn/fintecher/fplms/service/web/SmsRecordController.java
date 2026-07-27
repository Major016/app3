package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.SmsRecordResultResponse;
import cn.fintecher.fplms.service.model.response.SmsReplyRecordResponse;
import cn.fintecher.fplms.service.model.response.SmsSendQueryLogResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import cn.fintecher.fplms.service.service.SmsSendService;
import cn.fintecher.fplms.service.service.SmsService;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.*;

/**
 * 短信记录
 * @Auther: guoqiang.ma
 * @Description: 短信记录
 * @Date: 12:55 下午 2020/12/19
 */
@RestController
@RequestMapping("/api/smsRecord")
@Api(value = "短信记录")
public class SmsRecordController {
    private static final Logger log = LoggerFactory.getLogger(SmsRecordController.class);
    @Autowired
    private SmsRecordRepository smsRecordRepository;
    @Autowired
    private SmsService smsService;
    @Autowired
    private SmsSendService smsSendService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CollectionCoreFeignClient collectionCoreFeignClient;
    /**
     * 分页查询短信发送记录
     * @param request SmsRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return ResponseEntity<Page<SmsRecord>>
     */
    @PostMapping("/findAllSmsRecordLogs")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public ResponseEntity<Page<SmsRecord>> findAllSmsRecordLogs(@RequestBody SmsRecordRequest request,
                                                                 Pageable pageable,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all tag logs,{}", request);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        //账户号
//        if(StringUtils.isNotBlank(request.getAccountNum())){
//            booleanBuilder.and(QSmsRecord.smsRecord.accountNum.like(request.getAccountNum()));
//        }
        //客户号
//        if(StringUtils.isNotBlank(request.getCaseNumber())){
//            booleanBuilder.and(QSmsRecord.smsRecord.accountNum.like(request.getAccountNum()));
//        }
        //客户姓名
        if(StringUtils.isNotBlank(request.getCustomerName())) {
            booleanBuilder.and(QSmsRecord.smsRecord.customerName.like(request.getCustomerName()));
        }
        //身份证号
//        if(StringUtils.isNotBlank(request.getIdCard())) {
//            booleanBuilder.and(QSmsRecord.smsRecord.idCard.like(request.getIdCard()));
//        }
        //手机号
        if(StringUtils.isNotBlank(request.getPhone())) {
            booleanBuilder.and(QSmsRecord.smsRecord.phone.like(request.getPhone()));
        }
        //客户姓名
        if(StringUtils.isNotBlank(request.getCustomerName())) {
            booleanBuilder.and(QSmsRecord.smsRecord.customerName.like(request.getCustomerName()));
        }
        //发送人
        if(StringUtils.isNotBlank(request.getOperatorRealName())) {
            booleanBuilder.and(QSmsRecord.smsRecord.operatorRealName.like(request.getOperatorRealName()));
        }
        //发送时间
        if(Objects.nonNull(request.getCreateTime())) {
            booleanBuilder.and(QSmsRecord.smsRecord.createdAt.eq(request.getCreateTime()));
        }
        //发送状态
        if(request.getSmsStatus() != null) {
            booleanBuilder.and(QSmsRecord.smsRecord.smsStatus.eq(request.getSmsStatus()));
        }
        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(booleanBuilder,pageable);
        List<SmsRecord> aList = smsRecords.getContent();
        Page<SmsRecord> result = new PageImpl<>(aList,smsRecords.getPageable(),smsRecords.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    /**
     * 短信查询接口
     * @param smsSendRecordRequest SmsSendRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return ResponseEntity<Page<SmsRecord>>
     */
    @GetMapping ("/findSmsRecordLog")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<SmsRecord>> findSmsRecordLog(SmsSendRecordRequest smsSendRecordRequest,
                                                             Pageable pageable,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<SmsRecord> result = smsSendService.querySmsRecord(smsSendRecordRequest,pageable,userModel);
        return ResponseEntity.ok().body(result);
    }

    @GetMapping ("/findSmsRecordLog/medFindCollection")
    @ApiOperation(value = "分页查询短信发送记录(调解案件查询催收记录)", notes = "分页查询短信发送记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<SmsRecord>> findSmsRecordLogMedFindCol(SmsSendRecordMedFindColRequest smsSendRecordRequest,
                                                            Pageable pageable,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<SmsRecord> result = smsSendService.querySmsRecordMedFindCol(smsSendRecordRequest,pageable,userModel);
        return ResponseEntity.ok().body(result);
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录)
     * @param smsSendRecordRequest smsSendRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return ResponseEntity<Page<SmsRecord>>
     */
    @GetMapping ("/findSmsRecordLog/collectionFindMed")
    @ApiOperation(value = "分页查询短信发送记录(催收案件查询调解记录)", notes = "分页查询短信发送记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<SmsRecord>> findSmsRecordLogColFindMed(SmsSendRecordRequest smsSendRecordRequest,
                                                            Pageable pageable,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<SmsRecord> result = smsSendService.querySmsRecordColFindMed(smsSendRecordRequest,pageable,userModel);
        return ResponseEntity.ok().body(result);
    }

    /**
     * 短信查询日志
     *
     * @param smsSendQueryLogRequest 短信查询记录请求类
     * @param pageable               分页类
     * @param userModel              登录用户类
     * @return 分页返回类
     */
    @GetMapping("/findSmsSendLog")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<SmsSendQueryLogResponse>> smsSendQueryLog(SmsSendQueryLogRequest smsSendQueryLogRequest,
                                                                         Pageable pageable,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("smsSendQueryLogRequest:{}", smsSendQueryLogRequest);
        Page<SmsSendQueryLogResponse> smsSendQueryLogResponses = smsService.smsSendQueryLog(smsSendQueryLogRequest, userModel, pageable);
        return ResponseEntity.ok().body(smsSendQueryLogResponses);
    }

    /**
     * 短信回复接口
     * @param req SmsQueryRecordRequest
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/result")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public PageBean<SmsRecordResultResponse> result(@RequestBody SmsQueryRecordRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.result(req, userModel);
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录)
     * @param req SmsQueryRecordRequest
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/result/medFindCol")
    @ApiOperation(value = "分页查询短信发送记录(调解案件查询催收记录)", notes = "分页查询短信发送记录")
    public PageBean<SmsRecordResultResponse> resultMedFindCol(@RequestBody SmsQueryRecordMedFindColRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.resultMedFindCol(req, userModel);
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录)
     * @param req SmsQueryRecordRequest
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/result/colFindMed")
    @ApiOperation(value = "分页查询短信发送记录(催收案件查询调解记录)", notes = "分页查询短信发送记录")
    public PageBean<SmsRecordResultResponse> resultColFindMed(@RequestBody SmsQueryRecordMedFindColRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.resultColFindMed(req, userModel);
    }

    /**
     * 获取AI短信记录列表
     *
     * @param aiSmsQueryRequest AI短信查询请求参数，验证其合法性
     * @param userModel 当前操作用户模型，不作为API响应的一部分
     * @return 返回AI短信记录的页面对象，包含页码、大小和记录列表
     */
    @PostMapping("/getAiSmsRecordList")
    @ApiOperation(value = "查询AI短信详情", notes = "查询AI短信详情")
    public cn.caijiajia.collectioncore.common.resp.ResultDto<PageBean<AiSmsRecordListResp>> getAiSmsRecordList(@Validated @RequestBody AiSmsQueryRequest aiSmsQueryRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        List<Long> ids = new ArrayList<>();
        ids.add(aiSmsQueryRequest.getContId());
        List<PersonalContact> personalContacts = personalContactRepository.findPersonalByIds(ids);

        if(CollectionUtils.isEmpty(personalContacts)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "联系人ID不存在");
        }
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(aiSmsQueryRequest.getCaseNumber());
        if(caseInfo==null){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户号不存在");
        }

        AiSmsRecordQueryRequest condition = new AiSmsRecordQueryRequest();
        condition.setPageNo(aiSmsQueryRequest.getPageNo());
        condition.setPageSize(aiSmsQueryRequest.getPageSize());
        condition.setStartTime(aiSmsQueryRequest.getStartDate());
        condition.setEndTime(aiSmsQueryRequest.getEndDate());
        condition.setReceivePhone(personalContacts.get(0).getContValue());
        condition.setUid(caseInfo.getUid());
        condition.setTenent(Arrays.asList("postLoan"));
        condition.setTemplateCode(aiSmsQueryRequest.getTemplateCode());
        cn.caijiajia.collectioncore.common.resp.ResultDto<PageBean<AiSmsRecordListResp>> resultDto = collectionCoreFeignClient.getRecord(condition);
        resultDto.data.getList().stream().forEach(aiSmsRecordListResp -> {
            if(StringUtils.isNotBlank(aiSmsRecordListResp.getReceivePhone())){
                aiSmsRecordListResp.setReceivePhone(PrivacyUtil.encryptMobile(aiSmsRecordListResp.getReceivePhone()));
            }
            if(StringUtils.isNotBlank(aiSmsRecordListResp.getSmsContext())) {
                aiSmsRecordListResp.setSmsContext(aiSmsRecordListResp.getSmsContext().replaceAll("\\w{3,}(\\w{4})", "*****$1"));
                // 脱敏短链
                aiSmsRecordListResp.setSmsContext(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(aiSmsRecordListResp.getSmsContext()));
            }
        });
        return resultDto;
    }

    /**
     * 获取AI短信详情
     *
     * @param id 短信记录的唯一标识符
     * @return 返回一个包含AI短信详情的ResultDto对象
     */
    @GetMapping("/getAiSmsDetail")
    @ApiOperation(value = "分页查询AI短信发送记录", notes = "分页查询AI短信发送记录")
    public cn.caijiajia.collectioncore.common.resp.ResultDto<AiSmsRecordDetailResp> getAiSmsDetail(@RequestParam Long id){
        cn.caijiajia.collectioncore.common.resp.ResultDto<AiSmsRecordDetailResp> resultDto = collectionCoreFeignClient.getRecordDetail(id);
        if(resultDto.getCode().intValue()==200){
            if(StringUtils.isNotBlank(resultDto.getData().getReceivePhone())){
                resultDto.getData().setReceivePhone(PrivacyUtil.encryptMobile(resultDto.getData().getReceivePhone()));
            }
            if(StringUtils.isNotBlank(resultDto.getData().getSmsContext())){
                resultDto.getData().setSmsContext(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(resultDto.getData().getSmsContext()));
            }
            if(CollectionUtils.isNotEmpty(resultDto.getData().getAiSmsSessionDetailVoList())){
                resultDto.getData().getAiSmsSessionDetailVoList().stream().forEach(aiSmsSessionDetailVo -> {
                    if(StringUtils.isNotBlank(aiSmsSessionDetailVo.getSmsContext())){
                        aiSmsSessionDetailVo.setSmsContext(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(aiSmsSessionDetailVo.getSmsContext()));
                    }
                });
            }
        }
        return resultDto;
    }

    /**
     * 获取短信回复记录
     *
     * @param smsReplyRecordRequest 短信回复记录请求参数，验证其合法性
     * @param userModel 当前操作用户模型，不作为API响应的一部分
     * @return 返回一个包含短信回复记录的ResponseEntity对象
     */
    @PostMapping("/reply/record")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public ResponseEntity<SmsReplyRecordResponse> replyRecord(@Validated @RequestBody SmsReplyRecordRequest smsReplyRecordRequest,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("SmsReplyRecordRequest:{}, u_id:{}", smsReplyRecordRequest, userModel.getUid());
        SmsReplyRecordResponse smsReplyRecordResponse = smsService.smsReplyRecord(smsReplyRecordRequest, userModel);
        return ResponseEntity.ok().body(smsReplyRecordResponse);
    }

    /**
     * 获取短信回复记录(调解案件查询催收记录)
     *
     * @param request 短信回复记录请求参数，验证其合法性
     * @param userModel 当前操作用户模型，不作为API响应的一部分
     * @return 返回一个包含短信回复记录的ResponseEntity对象
     */
    @PostMapping("/reply/record/medfindCol")
    @ApiOperation(value = "分页查询短信回复记录(调解案件查询催收记录)", notes = "分页查询短信回复记录(调解案件查询催收记录)")
    public ResponseEntity<SmsReplyRecordResponse> replyRecordMedFindCol(@Validated @RequestBody SmsReplyRecordMedFindColRequest request,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("SmsReplyRecordRequest:{}, u_id:{}", request, userModel.getUid());
        SmsReplyRecordResponse smsReplyRecordResponse = smsService.replyRecordMedFindCol(request, userModel);
        return ResponseEntity.ok().body(smsReplyRecordResponse);
    }


    /**
     * 查找云手机短信发送记录日志
     *
     * @param smsSendRecordRequest 短信发送记录的查询条件
     * @param pageable 分页信息，包括当前页和页面大小
     * @param userModel 当前操作者的信息，用于审计或权限检查
     * @return 返回一个包含短信记录分页查询结果的ResponseEntity对象
     */
    @PostMapping ("/findCloudMobileSmsRecordLog")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public ResponseEntity<Page<SmsRecord>> findCloudMobileSmsRecordLog(@Validated @RequestBody CloudMobileSmsRecordRequest smsSendRecordRequest,
                                                                     Pageable pageable,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<SmsRecord> result = smsSendService.findCloudMobileSmsRecordLog(smsSendRecordRequest,pageable,userModel);
        return ResponseEntity.ok().body(result);
    }


    /**
     * 查找云手机短信发送记录日志-调解
     *
     * @param smsSendRecordRequest 短信发送记录的查询条件
     * @param pageable 分页信息，包括当前页和页面大小
     * @param userModel 当前操作者的信息，用于审计或权限检查
     * @return 返回一个包含短信记录分页查询结果的ResponseEntity对象
     */
    @PostMapping ("/findCloudMobileSmsRecordByMed")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public ResponseEntity<Page<SmsRecord>> findCloudMobileSmsRecordByMed(@Validated @RequestBody CloudMobileSmsRecordByMedRequest smsSendRecordRequest,
                                                                       Pageable pageable,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<SmsRecord> result = smsSendService.findCloudMobileSmsRecordByMed(smsSendRecordRequest,pageable,userModel);
        return ResponseEntity.ok().body(result);
    }

    /**
     * 短信回复接口
     * @param req SmsQueryRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/v2/result")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public PageBean<QuerySmsRecordResp> resultV2(@RequestBody CloudMobileSmsRecordRequest req,
                                                 Pageable pageable,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.resultV2(req, userModel, pageable);
    }

    /**
     * 分页查询短信发送记录(调解案件查询催收记录)
     * @param req SmsQueryRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/v2/result/medFindCol")
    @ApiOperation(value = "分页查询短信发送记录(调解案件查询催收记录)", notes = "分页查询短信发送记录")
    public PageBean<QuerySmsRecordResp> resultMedFindColV2(@RequestBody CloudMobileSmsRecordByMedRequest req,
                                                           Pageable pageable,
                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.resultMedFindColV2(req, userModel, pageable);
    }

    /**
     * 分页查询短信发送记录(催收案件查询调解记录)
     * @param req SmsQueryRecordRequest
     * @param pageable Pageable
     * @param userModel UserModel
     * @return PageBean<SmsRecordResultResponse>
     */
    @PostMapping("/v2/result/colFindMed")
    @ApiOperation(value = "分页查询短信发送记录(催收案件查询调解记录)", notes = "分页查询短信发送记录")
    public PageBean<QuerySmsRecordResp>resultColFindMedV2(@RequestBody CloudMobileSmsRecordByMedRequest req,
                                                          Pageable pageable,
                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return smsSendService.resultColFindMedV2(req, userModel, pageable);
    }
}
