package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendSmsRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.QSmsTemplate;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.SmsTemplateRequest;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import cn.fintecher.fplms.service.service.SmsSendService;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.*;

/**
 * 短信记录
 * The type Sms tem controller.
 *
 * @Auther: guoqiang.ma
 * @Description: 短信记录
 * @Date: 12 :55 下午 2020/12/19
 */
@RestController
@RequestMapping("/api/smsTemplate")
@Api(value = "执行短信")
public class SmsTemController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SmsTemController.class);
    @Autowired
    private SmsTemplateRepository smsTemplateRepository;
    @Autowired
    private SmsSendService smsSendService;
    @Autowired
    private Configs configs;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 根据短信分级查出所有的短信模板信息
     * @param type       the type
     * @param mobileType the mobile type
     * @param contId     the cont id
     * @param userModel  the user model
     * @return the all sms template
     */
    @ApiOperation(value = "by渠道查出所有可以使用短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/getAllSmsTemplate")
    public ResponseEntity<Object> getAllSmsTemplate(@RequestParam Integer type,@RequestParam String mobileType,
                                                    @RequestParam Long contId, @ApiIgnore @CurrentOperator UserModel userModel) {
        CommonResult originalSmsTemplate = aresPlusFeignClient.getOriginalSmsTemplate(type, mobileType, contId, userModel.getToken());
        return ResponseEntity.ok(originalSmsTemplate);
    }

    /**
     * 查出所有的短信模板信息
     * @param smsTemplateRequest smsTemplateRequest
     * @param userModel userModel
     * @return ResponseEntity<Map<String, Object>>
     */
    @ApiOperation(value = "查询短信记录", notes = "查询短信记录")
    @PostMapping(value = "/getAllSmsTemplateById")
    public ResponseEntity<Map<String, Object>> getAllSmsTemplateById(@RequestBody SmsTemplateRequest smsTemplateRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to find all tag logs,{}", smsTemplateRequest);
        Map<String, Object> map = smsSendService.buildMessageContent(smsTemplateRequest, userModel);
        return ResponseEntity.ok().body(map);
    }

    /**
     * 执行页中发送短信的功能
     * @param sendSmsRequest sendSmsRequest
     * @param userModel userModel
     * @return CommonResult
     */
    @PostMapping("/sendSms")
    @ApiOperation(value = "执行页中发送短信的功能", notes = "执行页中发送短信的功能")
    public CommonResult sendSms(@RequestBody SendSmsRequest sendSmsRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to find all tag logs,{}", sendSmsRequest);
        return aresPlusFeignClient.sendSms(sendSmsRequest,userModel.getToken());
    }

    /**
     * 发送闪信
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @ApiOperation(value = "发送闪信", notes = "发送闪信")
    @PostMapping("/sendFlashLetter")
    public CommonResult<?> sendFlashLetter(@RequestBody SendFlashLetterRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 操作人Id
        req.setOperatorId(userModel.getUserId());
        // 发送闪信
        return aresPlusFeignClient.sendFlashLetter(req);
    }

    /**
     * 测试检查是否需要发短信
     * @param caseNumber caseNumber
     * @return ResponseEntity<Boolean>
     */
    @PostMapping("/testIsNeedSendSMS")
    @ApiOperation(value = "测试检查是否需要发短信", notes = "测试检查是否需要发短信")
    public ResponseEntity<Boolean> testIsNeedSendSMS(@RequestParam String caseNumber) {
        boolean needSendSMS = smsSendService.isNeedSendSMS(caseNumber);
        return ResponseEntity.ok().body(needSendSMS);
    }


    /**
     * 查询短信模板配置
     * @param templateCode templateCode
     * @param templateName templateName
     * @param templateType templateType
     * @param archive archive
     * @param pageable pageable
     * @param userModel userModel
     * @return ResponseEntity<Page<SmsTemplate>>
     */
    @ApiOperation(value = "查询短信模板配置", notes = "查询短信模板配置")
    @GetMapping(value = "/getAllSmsTemplateInfo")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<SmsTemplate>> getAllSmsTemplateInfo(@RequestParam (value = "templateCode", required = false) String templateCode,
                                                                   @RequestParam(value  = "templateName", required = false) String templateName,
                                                                   @RequestParam(value  = "templateType", required = false) String templateType,
                                                                   @RequestParam(value  = "archive", required = false) Integer archive,
                                                                   @ApiIgnore Pageable pageable,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
        booleanBuilder.and(QSmsTemplate.smsTemplate.privatization.eq(SmsPrivatizationEnum.PUBLIC));
        if (Objects.nonNull(templateCode)) {
            booleanBuilder.and(QSmsTemplate.smsTemplate.templateCode.eq(templateCode));
        }
        if (Objects.nonNull(templateName)) {
            booleanBuilder.and(QSmsTemplate.smsTemplate.templateName.eq(templateName));
        }
        if (Objects.nonNull(templateType)) {
            booleanBuilder.and(QSmsTemplate.smsTemplate.templateType.eq(templateType));
        }
        if (Objects.nonNull(archive)) {
            booleanBuilder.and(QSmsTemplate.smsTemplate.archive.eq(archive));
        }
        booleanBuilder.and(QSmsTemplate.smsTemplate.tenantCode.eq(userModel.getSelectTenantCode()));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC,"updatedAt"));
        Page<SmsTemplate> smsTemplates = smsTemplateRepository.findAll(booleanBuilder, pageable);
        Page<SmsTemplate> result = new PageImpl<>(smsTemplates.getContent(), smsTemplates.getPageable(), smsTemplates.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    /**
     * 新增短信模板配置
     * @param smsTemplateRequest smsTemplateRequest
     * @param userModel userModel
     * @return ResponseEntity<List<SmsTemplate>>
     */
    @ApiOperation(value = "新增短信模板配置", notes = "新增短信模板配置")
    @PostMapping(value = "/addSmsTemplateInfo")
    public ResponseEntity<List<SmsTemplate>> addSmsTemplateInfo(@Validated @RequestBody SmsTemplateRequest smsTemplateRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to get all user: {}", smsTemplateRequest);
        SmsTemplate smsTemplate = new SmsTemplate();
        boolean exists = smsTemplateRepository.exists(QSmsTemplate.smsTemplate.templateName.eq(smsTemplateRequest.getTemplateName()).and(QSmsTemplate.smsTemplate.deleteStatus.eq(0)));
        if (exists) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_NAME_IS_EXIST_CODE, ErrorResponseConstant.SMS_TEMPLATE_NAME_IS_EXIST_MSG);
        }
        boolean idExist = smsTemplateRepository.exists(QSmsTemplate.smsTemplate.templateCode.eq(smsTemplateRequest.getTemplateCode()).and(QSmsTemplate.smsTemplate.deleteStatus.eq(0)));
        if (idExist) {
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.SMS_TEMPLATE_CODE_IS_EXIST_MSG);
        }
        if(StringUtils.isBlank(smsTemplateRequest.getTemplateCode())){
            //自定义私有化短信模板生成模板号规则
            smsTemplate.setTemplateCode(userModel.getUserId() + "-" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS));
        }else{
            smsTemplate.setTemplateCode(smsTemplateRequest.getTemplateCode());
        }
        smsTemplate.setTemplateName(smsTemplateRequest.getTemplateName());
        smsTemplate.setArchive(smsTemplateRequest.getArchive());
        smsTemplate.setTemplateType(smsTemplateRequest.getTemplateType().toString());
        smsTemplate.setConfinedNumber(smsTemplateRequest.getConfinedNumber());
        smsTemplate.setStartOverdue(smsTemplateRequest.getStartOverdue());
        smsTemplate.setEndOverdue(smsTemplateRequest.getEndOverdue());
        smsTemplate.setTemplateContent(smsTemplateRequest.getTemplateContent());
        smsTemplate.setOperatorId(userModel.getUserId());
        smsTemplate.setOperatorRealName(userModel.getUserName());
        smsTemplate.setCreatedAt(new Date());
        smsTemplate.setUpdatedId(userModel.getUserId());
        smsTemplate.setUpdatedRealName(userModel.getUserName());
        smsTemplate.setUpdatedAt(new Date());
        smsTemplate.setChannel(smsTemplateRequest.getChannel());
        smsTemplate.setContentType(smsTemplateRequest.getContentType());
        smsTemplate.setDeleteStatus(0);
        smsTemplate.setSendType(smsTemplateRequest.getSendType());
        smsTemplate.setTenantCode(userModel.getSelectTenantCode());
        smsTemplate.setPrivatization(smsTemplateRequest.getPrivatization());
        smsTemplateRepository.save(smsTemplate);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 更新短信模板
     * @param smsTemplateRequest smsTemplateRequest
     * @param userModel userModel
     * @return ResponseEntity<List<SmsTemplate>>
     */
    @ApiOperation(value = "更新短信模板配置", notes = "更新短信模板配置")
    @PostMapping(value = "/updateSmsTemplateInfo")
    public ResponseEntity<List<SmsTemplate>> updateSmsTemplateInfo(@Validated @RequestBody SmsTemplateRequest smsTemplateRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to get all user: {}", smsTemplateRequest);

        Optional<SmsTemplate> smsTemplateRepositoryOne = smsTemplateRepository.findById(smsTemplateRequest.getId());
        SmsTemplate smsTemplate = smsTemplateRepositoryOne.get();
        smsTemplate.setTemplateName(smsTemplateRequest.getTemplateName());
        boolean exists = smsTemplateRepository.exists(QSmsTemplate.smsTemplate.templateName.eq(smsTemplateRequest.getTemplateName()).and(QSmsTemplate.smsTemplate.id.ne(smsTemplateRequest.getId())).and(QSmsTemplate.smsTemplate.deleteStatus.eq(0)));
        if (exists){
            throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_NAME_IS_EXIST_CODE, ErrorResponseConstant.SMS_TEMPLATE_NAME_IS_EXIST_MSG);
        }
        if(StringUtils.isBlank(smsTemplateRequest.getTemplateCode())){
            //自定义私有化短信模板生成模板号规则
            smsTemplate.setTemplateCode(userModel.getUserId() + "-" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS));
        }else{
            smsTemplate.setTemplateCode(smsTemplateRequest.getTemplateCode());
        }
        smsTemplate.setChannel(smsTemplateRequest.getChannel());
        smsTemplate.setArchive(smsTemplateRequest.getArchive());
        smsTemplate.setTemplateName(smsTemplateRequest.getTemplateName());
        smsTemplate.setTemplateType(smsTemplateRequest.getTemplateType().toString());
        smsTemplate.setConfinedNumber(smsTemplateRequest.getConfinedNumber());
        smsTemplate.setTemplateContent(smsTemplateRequest.getTemplateContent());
        smsTemplate.setStartOverdue(smsTemplateRequest.getStartOverdue());
        smsTemplate.setEndOverdue(smsTemplateRequest.getEndOverdue());
        smsTemplate.setUpdatedId(userModel.getUserId());
        smsTemplate.setUpdatedRealName(userModel.getUserName());
        smsTemplate.setUpdatedAt(new Date());
        smsTemplate.setSendType(smsTemplateRequest.getSendType());
        smsTemplate.setTenantCode(userModel.getSelectTenantCode());
        smsTemplate.setContentType(smsTemplateRequest.getContentType());
        smsTemplateRepository.saveAndFlush(smsTemplate);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 删除短信模板
     * @param smsTemplateRequest smsTemplateRequest
     * @param userModel userModel
     * @return ResponseEntity<List<SmsTemplate>>
     */
    @ApiOperation(value = "删除短信模板", notes = "删除短信模板")
    @PostMapping(value = "/delSmsTemplateInfo")
    public ResponseEntity<List<SmsTemplate>> delSmsTemplateInfo(@RequestBody SmsTemplateRequest smsTemplateRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        LOGGER.debug("REST request to get all user: {}", smsTemplateRequest);

        Optional<SmsTemplate> byId = smsTemplateRepository.findById(smsTemplateRequest.getId());
        if (byId.isPresent()){
            SmsTemplate smsTemplate=byId.get();
            smsTemplate.setDeleteStatus(1);
            smsTemplate.setUpdatedId(userModel.getUserId());
            smsTemplate.setUpdatedRealName(userModel.getUserName());
            smsTemplate.setUpdatedAt(new Date());
            smsTemplateRepository.save(smsTemplate);
        }

        return ResponseEntity.ok().body(null);
    }

    /**
     * 查询短信模板配置
     * @param templateCode templateCode
     * @param templateName templateName
     * @param templateType templateType
     * @param archive archive
     * @param page page
     * @param size size
     * @param sort sort
     * @param userModel userModel
     * @return ResponseEntity<Page<SmsTemplate>>
     */
    @ApiOperation(value = "查询短信模板配置", notes = "查询短信模板配置")
    @GetMapping(value = "/getSmsTemplateInfoBycode")
    public ResponseEntity<SmsTemplate> getSmsTemplateInfoBycode(@RequestParam (value = "templateCode", required = true) String templateCode,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
        booleanBuilder.and(QSmsTemplate.smsTemplate.templateCode.eq(templateCode));
        booleanBuilder.and(QSmsTemplate.smsTemplate.tenantCode.eq(userModel.getSelectTenantCode()));
        Iterable<SmsTemplate> smsTemplates = smsTemplateRepository.findAll(booleanBuilder);
        if(smsTemplates.iterator().hasNext()){
            return ResponseEntity.ok().body(smsTemplates.iterator().next());
        }
        return null;
    }


    /**
     * Gets cloud mobile sms template.
     *
     * @param type      the type
     * @param contId    the cont id
     * @param userModel the user model
     * @return the cloud mobile sms template
     */
    @ApiOperation(value = "by渠道查出所有可以使用短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/getCloudMobileSmsTemplate")
    public ResponseEntity<Object> getCloudMobileSmsTemplate(@RequestParam Integer type,
                                                    @RequestParam Long contId, @ApiIgnore @CurrentOperator UserModel userModel) {
        CommonResult cloudMobileSmsTemplate = aresPlusFeignClient.getCloudMobileSmsTemplate(type, contId, userModel.getToken());
        return ResponseEntity.ok(cloudMobileSmsTemplate);
    }


}
