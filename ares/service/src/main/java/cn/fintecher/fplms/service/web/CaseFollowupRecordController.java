package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseFollowupRecordRepairQueryResponse;
import cn.fintecher.fplms.service.model.response.FollowupRecordResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.AiSummaryService;
import cn.fintecher.fplms.service.service.CaseFollowupRecordService;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.lang.reflect.Type;
import java.util.*;

/**
 * The type Case followup record controller.
 *
 * @Author tzl
 * @Date 2021 /6/16 16:06
 * @Desc
 */
@RestController
@RequestMapping("/api/CaseFollowupRecordController")
@Api(value = "电话总结相关")
public class CaseFollowupRecordController {

    private static final Logger logger = LoggerFactory.getLogger(CaseFollowupRecordController.class);
    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private CaseFollowupRecordRepairRepository caseFollowupRecordRepairRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PlcCallRecordSubRepository plcCallRecordSubRepository;
    @Autowired
    private PlcAiAutoRecordRepository plcAiAutoRecordRepository;
    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    private AiSummaryService aiSummaryService;

    /**
     * Addfollowup response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @PostMapping(value = "/addfollowup")
    @ApiOperation(value = "电话总结", notes = "电话总结")
    public void addfollowup(@RequestBody UpdateFollowupRecordReq request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("手动总结请求参数：{}",request);
        if(StringUtils.isBlank(request.getType())||!"ADD".equals(request.getType())){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未开放");
        }
        CaseFollowupRecord caseFollowupRecord = caseFollowupRecordService.addfollowupNew(request, userModel);
    }

    /**
     * Bool charge path response entity.
     *
     * @param caseNumber the case number
     * @return the response entity
     */
    @ApiOperation(value = "是否跳转历史查询",notes = "是否跳转历史查询")
    @GetMapping(value ="/boolChargePath")
    public ResponseEntity<Boolean> boolChargePath(String caseNumber){
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        if(ObjectUtil.isEmpty(caseInfo)){
            return ResponseEntity.ok(true);
        }
        return ResponseEntity.ok(false);
    }


    /**
     * Model red alert response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "呼入总结", notes = "呼入总结")
    @PutMapping(value = "/addplcincoming")
    public ResponseEntity<Void> modelRedAlert(@RequestBody PlcFollowupIncomingRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        CaseFollowupRecord caseFollowupRecord=new CaseFollowupRecord();
        if (Objects.nonNull(request.getCaseNumber())){
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
            caseFollowupRecord.setContName(request.getContName());
            Optional<PersonalContact> one = personalContactRepository.findOne(QPersonalContact.personalContact.caseNumber.eq(request.getCaseNumber()).and(QPersonalContact.personalContact.contValue.eq(request.getTargetPhone())));
            String findcallid = plcCallRecordReposittory.findcallid(one.get().getContValue(),request.getCaseNumber());
            caseFollowupRecord.setCallId(findcallid);
            caseFollowupRecord.setRelationShip(one.get().getSocialRelation());
            //电话码
            caseFollowupRecord.setPhoneCode(request.getPhoneCode());
            caseFollowupRecord.setFollowContent(request.getFollowContent());
            //操作人id
            caseFollowupRecord.setOperatorId(userModel.getUserId());
            //操作人姓名
            caseFollowupRecord.setOperatorRealName(userModel.getRealName());
            //创建时间
            caseFollowupRecord.setCreatedAt(new Date());
            //修改时间
            caseFollowupRecord.setUpdatedAt(new Date());
            caseFollowupRecordRepository.save(caseFollowupRecord);
        } else {
            caseFollowupRecord.setTargetPhone(request.getTargetPhone());
            caseFollowupRecord.setPhoneCode(request.getPhoneCode());
            caseFollowupRecord.setFollowContent(request.getFollowContent());
            caseFollowupRecordRepository.save(caseFollowupRecord);
        }

        return ResponseEntity.ok().build();
    }


    /**
     * Query fellow up record repair list response entity.
     *
     * @param caseFollowupRecordRepairRequest the case followup record repair request
     * @param userModel                       the user model
     * @param pageable                        the pageable
     * @return the response entity
     */
    @ApiOperation(value = "获取催记补充记录列表", notes = "获取催记补充记录列表")
    @PostMapping(value = "/queryFellowUpRecordRepairList")
    public ResponseEntity<Page<CaseFollowupRecordRepairQueryResponse>> queryFellowUpRecordRepairList(@RequestBody CaseFollowupRecordRepairRequest caseFollowupRecordRepairRequest,
                                                                                                     @ApiIgnore @CurrentOperator UserModel userModel,
                                                                                                     Pageable pageable) {
        logger.debug("caseFollowupRecordRepairRequest: {}", caseFollowupRecordRepairRequest);
        Page<CaseFollowupRecordRepairQueryResponse> page = this.queryCaseFollowupRepairResp(pageable,caseFollowupRecordRepairRequest,userModel);
        return ResponseEntity.ok().body(page);
    }

