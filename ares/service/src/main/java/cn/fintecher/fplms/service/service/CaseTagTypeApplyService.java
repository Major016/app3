package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.CaseTypeSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.request.FindAllApplyRequest;
import cn.fintecher.fplms.service.model.request.PauseCaseRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Case tag type apply service.
 *
 * @Auther: xiaqun
 * @Description:
 * @Date: 10 :46 上午 2020/11/21
 */
@Service("caseTagTypeApplyService")
public class CaseTagTypeApplyService extends TextService {

    @Autowired
    private CaseTagTypeApplyRepository caseTagTypeApplyRepository;
    @Autowired
    private CaseApplyRecordService caseApplyRecordService;
    @Autowired
    private CaseAdjustTypeRepository caseAdjustTypeRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private UserTagRepository userTagRepository;
    @Autowired
    private TagLogRepository tagLogRepository;

    /**
     * 单笔调整
     *
     * @param request   the request
     * @param userModel the user model
     */
    public void singleAdjustment(CaseTypeSingleAdjustmentRequest request, UserModel userModel) {
        QCaseTagTypeApply qCaseTagTypeApply = QCaseTagTypeApply.caseTagTypeApply;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qCaseTagTypeApply.caseNumber.eq(request.getCaseNumber()).and(qCaseTagTypeApply.applyStatus.eq(ApplyStatus.PENDING)));
        Optional<CaseTagTypeApply> optional = caseTagTypeApplyRepository.findOne(builder);
        if (optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "存在待审批的账户类型调整申请,不能重复申请");
        }
        CaseTagTypeApply caseTagTypeApply = new CaseTagTypeApply();
        MyBeanUtils.copyPropertiesIgnoreNull(request, caseTagTypeApply);
        //状态 待审批
        caseTagTypeApply.setApplyStatus(ApplyStatus.PENDING);
        Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(request.getCaseNumber()));
        if (!caseInfoOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户信息不存在或者其组合标识与操作人权限不符");
        }
        CaseInfo caseInfo = caseInfoOptional.get();
        //经办人ID
        caseTagTypeApply.setAgentId(userModel.getUserId());
        //经办人代号
        caseTagTypeApply.setAgentCode(userModel.getHandCode());
        //经办人姓名
        caseTagTypeApply.setAgentName(userModel.getRealName());
        //申请人部门的名称
        caseTagTypeApply.setDepartmentId(userModel.getDeptId());
        //申请人部门代号
        caseTagTypeApply.setDepartmentNo(userModel.getDeptNo());
        //申请人部门名称
        caseTagTypeApply.setDepartmentName(userModel.getDeptName());
        //经办时间
        caseTagTypeApply.setMaintainDate(ZwDateUtil.getNowDateTime());
        //创建时间
        caseTagTypeApply.setCreatedAt(ZwDateUtil.getNowDateTime());
        caseTagTypeApply.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseTagTypeApply.setTypeId(request.getTypeId());
        caseTagTypeApply.setTypeName(request.getTypeName());
        //生成单笔调整审批流
        ApplyCategory applyCategory = ApplyCategory.CASE_ADJUSTMENT;
        PauseCaseRequest applyRequest = new PauseCaseRequest();
        applyRequest.setCaseNumber(caseInfo.getCaseNumber());
        applyRequest.setApplyCategory(applyCategory);
        applyRequest.setApplyDescription(request.getNote());
        ApplyResponse apply = caseApplyRecordService.createApproval(applyRequest, userModel);
        String applyNo = apply.getApplyNo();
        caseTagTypeApply.setApplyNo(applyNo);
        caseTagTypeApply.setTenantCode(userModel.getSelectTenantCode());
        caseTagTypeApplyRepository.save(caseTagTypeApply);
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
    }

    /**
     * 更新申请状态，供审批通过后调用
     *
     * @param applyStatus the apply status
     * @param applyNo     the apply no
     * @param userModel   the user model
     */
    public void updateApplyStatus(ApplyStatus applyStatus, String applyNo, UserModel userModel) {
        Optional<CaseTagTypeApply> applyOptional = caseTagTypeApplyRepository.findOne(QCaseTagTypeApply.caseTagTypeApply.applyNo.eq(applyNo));
        if (!applyOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户类型调整申请不存在");
        }
        //修改申请
        CaseTagTypeApply caseTagTypeApply = applyOptional.get();
        caseTagTypeApply.setApplyStatus(applyStatus);
        caseTagTypeApply.setReviewerId(userModel.getUserId());
        caseTagTypeApply.setReviewerCode(userModel.getUserCode());
        caseTagTypeApply.setReviewerName(userModel.getRealName());
        caseTagTypeApply.setReviewerDate(ZwDateUtil.getNowDateTime());
        caseTagTypeApply.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseTagTypeApplyRepository.save(caseTagTypeApply);

        //如果通过的话修改账户和客户标签
        if (Objects.equals(applyStatus, ApplyStatus.PASS)) {
            List<TagLog> tagLogs = new ArrayList<>();
            Optional<CaseAdjustType> caseAdjustTypeOptional = caseAdjustTypeRepository.findById(caseTagTypeApply.getTypeId());
            if (!caseAdjustTypeOptional.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该调整类型不存在");
            }
            CaseAdjustType caseAdjustType = caseAdjustTypeOptional.get();
            List<UserTag> userTags = new ArrayList<>(caseAdjustType.getUserTags());
            List<UserTag> delTags = new ArrayList<>(caseAdjustType.getDelTags());
            Map<TagLevel, List<UserTag>> map = userTags.stream().collect(Collectors.groupingBy(UserTag::getTagLevel));
            Map<TagLevel, List<UserTag>> delMap = delTags.stream().collect(Collectors.groupingBy(UserTag::getTagLevel));
            BooleanBuilder builder = new BooleanBuilder();
            //修改账户信息
            Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findOne(builder.and(QCaseInfo.caseInfo.caseNumber.eq(caseTagTypeApply.getCaseNumber())));
            if (!caseInfoOptional.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户信息不存在或者其组合标识与操作人权限不符");
            }
            CaseInfo caseInfo = caseInfoOptional.get();
            List<UserTag> delUserTags = new ArrayList<>();

            /**分界线-账户层标签*********************************************************************************/

            //处理新增的非系统标签
            if (map.containsKey(TagLevel.AT) || delMap.containsKey(TagLevel.AT)) {
                List<UserTag> targets = new ArrayList<>();
                TagLog tagLog = generateLog(TagLevel.AT, caseInfo,caseTagTypeApply.getPhoneNo(),caseInfo.getCustomerName(),
                        caseTagTypeApply.getIdCard(), caseTagTypeApply.getAgentId(),
                        caseTagTypeApply.getAgentName(),caseTagTypeApply.getAgentCode());
                //记录上一次AT
                Set<UserTag> lastAts = userTagRepository.findUserTagSetByCaseId(caseInfo.getId());
                List<String> names = new ArrayList<>();
                lastAts.forEach(e -> names.add(e.getDescription()));
                tagLog.setLastAt(StringUtils.join(names, ","));
                Optional<UserTag> maxOptional = lastAts.stream().min(Comparator.comparingInt(UserTag::getPriority));
                maxOptional.ifPresent(userTag -> tagLog.setLastMaxAt(userTag.getDescription()));
                if(map.containsKey(TagLevel.AT)){
                    List<UserTag> list = map.get(TagLevel.AT).stream().filter(e -> e.getTagStatus().equals(CommonState.ENABLED)).collect(Collectors.toList());
                    list.forEach(e -> {
                        UserTag userTag = new UserTag();
                        MyBeanUtils.copyProperties(e, userTag);
                        userTag.setId(null);
                        userTag.setIsSystem(CommonFlag.NO);
                        userTag.setAgentId(caseTagTypeApply.getAgentId());
                        userTag.setAgentCode(caseTagTypeApply.getAgentCode());
                        userTag.setAgentName(caseTagTypeApply.getAgentName());
                        userTag.setMaintainDate(caseTagTypeApply.getMaintainDate());
                        userTag.setUpdatedAt(ZwDateUtil.getNowDateTime());
                        userTag.setReviewerId(userModel.getUserId());
                        userTag.setReviewerCode(userModel.getUserCode());
                        userTag.setReviewerName(userModel.getRealName());
                        userTag.setReviewerDate(ZwDateUtil.getNowDateTime());
                        calcExpirationDate(userTag);
                        targets.add(userTag);
                    });
                    //处理原始标签 重复的替换 不重复的不作处理
                    List<UserTag> repeat = new ArrayList<>();
                    for (UserTag at : lastAts) {
                        for (UserTag target : targets) {
                            if (target.getDescription().equals(at.getDescription())) {
                                repeat.add(at);
                                break;
                            }
                        }
                    }
                    if (!repeat.isEmpty()) {
                        //需要删除的标签
                        delUserTags.addAll(repeat);
                        //过滤重复的标签
                        lastAts.removeAll(repeat);
                    }
                }
                targets.addAll(lastAts);
                //处理删除的非系统标签
                if (delMap.containsKey(TagLevel.AT)) {
                    List<UserTag> list1 = delMap.get(TagLevel.AT);
                    List<UserTag> repeat1 = new ArrayList<>();
                    for (UserTag target : targets) {
                        for (UserTag userTag : list1) {
                            if (userTag.getDescription().equals(target.getDescription())) {
                                repeat1.add(target);
                                break;
                            }
                        }
                    }
                    if (!repeat1.isEmpty()) {
                        targets.removeAll(repeat1);
                        delUserTags.addAll(repeat1);
                    }
                }
                //记录本次AT
                List<String> currentNames = new ArrayList<>();
                targets.forEach(e -> currentNames.add(e.getDescription()));
                tagLog.setCurrentAt(StringUtils.join(currentNames, ","));
                Optional<UserTag> maxCurrentOptional = targets.stream().min(Comparator.comparingInt(UserTag::getPriority));
                maxCurrentOptional.ifPresent(userTag -> tagLog.setCurrentMaxAt(userTag.getDescription()));
                tagLog.setCaseId(caseInfo.getId());
                tagLog.setAgentCode(caseTagTypeApply.getAgentCode());
                tagLogs.add(tagLog);
                caseInfo.setUserTags(new HashSet<>(targets));
            }
            caseInfoRepository.save(caseInfo);
            userTagRepository.deleteAll(delUserTags);
            if (!tagLogs.isEmpty()) {
                tagLogRepository.saveAll(tagLogs);
            }
        }
    }

    /**
     * 过期客户标签调整申请
     *
     * @param applyNo 审批号
     */
    public void overdueCaseTagTypeApply(String applyNo) {
        Optional<CaseTagTypeApply> applyOptional = caseTagTypeApplyRepository.findOne(QCaseTagTypeApply.caseTagTypeApply.applyNo.eq(applyNo));
        if (applyOptional.isPresent()) {
            CaseTagTypeApply caseTagTypeApply = applyOptional.get();
            caseTagTypeApply.setApplyStatus(ApplyStatus.OVERDUE);
            caseTagTypeApply.setUpdatedAt(new Date());
            caseTagTypeApplyRepository.save(caseTagTypeApply);
        }
    }

    /**
     * 分页查询案件类型调整申请
     *
     * @param request  the request
     * @param pageable the pageable
     * @return the page
     */
    public Page<CaseTagTypeApply> findAllApply(FindAllApplyRequest request, Pageable pageable) {
        BooleanBuilder builder = request.getBuilder();
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdAt"));
        return caseTagTypeApplyRepository.findAll(builder, pageable);
    }

    /**
     * 根据ID获取案件类型调整申请信息
     *
     * @param applyNo the apply no
     * @return the case tag apply by no
     */
    public CaseTagTypeApply getCaseTagApplyByNo(String applyNo) {
        Optional<CaseTagTypeApply> optional = caseTagTypeApplyRepository.findOne(QCaseTagTypeApply.caseTagTypeApply.applyNo.eq(applyNo));
        if (optional.isPresent()) {
            return optional.get();
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户类型调整申请不存在");
        }
    }

}
