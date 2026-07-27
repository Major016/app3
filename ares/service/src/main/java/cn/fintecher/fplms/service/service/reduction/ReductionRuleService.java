package cn.fintecher.fplms.service.service.reduction;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ReductionRuleStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ReductionRule;
import cn.fintecher.fplms.entity.domain.ReductionRuleProportion;
import cn.fintecher.fplms.service.model.request.ReductionRuleListRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleProportionRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleRequest;
import cn.fintecher.fplms.service.model.response.ReductionRuleListResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleProportionResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleResponse;
import cn.fintecher.fplms.service.repository.ReductionRuleProportionRepository;
import cn.fintecher.fplms.service.repository.ReductionRuleRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 减免规则
 *
 * @author shijianpeng
 */
@Service
public class ReductionRuleService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ReductionRuleRepository reductionRuleRepository;
    @Resource
    private ReductionRuleProportionRepository reductionRuleProportionRepository;
    @Resource
    private ModelMapper modelMapper;

    /**
     * 增加时，校验减免规则
     *
     * @param request request
     */
    public void checkReductionRuleWhenAdd(ReductionRuleRequest request) {
        // 校验规则代码
        String code = request.getCode();
        List<Long> reductionRuleIdList = reductionRuleRepository.queryIdByCode(code);
        if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则代码已经存在");
        }
        // 校验规则名称
        String name = request.getName();
        reductionRuleIdList = reductionRuleRepository.queryIdByName(name);
        if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则名称已经存在");
        }
        // 校验状态
        Integer status = request.getStatus();
        if (ReductionRuleStatus.ENABLED.getCode().equals(status)) {
            // 校验状态为启用的规则
            reductionRuleIdList = reductionRuleRepository.queryIdByStatus(ReductionRuleStatus.ENABLED.getCode());
            if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "仅支持一条规则生效（状态为启用）");
            }
        }
    }

    /**
     * 删除时，校验减免规则
     *
     * @param id id
     * @return ReductionRule
     */
    public ReductionRule checkReductionRuleWhenDelete(Long id) {
        // 获取规则
        Optional<ReductionRule> reductionRuleOptional = reductionRuleRepository.findById(id);
        if (!reductionRuleOptional.isPresent()) {
            logger.info("reductionRule is null,id:{}", id);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前规则数据不存在！");
        }
        ReductionRule reductionRule = reductionRuleOptional.get();
        // 校验状态
        if (ReductionRuleStatus.ENABLED.getCode().equals(reductionRule.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前规则正在使用中，不可删除！");
        }
        return reductionRule;
    }

    /**
     * 更新时，校验减免规则
     *
     * @param request request
     */
    public void checkReductionRuleWhenUpdate(Long id, ReductionRuleRequest request) {
        String code = request.getCode();
        // 校验规则代码
        List<Long> reductionRuleIdList = reductionRuleRepository.queryIdByCode(code);
        reductionRuleIdList.remove(id);
        if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则代码已经存在");
        }
        // 校验规则名称
        String name = request.getName();
        reductionRuleIdList = reductionRuleRepository.queryIdByName(name);
        reductionRuleIdList.remove(id);
        if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则名称已经存在");
        }
        // 校验状态
        Integer status = request.getStatus();
        if (ReductionRuleStatus.ENABLED.getCode().equals(status)) {
            reductionRuleIdList = reductionRuleRepository.queryIdByStatus(ReductionRuleStatus.ENABLED.getCode());
            reductionRuleIdList.remove(id);
            if (CollectionUtils.isNotEmpty(reductionRuleIdList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "仅支持一条规则生效（状态为启用）");
            }
        }
    }

    /**
     * 减免规则新增
     *
     * @param request   req
     * @param userModel 当前用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void addReductionRule(ReductionRuleRequest request, UserModel userModel) {
        Date now = new Date();
        ReductionRule reductionRule = new ReductionRule();
        reductionRule.setCode(request.getCode());
        reductionRule.setName(request.getName());
        reductionRule.setStatus(request.getStatus());
        reductionRule.setOperatorId(userModel.getUserId());
        reductionRule.setOperatorRealName(userModel.getRealName());
        reductionRule.setCreatedAt(now);
        reductionRule.setUpdatedAt(now);
        // 转换成实体
        List<ReductionRuleProportionRequest> reductionRuleProportionRequestList = request.getReductionRuleProportions();
        List<ReductionRuleProportion> reductionRuleProportionList = reductionRuleProportionRequestList.stream().map(reductionRuleProportionRequest -> {
            ReductionRuleProportion reductionRuleProportion = new ReductionRuleProportion();
            reductionRuleProportion.setReductionRuleCode(request.getCode());
            reductionRuleProportion.setCustomerLevel(reductionRuleProportionRequest.getCustomerLevel());
            reductionRuleProportion.setPlanType(reductionRuleProportionRequest.getPlanType());
            reductionRuleProportion.setInterestExpenseType(reductionRuleProportionRequest.getInterestExpenseType());
            reductionRuleProportion.setReductionProportion(reductionRuleProportionRequest.getReductionProportion());
            reductionRuleProportion.setOperatorId(userModel.getUserId());
            reductionRuleProportion.setOperatorRealName(userModel.getRealName());
            reductionRuleProportion.setCreatedAt(now);
            reductionRuleProportion.setUpdatedAt(now);
            return reductionRuleProportion;
        }).collect(Collectors.toList());
        // 保存数据
        reductionRuleRepository.save(reductionRule);
        // 保存数据
        reductionRuleProportionRepository.saveAll(reductionRuleProportionList);
    }

    /**
     * 删除减免规则
     *
     * @param reductionRule reductionRule
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteReductionRule(ReductionRule reductionRule) {
        // 删除数据
        String code = reductionRule.getCode();
        reductionRuleRepository.delete(reductionRule);
        reductionRuleProportionRepository.deleteByReductionRuleCode(code);
    }

    /**
     * 减免规则修改
     *
     * @param id        id
     * @param request   req
     * @param userModel 当前用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateReductionRule(Long id, ReductionRuleRequest request, UserModel userModel) {
        Date now = new Date();
        String code = request.getCode();
        ReductionRule reductionRule = new ReductionRule();
        reductionRule.setId(id);
        reductionRule.setCode(code);
        reductionRule.setName(request.getName());
        reductionRule.setStatus(request.getStatus());
        reductionRule.setOperatorId(userModel.getUserId());
        reductionRule.setOperatorRealName(userModel.getRealName());
        reductionRule.setCreatedAt(now);
        reductionRule.setUpdatedAt(now);
        // 转换成实体
        List<ReductionRuleProportionRequest> reductionRuleProportionRequestList = request.getReductionRuleProportions();
        List<ReductionRuleProportion> reductionRuleProportionList = reductionRuleProportionRequestList.stream().map(reductionRuleProportionRequest -> {
            ReductionRuleProportion reductionRuleProportion = new ReductionRuleProportion();
            reductionRuleProportion.setReductionRuleCode(request.getCode());
            reductionRuleProportion.setCustomerLevel(reductionRuleProportionRequest.getCustomerLevel());
            reductionRuleProportion.setPlanType(reductionRuleProportionRequest.getPlanType());
            reductionRuleProportion.setInterestExpenseType(reductionRuleProportionRequest.getInterestExpenseType());
            reductionRuleProportion.setReductionProportion(reductionRuleProportionRequest.getReductionProportion());
            reductionRuleProportion.setOperatorId(userModel.getUserId());
            reductionRuleProportion.setOperatorRealName(userModel.getRealName());
            reductionRuleProportion.setCreatedAt(now);
            reductionRuleProportion.setUpdatedAt(now);
            return reductionRuleProportion;
        }).collect(Collectors.toList());
        // 保存数据
        reductionRuleRepository.save(reductionRule);
        // 删除数据
        reductionRuleProportionRepository.deleteByReductionRuleCode(code);
        // 保存数据
        reductionRuleProportionRepository.saveAll(reductionRuleProportionList);
    }

    /**
     * 减免规则获取
     *
     * @param id id
     * @return ReductionRuleResponse
     */
    public ReductionRuleResponse getReductionRule(Long id) {
        // 获取数据
        Optional<ReductionRule> reductionRuleOptional = reductionRuleRepository.findById(id);
        if (!reductionRuleOptional.isPresent()) {
            logger.info("reductionRule is null,id:{}", id);
            return null;
        }
        ReductionRule reductionRule = reductionRuleOptional.get();
        String code = reductionRule.getCode();
        ReductionRuleResponse reductionRuleResponse = new ReductionRuleResponse();
        reductionRuleResponse.setId(id);
        reductionRuleResponse.setCode(code);
        reductionRuleResponse.setName(reductionRule.getName());
        reductionRuleResponse.setStatus(reductionRule.getStatus());
        // 获取数据
        Optional.ofNullable(reductionRuleProportionRepository.findByReductionRuleCode(code))
                .ifPresent(reductionRuleProportionList -> {
                    List<ReductionRuleProportionResponse> reductionRuleProportionResponseList =
                            reductionRuleProportionList.stream().map(this::assembleRuleProportion).collect(Collectors.toList());
                    Comparator<ReductionRuleProportionResponse> customerLevelComparator =
                            Comparator.comparing(ReductionRuleProportionResponse::getCustomerLevel);
                    Comparator<ReductionRuleProportionResponse> planTypeComparator =
                            Comparator.comparing(ReductionRuleProportionResponse::getPlanType).reversed();
                    Comparator<ReductionRuleProportionResponse> interestExpenseTypeLevelComparator =
                            Comparator.comparing(ReductionRuleProportionResponse::getInterestExpenseType).reversed();
                    reductionRuleProportionResponseList.sort(customerLevelComparator
                            .thenComparing(planTypeComparator)
                            .thenComparing(interestExpenseTypeLevelComparator));
                    reductionRuleResponse.setReductionRuleProportions(reductionRuleProportionResponseList);
                });
        return reductionRuleResponse;
    }

    /**
     * 减免规则列表
     *
     * @param request request
     * @return Page<ReductionRuleListResponse>
     */
    public Page<ReductionRuleListResponse> getReductionRuleList(ReductionRuleListRequest request) {
        // 分页条件
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC,
                "updatedAt"));
        BooleanBuilder booleanBuilder = request.generateBooleanBuilder();
        // 查询数据
        Page<ReductionRule> reductionRulePage = reductionRuleRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<ReductionRuleListResponse>>() {
        }.getType();
        // 转换数据
        List<ReductionRuleListResponse> reductionRuleListResponseList = modelMapper.map(reductionRulePage.getContent(), listType);
        return new PageImpl<>(reductionRuleListResponseList, reductionRulePage.getPageable(), reductionRulePage.getTotalElements());
    }

    /**
     * 组装减免比例
     *
     * @param reductionRuleProportion 减免比例
     * @return ReductionRuleProportionResponse
     */
    private ReductionRuleProportionResponse assembleRuleProportion(ReductionRuleProportion reductionRuleProportion) {
        ReductionRuleProportionResponse reductionRuleProportionResponse = new ReductionRuleProportionResponse();
        reductionRuleProportionResponse.setCustomerLevel(reductionRuleProportion.getCustomerLevel());
        reductionRuleProportionResponse.setPlanType(reductionRuleProportion.getPlanType());
        reductionRuleProportionResponse.setInterestExpenseType(reductionRuleProportion.getInterestExpenseType());
        reductionRuleProportionResponse.setReductionProportion(reductionRuleProportion.getReductionProportion());
        return reductionRuleProportionResponse;
    }

}