    /**
     * Query case followup repair resp page.
     *
     * @param pageable                        the pageable
     * @param caseFollowupRecordRepairRequest the case followup record repair request
     * @param userModel                       the user model
     * @return the page
     */
    public Page<CaseFollowupRecordRepairQueryResponse> queryCaseFollowupRepairResp(Pageable pageable,
                                                                         CaseFollowupRecordRepairRequest caseFollowupRecordRepairRequest, UserModel userModel) {
        //查询条件
        int day = ObjectUtil.isEmpty(configs.getAresFellowRecordRepairTime()) ? 0 : configs.getAresFellowRecordRepairTime();
        logger.info("aresFellowRecordRepairTime:{}",configs.getAresFellowRecordRepairTime());
        caseFollowupRecordRepairRequest.setEndTimeMin(DateUtil.beginOfDay(DateUtil.offsetDay(new Date(),day)));//最小值
        caseFollowupRecordRepairRequest.setEndTimeMax(DateUtil.endOfDay(new Date()));//最大值
        caseFollowupRecordRepairRequest.setCallName(userModel.getUserName());//callid的经办是当前登录人
        BooleanBuilder booleanBuilder = caseFollowupRecordRepairRequest.generateQueryBuilder();
        //排序条件
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "callTime"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        //查询
        Page<CaseFollowupRecordRepair> all = caseFollowupRecordRepairRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CaseFollowupRecordRepairQueryResponse>>() {}.getType();
        List<CaseFollowupRecordRepairQueryResponse> recordRepairQueryResponses = modelMapper.map(all.getContent(), listType);

        ConstantRequest req = new ConstantRequest();
        req.setParentParamCode("callType_callrecord");
        List<ConstantConfigResponse> constantConfigResponses = systemBasisFeignClient.queryConstantByParamCache(req);

        recordRepairQueryResponses.forEach(e->{
            e.setContValue(PrivacyUtil.encryptMobile(e.getContValue()));
            //填充callType名称
            //先判断resp中的callTypeDesc是否存在，存在说明是从aresplus过来，就直接跳过
            if(StringUtils.isEmpty(e.getCallTypeDesc()) && !CollectionUtils.isEmpty(constantConfigResponses)){
                Integer callType = e.getCallType();
                if (callType != null){
                    String valueOf = String.valueOf(callType);
                    constantConfigResponses.stream()
                            .filter(constantConfig -> constantConfig.getParamValue().equals(valueOf))
                            .findFirst().ifPresent(realConfig -> e.setCallTypeDesc(realConfig.getParamName()));
                    if(StringUtils.isEmpty(e.getCallTypeDesc())){
                        e.setCallTypeDesc(valueOf);
                    }
                }
            }


            //填充ai总结信息
            PlcAiAutoRecord plcAiAutoRecord = plcAiAutoRecordRepository.selectByCallId(e.getCallId());
            if (Objects.nonNull(plcAiAutoRecord)) {
                e.setAiPhoneCode(plcAiAutoRecord.getCommunicateResult());
                e.setAiCollectionRecord(plcAiAutoRecord.getSummary());
            }
        });
        return new PageImpl<>(recordRepairQueryResponses, all.getPageable(), all.getTotalElements());
    }

    /**
     * 客服调用总结查询
     *
     * @param request the request
     * @return the response entity
     */
    @GetMapping("/queryCaseFollowupRecord")
    public ResponseEntity<List<FollowupRecordResponse>> queryFollowupRecord(FollowupRecordRequest request) {
        List<FollowupRecordResponse> records = caseFollowupRecordService.queryFollowupRecord(request);
        return ResponseEntity.ok(records);
    }

    /**
     * 客服调用总结查询（调解案件查询催收记录）
     *
     * @param request the request
     * @return the response entity
     */
    @GetMapping("/queryCaseFollowupRecord/medFindCollection")
    public ResponseEntity<List<FollowupRecordResponse>> queryFollowupRecordForMedFindCol(FollowupRecordMedFindColRequest request) {
        List<FollowupRecordResponse> records = caseFollowupRecordService.queryFollowupRecordForMedFindCol(request);
        return ResponseEntity.ok(records);
    }

