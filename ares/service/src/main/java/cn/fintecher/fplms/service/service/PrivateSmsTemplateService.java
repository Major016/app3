package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ContentTypeEnum;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QSmsTemplate;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.PrivateSmsTemplateApplyRequest;
import cn.fintecher.fplms.service.model.request.PrivateSmsTemplateCheckRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import cn.fintecher.fplms.service.service.enums.SmsTemplateChannelEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
public class PrivateSmsTemplateService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SmsTemplateRepository smsTemplateRepository;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private ConstantConfigService constantConfigService;

    /**
     * 提交私有短信模板审批
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyTemplate(PrivateSmsTemplateApplyRequest request, UserModel userModel) {
        // 校验本月能否更新/新增
        PrivateSmsTemplateCheckRequest checkRequest = new PrivateSmsTemplateCheckRequest();
        if (Objects.isNull(request.getId())) {
            checkRequest.setType(1);
            boolean result = this.checkTemplateModify(checkRequest, userModel);
            if (!result) {
                throw new CjjClientException(422, "当月新增短信模板达到限制");
            }
        } else {
            checkRequest.setType(2);
            boolean result = this.checkTemplateModify(checkRequest, userModel);
            if (!result) {
                throw new CjjClientException(423, "当月修改短信模板达到限制");
            }
        }
        // 有传id代表更新，生成草稿并提交审核
        SmsTemplate draftEntity;
        if (Objects.nonNull(request.getId()) && request.getId() > 0L) {
            // 校验该模板是否有未审核完的草稿
            BooleanBuilder draftBuilder = new BooleanBuilder();
            draftBuilder.and(QSmsTemplate.smsTemplate.draftRelationId.eq(request.getId()));
            draftBuilder.and(QSmsTemplate.smsTemplate.archive.eq(2));
            boolean exists1 = smsTemplateRepository.exists(draftBuilder);
            if (exists1) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该模板有更新审批未通过,请先审批");
            }
            // 模板名称不能重复
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QSmsTemplate.smsTemplate.operatorId.eq(userModel.getUserId()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.archive.in(0, 2));
            booleanBuilder.and(QSmsTemplate.smsTemplate.templateName.eq(request.getTemplateName()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.id.ne(request.getId()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
            boolean exists = smsTemplateRepository.exists(booleanBuilder);
            if (exists) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "模板名称不能重复");
            }
            Optional<SmsTemplate> byId = smsTemplateRepository.findById(request.getId());
            SmsTemplate smsTemplate = byId.orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "数据不存在"));
            // 生成草稿entity对象
            draftEntity = this.genDraftEntity(request, userModel, smsTemplate.getId());
        }
        // 未传id代表新增，新增草稿并提交审核
        else {
            // 模板名称不能重复
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QSmsTemplate.smsTemplate.operatorId.eq(userModel.getUserId()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.archive.in(0, 2));
            booleanBuilder.and(QSmsTemplate.smsTemplate.templateName.eq(request.getTemplateName()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
            boolean exists2 = smsTemplateRepository.exists(booleanBuilder);
            if (exists2) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "模板名称不能重复");
            }
            // 生成草稿entity对象
            draftEntity = this.genDraftEntity(request, userModel, null);
        }
        smsTemplateRepository.save(draftEntity);
        // 提交审核
        ApplyCategory applyCategory = ApplyCategory.PRIVATE_SMS_TEMPLATE;
        CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
        caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
        caseApplyRecordCommonRequest.setApplyCategoryType("5");
        caseApplyRecordCommonRequest.setCaseIds(Collections.singletonList(draftEntity.getId()));
        caseApplyRecordCommonRequest.setApplyDescription(draftEntity.getTemplateName());
        caseApplyRecordCommonRequest.setRelationId(draftEntity.getId() + "");
        ApplyResponse applyResponse = caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
        String applyNo = applyResponse.getApplyNo();
        draftEntity.setApplyNo(applyNo);
        smsTemplateRepository.save(draftEntity);
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
        log.info("用户成功提交私有短信模板申请,applyNo={}", applyResponse.getApplyNo());
    }

    private SmsTemplate genDraftEntity(PrivateSmsTemplateApplyRequest request, UserModel userModel, Long draftRelationId) {
        SmsTemplate smsTemplate = new SmsTemplate();
        smsTemplate.setTemplateCode(userModel.getUserId() + "-" + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS));
        smsTemplate.setTemplateName(request.getTemplateName());
        smsTemplate.setConfinedNumber(999);// 暂时模板限发次数限制默认999,若频繁改动可改为confplus配置
        smsTemplate.setStartOverdue(0);
        smsTemplate.setEndOverdue(0);
        smsTemplate.setArchive(2);
        smsTemplate.setTemplateContent(request.getTemplateContent());
        smsTemplate.setDeleteStatus(0);
        smsTemplate.setChannel(request.getChannel());
        smsTemplate.setDraftRelationId(draftRelationId);
        smsTemplate.setOperatorId(userModel.getUserId());
        smsTemplate.setOperatorRealName(userModel.getUserName());
        smsTemplate.setCreatedAt(new Date());
        smsTemplate.setUpdatedId(userModel.getUserId());
        smsTemplate.setUpdatedRealName(userModel.getUserName());
        smsTemplate.setUpdatedAt(new Date());
        smsTemplate.setTenantCode(userModel.getSelectTenantCode());
        smsTemplate.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        smsTemplate.setContentType(ContentTypeEnum.TEMPLATE);
        return smsTemplate;
    }

    /**
     * 处理审批通过
     */
    @Transactional(rollbackFor = Exception.class)
    public void dealApplyPass(String applyNo, ApplyStatus applyStatus) {
        Iterable<SmsTemplate> smsTemplateIterable = smsTemplateRepository.findAll(new BooleanBuilder().and(QSmsTemplate.smsTemplate.applyNo.eq(applyNo)));
        List<SmsTemplate> smsTemplateList = IterableUtils.toList(smsTemplateIterable);
        if (CollectionUtils.isEmpty(smsTemplateList)) {
            return;
        }
        SmsTemplate smsTemplate = smsTemplateList.get(0);
        if (Objects.equals(applyStatus, ApplyStatus.REJECT)) {
            smsTemplate.setArchive(1);
            smsTemplate.setDeleteStatus(1);
            smsTemplate.setUpdatedAt(new Date());
            smsTemplateRepository.save(smsTemplate);
        } else if (Objects.equals(applyStatus, ApplyStatus.PASS)) {
            // 拿出草稿关联主体id
            Long draftRelationId = smsTemplate.getDraftRelationId();
            if (Objects.isNull(draftRelationId) || draftRelationId <= 0L) {
                // 说明没有关联的主体id，为首次新建
                smsTemplate.setArchive(0);
                smsTemplate.setUpdatedAt(new Date());
                smsTemplateRepository.save(smsTemplate);
            } else {
                Optional<SmsTemplate> smsTemplateOptional = smsTemplateRepository.findById(draftRelationId);
                SmsTemplate relationTemplate = smsTemplateOptional.orElseThrow(() -> new CjjClientException(500, "数据不存在"));
                // 把草稿更新的字段更新到关联模板上
                relationTemplate.setTemplateName(smsTemplate.getTemplateName());
                relationTemplate.setTemplateContent(smsTemplate.getTemplateContent());
                relationTemplate.setUpdatedAt(new Date());
                smsTemplateRepository.save(relationTemplate);
                // 把草稿置为作废
                smsTemplate.setArchive(1);
                smsTemplateRepository.save(smsTemplate);
            }
        }
    }

    public boolean checkTemplateModify(PrivateSmsTemplateCheckRequest request, UserModel userModel) {
        // 目前仅有2个场景，场景增多后可增加枚举以及策略模式处理
        // 新增
        if (request.getType() == 1) {
            ConstantConfig constantConfig = constantConfigService.findByParamCode("smsTemplateSaveLimit");
            if (Objects.isNull(constantConfig)) {
                return true;
            }
            // 查询已经创建的私有模板数量
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QSmsTemplate.smsTemplate.operatorId.eq(userModel.getUserId()));
            booleanBuilder.and(QSmsTemplate.smsTemplate.archive.in(0, 2));
            booleanBuilder.and(QSmsTemplate.smsTemplate.draftRelationId.isNull());
            booleanBuilder.and(QSmsTemplate.smsTemplate.deleteStatus.eq(0));
            booleanBuilder.and(QSmsTemplate.smsTemplate.channel.eq(SmsTemplateChannelEnum.AO_CHUANG.name()));
            Iterable<SmsTemplate> iterable = smsTemplateRepository.findAll(booleanBuilder);
            if (Integer.parseInt(constantConfig.getParamValue()) > IterableUtils.toList(iterable).size()) {
                return this.checkMonthlyApplyNum(userModel);
            } else {
                return false;
            }
        }
        // 更新
        else if (request.getType() == 2) {
            return this.checkMonthlyApplyNum(userModel);
        }
        return false;
    }

    /**
     * 创建当前月提交的私有模板申请数量(包含新增or修改)
     */
    private boolean checkMonthlyApplyNum(UserModel userModel){
        Date monthStartDateTime = DateUtils.getMonthStart(new Date());
        String monthStart = DateUtils.convert2Str(monthStartDateTime, DateUtils.YMD);
        Date monthStartDay = DateUtils.parseDateTime(monthStart, DateUtils.YMD);
        ConstantConfig constantConfig = constantConfigService.findByParamCode("smsTemplateApplyLimit");
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSmsTemplate.smsTemplate.operatorId.eq(userModel.getUserId()));
        booleanBuilder.and(QSmsTemplate.smsTemplate.createdAt.after(monthStartDay));
        booleanBuilder.and(QSmsTemplate.smsTemplate.createdAt.before(new Date()));
        booleanBuilder.and(QSmsTemplate.smsTemplate.applyNo.isNotNull());
        booleanBuilder.and(QSmsTemplate.smsTemplate.channel.eq(SmsTemplateChannelEnum.AO_CHUANG.name()));
        Iterable<SmsTemplate> iterable = smsTemplateRepository.findAll(booleanBuilder);
        return Integer.parseInt(constantConfig.getParamValue()) > IterableUtils.toList(iterable).size();
    }

    /**
     * 过期短信模板
     *
     * @param applyNo 审批号
     */
    public void overdueSmsTemplate(String applyNo) {
        SmsTemplate smsTemplate = smsTemplateRepository.queryByApplyNo(applyNo);
        if (smsTemplate == null) {
            logger.info("smsTemplate is null, applyNo:{}", applyNo);
            return;
        }
        smsTemplate.setArchive(1);
        smsTemplate.setDeleteStatus(1);
        smsTemplate.setUpdatedAt(new Date());
        smsTemplateRepository.save(smsTemplate);
    }
}
