package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.sms.SmsTemplateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.QSmsTemplate;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import cn.fintecher.fplms.service.service.PrivateSmsTemplateService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Auther: feiyang.duan
 * @Description: 私有短信模板业务
 * @Date: 2022年05月26日14:50:15
 */
@RestController
@RequestMapping("/api/smsTemplate")
@Api(value = "私有短信模板")
@Slf4j
public class SmsPriTemController {

    @Autowired
    private SmsTemplateRepository smsTemplateRepository;

    @Autowired
    private PrivateSmsTemplateService privateSmsTemplateService;
    @Autowired
    private Configs configs;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 查出短信模板信息
     */
    @ApiOperation(value = "查出当前用户私有短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/myTemplate/list")
    public ResponseEntity<Object> getAllSmsTemplate(PrivateSmsTemplateRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        CommonResult aoChuangSmsTemplate = aresPlusFeignClient.getAoChuangSmsTemplate(request.getOverDueDays(), request.getMobileType(), request.getContId(), userModel.getToken());
        return ResponseEntity.ok(aoChuangSmsTemplate);
    }

    /**
     * 查出短信模板信息
     */
    @ApiOperation(value = "申请私有短信模板", notes = "申请私有短信模板")
    @PostMapping(value = "/myTemplate/apply")
    public ResponseEntity apply(@RequestBody @Validated PrivateSmsTemplateApplyRequest request,
                                @ApiIgnore @CurrentOperator UserModel userModel) {
        privateSmsTemplateService.applyTemplate(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 删除短信模板
     */
    @ApiOperation(value = "删除私有短信模板", notes = "申请私有短信模板")
    @PostMapping(value = "/myTemplate/delete")
    public ResponseEntity delete(@RequestBody @Validated DeleteSmsTemplateRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        Optional<SmsTemplate> smsTemplateOptional = smsTemplateRepository.findById(request.getTemplateId());
        if (smsTemplateOptional.isPresent()) {
            // 是否存在未审批完的草稿
            BooleanBuilder draftBuilder = new BooleanBuilder();
            draftBuilder.and(QSmsTemplate.smsTemplate.draftRelationId.eq(request.getTemplateId()));
            draftBuilder.and(QSmsTemplate.smsTemplate.archive.eq(2));
            boolean exists = smsTemplateRepository.exists(draftBuilder);
            if (exists) {
                throw new CjjClientException(ErrorResponseConstant.SMS_TEMPLATE_APPLY_PENDING_CODE,
                        ErrorResponseConstant.SMS_TEMPLATE_APPLY_PENDING_MSG);
            }
            smsTemplateOptional.get().setArchive(1);
            smsTemplateOptional.get().setDeleteStatus(1);
            smsTemplateOptional.get().setUpdatedId(userModel.getUserId());
            smsTemplateOptional.get().setUpdatedAt(new Date());
            smsTemplateRepository.save(smsTemplateOptional.get());
        }
        return ResponseEntity.ok().build();
    }

    /**
     * 当月能否进行短信模板申请新增or修改
     */
    @ApiOperation(value = "检查能否申请短讯模板", notes = "检查能否申请短信模板")
    @PostMapping(value = "myTemplate/check")
    public ResponseEntity<Boolean> checkTemplate(@RequestBody @Validated PrivateSmsTemplateCheckRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        boolean result = privateSmsTemplateService.checkTemplateModify(request, userModel);
        return ResponseEntity.ok(result);
    }


    @ApiOperation(value = "查询审批中的短信模板", notes = "查询审批中的短信模板")
    @GetMapping(value = "myTemplate/verifyInfo/{applyNo}")
    public ResponseEntity<List<SmsTemplate>> queryById(@PathVariable("applyNo") String applyNo) {
        if (StringUtils.isBlank(applyNo)) {
            return ResponseEntity.ok().build();
        }
        List<String> applyNoList = Arrays.asList(applyNo.split(","));
        BooleanBuilder query = new BooleanBuilder();
        query.and(QSmsTemplate.smsTemplate.applyNo.in(applyNoList));
        Iterable<SmsTemplate> iterable = smsTemplateRepository.findAll(query);
        return ResponseEntity.ok(IterableUtils.toList(iterable));
    }

    /**
     * 查出当前用户私有短信模板信息
     */
    @ApiOperation(value = "查出当前用户私有短信模板信息", notes = "查出当前用户私有短信模板信息")
    @GetMapping(value = "/privateTemplate/list")
    public Page<SmsTemplate> getPrivateSmsTemplate(@Validated PrivateSmsTemplateReq request, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        BooleanBuilder query = new BooleanBuilder();
        query.and(QSmsTemplate.smsTemplate.archive.eq(0));
        query.and(QSmsTemplate.smsTemplate.operatorId.eq(userModel.getUserId()));
        query.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
        if (StringUtils.isNotBlank(request.getTemplateName())) {
            query.and(QSmsTemplate.smsTemplate.templateName.like(request.getTemplateName() + "%"));
        }
        query.and(QSmsTemplate.smsTemplate.privatization.eq(request.getSmsPrivatization()));
        Page<SmsTemplate> result = smsTemplateRepository.findAll(query, pageable);
        return new PageImpl<>(result.getContent(), result.getPageable(), result.getTotalElements());
    }


}