    /**
     * 客服调用总结查询（催收案件查询调解记录）
     *
     * @param request the request
     * @return the response entity
     */
    @GetMapping("/queryCaseFollowupRecord/collectionFindMed")
    public ResponseEntity<List<FollowupRecordResponse>> queryFollowupRecordForColFindMed(FollowupRecordRequest request) {
        List<FollowupRecordResponse> records = caseFollowupRecordService.queryFollowupRecordForColFindMed(request);
        return ResponseEntity.ok(records);
    }

    /**
     * 前端告知是否接通
     *
     * @param request request
     * @return ResponseEntity<Map < String, Object> >
     */
    @ApiOperation(value = "前端告知是否接通", notes = "前端告知是否接通")
    @PostMapping(value = "/isConnected")
    public ResponseEntity<Map<String, Object>> isConnected(@RequestBody CallRecordSubRequest request) {
        Map<String, Object> result = new HashMap<>();
        if(ObjectUtil.isEmpty(request.getCallId()) && ObjectUtil.isEmpty(request.getConnId())){
            result.put("code","1002");
            result.put("message","connId和callId不同时为空");
            return ResponseEntity.ok().body(result);
        }
        //有callId
        if(ObjectUtil.isNotEmpty(request.getCallId())){
            PlcCallRecordSub plcCallRecordSub = plcCallRecordSubRepository.findByCallId(request.getCallId());
            if(ObjectUtil.isNotEmpty(plcCallRecordSub)){
                result.put("code","1003");
                result.put("message","callId已经存在");
                return ResponseEntity.ok().body(result);
            }else {
                PlcCallRecordSub sub = new PlcCallRecordSub();
                sub.setCallId(request.getCallId());
                sub.setCreatedAt(new Date());
                sub.setUpdatedAt(new Date());
                if(ObjectUtil.isNotEmpty(request.getConnId())){
                    PlcCallRecordSub plcCallRecordSub1 = plcCallRecordSubRepository.findByConnId(request.getConnId());
                    if(ObjectUtil.isNotEmpty(plcCallRecordSub1)){//connid已经存在
                        result.put("code","1003");
                        result.put("message","connId已经存在");
                        return ResponseEntity.ok().body(result);
                    }else {
                        sub.setConnId(request.getConnId());
                    }
                }
                plcCallRecordSubRepository.save(sub);
                result.put("code","1000");
                result.put("message","调用成功");
                result.put("callId",request.getCallId());
                return ResponseEntity.ok().body(result);
            }

        }
        //只有connid
        if(ObjectUtil.isNotEmpty(request.getConnId())&&ObjectUtil.isEmpty(request.getCallId())){
            PlcCallRecordSub plcCallRecordSub = plcCallRecordSubRepository.findByConnId(request.getConnId());
            if(ObjectUtil.isNotEmpty(plcCallRecordSub)){
                result.put("code","1003");
                result.put("message","connId已经存在");
                return ResponseEntity.ok().body(result);
            }else {
                PlcCallRecordSub sub = new PlcCallRecordSub();
                sub.setConnId(request.getConnId());
                sub.setCreatedAt(new Date());
                sub.setUpdatedAt(new Date());
                PlcCallRecord callRecord = plcCallRecordReposittory.findByConnId(request.getConnId());
                if(ObjectUtil.isNotEmpty(callRecord)){
                    sub.setCallId(callRecord.getCallId());
                    plcCallRecordSubRepository.save(sub);
                    result.put("code","1000");
                    result.put("message","调用成功");
                    result.put("callId",callRecord.getCallId());
                    return ResponseEntity.ok().body(result);
                }else {
                    plcCallRecordSubRepository.save(sub);
                    result.put("code","1001");
                    result.put("message","调用成功,但没有callId");
                    result.put("callId","");
                    return ResponseEntity.ok().body(result);
                }
            }
        }
        return ResponseEntity.ok().body(result);
    }


    /**
     * Update followup response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @PostMapping(value = "/updateFollowup")
    @ApiOperation(value = "更新电话总结", notes = "更新电话总结")
    public void updateFollowup(@RequestBody UpdateFollowupRecordReq request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("更新电话总结请求参数：{}",request);
        caseFollowupRecordService.updateFollowup(request, userModel);
    }

    /**
     * Ai summary switch response entity.
     *
     * @param userModel the user model
     * @return the response entity
     */
    @GetMapping(value = "/aiSummarySwitch")
    @ApiOperation(value = "获取ai小结开关", notes = "获取ai小结开关")
    public ResponseEntity<Boolean> aiSummarySwitch( @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(aiSummaryService.aiSummarySwitch(userModel.getUserId()));
    }


}
