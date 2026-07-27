package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmAvoidTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmResourceTypeEnum;
import cn.fintecher.fplms.service.service.enums.CollectionTypeEnum;
import cn.fintecher.fplms.service.utils.ExcelUtils;
import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QUser.user;

/**
 * @Description 队列相关业务处理
 * @Date 2020/11/18 14:37
 **/
@Slf4j
@Service
public class RuleCodeService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private HandleRepository handleRepository;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private DateStrategyRepository dateStrategyRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private QueueSignHistoryRepository queueSignHistoryRepository;

    @Autowired
    private QueueModifyLogRepository queueModifyLogRepository;

    @Autowired
    private TelCaseTransferService telCaseTransferService;

    @Autowired
    private HandleRemarkRepository handleRemarkRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HandleHistoryRepository handleHistoryRepository;

    @Autowired
    private PlcRoleTenantRepository plcRoleDataAuthRepository;

    @Autowired
    private RuleCodeAlgorithmRepository ruleCodeAlgorithmRepository;

    @Autowired
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private OutSourceCompanyService outSourceCompanyService;

    /**
     * @Description 添加规则码历史
     * @Date 2020/12/3 10:20
     **/
    private Long createRuleCodeHistory(UserModel userModel, CaseQueueAddRequest queue, Operation operation) {
        //规则码修改日志
        RuleCodeModifyLog ruleCodeModifyLog = new RuleCodeModifyLog();
        ruleCodeModifyLog.setOperation(operation);
        ruleCodeModifyLog.setCreatedAt(new Date());
        ruleCodeModifyLog.setUpdatedAt(new Date());
        ruleCodeModifyLog.setRuleId(queue.getId());
        ruleCodeModifyLog.setCreatedId(userModel.getUserId());
        ruleCodeModifyLog.setCreatedRealName(userModel.getRealName());
        RuleCodeHistory ruleCodeHistory = new RuleCodeHistory();
        BeanUtils.copyProperties(queue, ruleCodeHistory,"id");
        ruleCodeHistory.setId(null);
        ruleCodeHistory.setCreatedAt(new Date());
        ruleCodeHistory.setUpdatedAt(new Date());
        ruleCodeModifyLog.setRuleCodeHistory(ruleCodeHistory);
        RuleCodeModifyLog save = queueModifyLogRepository.save(ruleCodeModifyLog);
        return save.getId();
    }

    /**
     * @Description 新增队列
     * @Date 2020/11/18 14:51
     **/
    @Transactional(rollbackFor = Exception.class)
    public void add(CaseQueueAddRequest caseQueueAddRequest, UserModel userModel) {
        if (ruleCodeRepository.existsByRuleCode(caseQueueAddRequest.getRuleCode())) {
            throw new CjjClientException(ErrorResponseConstant.RULE_CODE_REPEAT_CODE,
                    ErrorResponseConstant.RULE_CODE_REPEAT_MSG);
        }
        if (ruleCodeRepository.existsByRuleName(caseQueueAddRequest.getRuleName())) {
            throw new CjjClientException(ErrorResponseConstant.RULE_NAME_REPEAT_CODE,
                    ErrorResponseConstant.RULE_NAME_REPEAT_MSG);
        }
        RuleCode ruleCode = new RuleCode();
        BeanUtils.copyProperties(caseQueueAddRequest, ruleCode, "id");
        ruleCode.setCreatedAt(ZwDateUtil.getNowDateTime());
        ruleCode.setCreatedId(userModel.getUserId());
        ruleCode.setCreatedRealName(userModel.getRealName());
        ruleCode.setUpdatedAt(ZwDateUtil.getNowDateTime());
        ruleCode.setUpdatedId(userModel.getUserId());
        ruleCode.setUpdatedRealName(userModel.getRealName());
        ruleCode.setCodeDistributeType(caseQueueAddRequest.getCodeDistributeType());
        ruleCode.setCodeDistributeParam(caseQueueAddRequest.getCodeDistributeParam());
        ruleCode.setTenantCode(userModel.getSelectTenantCode());
        if( ObjectUtil.isNotEmpty(caseQueueAddRequest.getEmptyType())&& ObjectUtil.isNotEmpty(caseQueueAddRequest.getDateNumber())){
            if("N_DAY".equals(caseQueueAddRequest.getEmptyType().toString())){
                this.setEmptyDate(caseQueueAddRequest,ruleCode);
            }
        }
        // 自动委外特殊处理
        if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
            if (Objects.isNull(caseQueueAddRequest.getDeptId())) {
                throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NULL_CODE,
                        ErrorResponseConstant.DEPARTMENT_IS_NULL_MSG);
            }
            ruleCode.setOutCompanyId(caseQueueAddRequest.getOutCompanyId());
            ruleCode.setHandLevel(caseQueueAddRequest.getHandLevel());
            ruleCode.setExpireDay(caseQueueAddRequest.getExpireDay());
            ruleCode.setExpireMonth(caseQueueAddRequest.getExpireMonth());
            ruleCode.setDeptId(caseQueueAddRequest.getDeptId());
        }
        RuleCode saveRuleCode = ruleCodeRepository.save(ruleCode);
        caseQueueAddRequest.setId(saveRuleCode.getId());
        createRuleCodeHistory(userModel, caseQueueAddRequest, Operation.ADD);
        // 保存算法配置
        this.saveRuleCodeAlgorithm(caseQueueAddRequest, userModel);
    }

    private   void setEmptyDate(CaseQueueAddRequest caseQueueAddRequest,RuleCode ruleCode){
        ruleCode.setDateNumber(caseQueueAddRequest.getDateNumber());
        ruleCode.setEmptyTheDate(this.calculateEmptyTheDate(caseQueueAddRequest.getDateNumber()));
    }

    /**
     * 计算清空日期
     *
     * @param dateNumber dateNumber
     * @return Date 清空日期
     */
    private Date calculateEmptyTheDate(Integer dateNumber) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH)+1;
        String date = year + "-" + month + "-" + dateNumber;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date date1;
        try {
            date1 = sdf.parse(date);
        }catch (ParseException p){
            logger.error("error,dateNumber:{}", dateNumber, p);
            throw new CjjServerException(ErrorResponseConstant.DATE_FORMAT_ERROR_CODE, ErrorResponseConstant.DATE_FORMAT_ERROR_MSG);
        }
        if(date1.getTime()> DateUtil.endOfMonth(new Date()).getTime()){ //33号...月底最后一天
            return DateUtil.beginOfDay(DateUtil.endOfMonth(new Date()));
        }else if(date1.getTime()>= DateUtil.beginOfDay(new Date(System.currentTimeMillis())).getTime()){//28号、29号...当天日期
            return date1;
        }else{//27号...推迟一个月4.27改为5.27
            return DateUtil.offsetMonth(date1, 1);
        }
    }

    /**
     * 规则码分页查询
     *
     * @param caseQueueSearchRequest req
     * @param pageable               pageable
     * @return Page<RuleCodeResponse>
     */
    public Page<RuleCodeResponse> getAllCaseQueue(CaseQueueSearchRequest caseQueueSearchRequest,
                                                  Pageable pageable,
                                                  UserModel userModel) {
        Page<RuleCode> caseQueuePage;
        if (caseQueueSearchRequest == null) {
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QRuleCode.ruleCode1.tenantCode.eq(userModel.getSelectTenantCode()));
            caseQueuePage = ruleCodeRepository.findAll(pageable);
        } else {
            BooleanBuilder booleanBuilder = caseQueueSearchRequest.generateQueryBuilder();
            booleanBuilder.and(QRuleCode.ruleCode1.tenantCode.eq(userModel.getSelectTenantCode()));
            caseQueuePage = ruleCodeRepository.findAll(booleanBuilder, pageable);
        }
        List<RuleCodeResponse> roleModels = modelMapper.map(caseQueuePage.getContent(), new TypeToken<List<RuleCodeResponse>>() {
        }.getType());
        // 组装算法配置
        this.genOutAlgorithm(roleModels);
        return new PageImpl<>(roleModels, caseQueuePage.getPageable(), caseQueuePage.getTotalElements());
    }

    /**
     * 查询列表未匹配上的规则码+名称信息
     *
     * @param caseQueueSearchRequest caseQueueSearchRequest
     * @return RuleCodeNotMatchResponse
     */
    public RuleCodeNotMatchResponse getAllRuleNotMatch(CaseQueueSearchRequest caseQueueSearchRequest) {
        List<String> ruleCodeList = caseQueueSearchRequest.getRuleCodes();
        List<String> ruleNameList = caseQueueSearchRequest.getRuleNames();
        if (CollectionUtils.isEmpty(ruleCodeList) && CollectionUtils.isEmpty(ruleNameList)) {
            return null;
        }
        BooleanBuilder booleanBuilder = caseQueueSearchRequest.generateQueryBuilder();
        Iterable<RuleCode> ruleCodeIterable = ruleCodeRepository.findAll(booleanBuilder);
        Set<String> ruleCodeSet = new HashSet<>();
        Set<String> ruleNameSet = new HashSet<>();
        ruleCodeIterable.forEach(item -> {
            ruleCodeSet.add(item.getRuleCode());
            ruleNameSet.add(item.getRuleName());
        });
        Optional.ofNullable(ruleCodeList).ifPresent(list -> list.removeAll(ruleCodeSet));
        Optional.ofNullable(ruleNameList).ifPresent(list -> list.removeAll(ruleNameSet));
        RuleCodeNotMatchResponse response = new RuleCodeNotMatchResponse();
        response.setRuleCodes(ruleCodeList);
        response.setRuleNames(ruleNameList);
        return response;
    }

    /**
     * @Description 分页查询
     * @Date 2020/11/18 16:29
     **/
    public List<RuleCodeResponse> allRuleCodes(UserModel userModel) {
        QRuleCode code = QRuleCode.ruleCode1;
        BooleanBuilder builder = new BooleanBuilder().and(code.status.eq(CommonState.ENABLED).and(code.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI)));
        builder.and(code.tenantCode.eq(userModel.getSelectTenantCode()));
        List<RuleCode> ruleCodes = IterableUtils.toList(ruleCodeRepository.findAll(builder));
        Type listType = new TypeToken<List<RuleCodeResponse>>() {
        }.getType();
        return modelMapper.map(ruleCodes, listType);
    }


    /**
     * @Description 查询所有规则码
     **/
    public List<RuleCodeResponse> getAllRuleCodes(String tenantCode) {
        QRuleCode code = QRuleCode.ruleCode1;
        BooleanBuilder builder = new BooleanBuilder().and(code.status.eq(CommonState.ENABLED));
        if (StringUtils.isNotBlank(tenantCode)) {
            builder.and(code.tenantCode.eq(tenantCode));
        }
        List<RuleCode> ruleCodes = IterableUtils.toList(ruleCodeRepository.findAll(builder));
        Type listType = new TypeToken<List<RuleCodeResponse>>() {
        }.getType();
        return modelMapper.map(ruleCodes, listType);
    }

    /**
     * @Description 根据主键查询队列信息
     * @Date 2020/11/18 16:29
     **/
    public CaseQueueMessageResponse view(Long id) {
        return getQueueBusinessMessage(id);
    }

    /**
     * @Description 队列启用停用
     * @Date 2020/11/18 16:29
     **/
    public void updateStatus(Long id) {
        Optional<RuleCode> caseQueueOptional = Optional.of(ruleCodeRepository.findById(id)
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG)));
        RuleCode ruleCode = caseQueueOptional.get();
        if ("ENABLED".equals(ruleCode.getStatus().name())) {
            ruleCode.setStatus(CommonState.DISABLED);
        } else {
            ruleCode.setStatus(CommonState.ENABLED);
        }
        ruleCodeRepository.save(ruleCode);
    }

    /**
     * @Description 根据主键删除
     * @Date 2020/11/18 16:29
     **/
    public void delete(Long id) {
        ruleCodeRepository.deleteById(id);
    }

    /**
     * @Description 修改
     * @Date 2020/11/20 9:39
     **/
    @Transactional(rollbackFor = Exception.class)
    public void updateRuleCode(CaseQueueAddRequest caseQueueAddRequest, UserModel userModel) {
        Optional<RuleCode> caseQueueOptional = Optional.of(ruleCodeRepository.findById(caseQueueAddRequest.getId())
                .orElseThrow(() -> new CjjServerException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG)));
        RuleCode ruleCode = caseQueueOptional.get();
        RuleCode byRuleName = ruleCodeRepository.findByRuleName(caseQueueAddRequest.getRuleName());
        if((Objects.nonNull(byRuleName)) && (!byRuleName.getId().equals(ruleCode.getId()))){
            throw new CjjClientException(ErrorResponseConstant.RULE_NAME_REPEAT_CODE,
                    ErrorResponseConstant.RULE_NAME_REPEAT_MSG);
        }
        ruleCode.setRuleCategory(caseQueueAddRequest.getRuleCategory());
        ruleCode.setRuleName(caseQueueAddRequest.getRuleName());
        ruleCode.setStatus(caseQueueAddRequest.getStatus());
        ruleCode.setPtpRetainedDays(caseQueueAddRequest.getPtpRetainedDays());
        // 催收资源清空日期 不是必填项可以为空
        ruleCode.setEmptyTheDate(caseQueueAddRequest.getEmptyTheDate());
        ruleCode.setEmptyType(caseQueueAddRequest.getEmptyType());
        ruleCode.setDateNumber(caseQueueAddRequest.getDateNumber());
        ruleCode.setMiddleMonthClear(caseQueueAddRequest.getMiddleMonthClear());
        ruleCode.setCodeDistributeType(caseQueueAddRequest.getCodeDistributeType());
        ruleCode.setCodeDistributeParam(caseQueueAddRequest.getCodeDistributeParam());
        if( ObjectUtil.isNotEmpty(caseQueueAddRequest.getEmptyType())&& ObjectUtil.isNotEmpty(caseQueueAddRequest.getDateNumber())){
            if("N_DAY".equals(caseQueueAddRequest.getEmptyType().toString())){
                this.setEmptyDate(caseQueueAddRequest,ruleCode);
            }
        }
        if(caseQueueAddRequest.getRuleCategory() !=RuleCategory.OUTER){
            ruleCode.setOutSourceWay(null);
            switch (caseQueueAddRequest.getLockEndDate()){
                case N_DAY:
                    ruleCode.setExpireDay(caseQueueAddRequest.getExpireDay());
                    break;
                case DAY_OF_MONTH:
                    ruleCode.setExpireMonth(caseQueueAddRequest.getExpireMonth());
                    ruleCode.setExpireDay(caseQueueAddRequest.getExpireDay());
                    break;
                case OVERDUE_DAYS:
                    ruleCode.setExpireDay(caseQueueAddRequest.getExpireDay());
                    break;
                default:
                    break;
            }
        }
        if (Objects.equals(caseQueueAddRequest.getRuleCategory(), RuleCategory.OUTER)){
            ruleCode.setOutSourceWay(caseQueueAddRequest.getOutSourceWay());
            if (StringUtils.isBlank(caseQueueAddRequest.getHandLevel())) {
                ruleCode.setHandLevel(null);
            }
            // 自动委外特殊处理
            if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
                if (Objects.isNull(caseQueueAddRequest.getDeptId())) {
                    throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NULL_CODE,
                            ErrorResponseConstant.DEPARTMENT_IS_NULL_MSG);
                }
                ruleCode.setOutCompanyId(caseQueueAddRequest.getOutCompanyId());
                ruleCode.setHandLevel(caseQueueAddRequest.getHandLevel());
                ruleCode.setExpireDay(caseQueueAddRequest.getExpireDay());
                ruleCode.setExpireMonth(caseQueueAddRequest.getExpireMonth());
                ruleCode.setDeptId(caseQueueAddRequest.getDeptId());
            }
        }
        ruleCode.setDistributionMode(caseQueueAddRequest.getDistributionMode());
        ruleCode.setInjectionType(caseQueueAddRequest.getInjectionType());
        ruleCode.setRuleCategory(caseQueueAddRequest.getRuleCategory());
        ruleCode.setLockEndDate(caseQueueAddRequest.getLockEndDate());
        ruleCode.setAiSupplierCode(caseQueueAddRequest.getAiSupplierCode());
        ruleCode.setAiTransferManualLimit(caseQueueAddRequest.getAiTransferManualLimit());
        ruleCode.setUpdatedAt(new Date());
        ruleCode.setUpdatedId(userModel.getUserId());
        ruleCode.setUpdatedRealName(userModel.getRealName());
        if (StringUtils.isNotBlank(caseQueueAddRequest.getRuleRemark())){
            ruleCode.setRuleRemark(caseQueueAddRequest.getRuleRemark());
        }
        ruleCodeRepository.saveAndFlush(ruleCode);
        this.createRuleCodeHistory(userModel, caseQueueAddRequest, Operation.UPDATE);

        // 处理算法配置
        this.saveRuleCodeAlgorithm(caseQueueAddRequest, userModel);
    }

    /**
     * 批量更新规则码
     *
     * @param ruleCodeBatchUpdateRequest req
     * @param userModel                  userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateRuleCode(RuleCodeBatchUpdateRequest ruleCodeBatchUpdateRequest, UserModel userModel) {
        List<Long> ids = ruleCodeBatchUpdateRequest.getIds();
        if (CollectionUtils.isEmpty(ids)) {
            log.info("id is empty");
            return;
        }
        ids.forEach(id -> this.updateRuleCode(id, ruleCodeBatchUpdateRequest, userModel));
    }

    /**
     * 更新规则码
     *
     * @param id                         id
     * @param ruleCodeBatchUpdateRequest req
     * @param userModel                  userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRuleCode(Long id, RuleCodeBatchUpdateRequest ruleCodeBatchUpdateRequest, UserModel userModel) {
        RuleCode ruleCode = ruleCodeRepository.findById(id)
                .orElseThrow(() -> new CjjServerException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG));
        DistributionMode distributionMode = ruleCode.getDistributionMode();
        CaseQueueAddRequest caseQueueAddRequest = new CaseQueueAddRequest();
        caseQueueAddRequest.setRuleName(ruleCode.getRuleName());
        BeanUtils.copyProperties(ruleCodeBatchUpdateRequest, caseQueueAddRequest);
        ruleCodeBatchUpdateRequest.setAlgorithmFlag(ruleCodeBatchUpdateRequest.getAlgorithmFlag());
        ruleCodeBatchUpdateRequest.setAlgorithm(ruleCodeBatchUpdateRequest.getAlgorithm());
        Optional<CaseQueueAddRequest> caseQueueAddRequestOptional = Optional.of(caseQueueAddRequest);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getRuleCategory).ifPresent(ruleCode::setRuleCategory);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getRuleName).ifPresent(ruleCode::setRuleName);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getStatus).ifPresent(ruleCode::setStatus);
        if(StringUtils.isNotBlank(caseQueueAddRequest.getCodeDistributeType())){
            ruleCode.setCodeDistributeType(caseQueueAddRequest.getCodeDistributeType());
        }
        ruleCode.setCodeDistributeParam(caseQueueAddRequest.getCodeDistributeParam());
        // 催收资源清空方式
        if (CommonFlag.YES.name().equals(ruleCodeBatchUpdateRequest.getClearEmptyData())) {
            ruleCode.setEmptyType(null);
            ruleCode.setEmptyTheDate(null);
            ruleCode.setDateNumber(null);
            ruleCode.setMiddleMonthClear(null);
        } else {
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getEmptyType).ifPresent(ruleCode::setEmptyType);
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getEmptyTheDate).ifPresent(ruleCode::setEmptyTheDate);
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getDateNumber).ifPresent(ruleCode::setDateNumber);
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getMiddleMonthClear).ifPresent(ruleCode::setMiddleMonthClear);
            // 催收资源清空方式 为 自然月固定N号 重新计算清空日期
            Integer dateNumber = caseQueueAddRequest.getDateNumber();
            boolean isNeedCalculateEmptyDate = ObjectUtil.isNotEmpty(dateNumber)
                    && EmptyType.N_DAY.equals(caseQueueAddRequest.getEmptyType());
            if (isNeedCalculateEmptyDate) {
                ruleCode.setEmptyTheDate(this.calculateEmptyTheDate(dateNumber));
            }
        }
        if (RuleCategory.OUTER.equals(caseQueueAddRequest.getRuleCategory())) {
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getOutSourceWay).ifPresent(ruleCode::setOutSourceWay);
            if (StringUtils.isBlank(caseQueueAddRequest.getHandLevel())) {
                ruleCode.setHandLevel(null);
            }
            // 自动委外特殊处理
            if (OutSourceWay.AUTOMATIC.equals(caseQueueAddRequest.getOutSourceWay())) {
                if (Objects.isNull(caseQueueAddRequest.getDeptId())) {
                    throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NULL_CODE,
                            ErrorResponseConstant.DEPARTMENT_IS_NULL_MSG);
                }
                caseQueueAddRequestOptional.map(CaseQueueAddRequest::getOutCompanyId).ifPresent(ruleCode::setOutCompanyId);
                caseQueueAddRequestOptional.map(CaseQueueAddRequest::getHandLevel).ifPresent(ruleCode::setHandLevel);
                caseQueueAddRequestOptional.map(CaseQueueAddRequest::getExpireDay).ifPresent(ruleCode::setExpireDay);
                caseQueueAddRequestOptional.map(CaseQueueAddRequest::getExpireMonth).ifPresent(ruleCode::setExpireMonth);
                caseQueueAddRequestOptional.map(CaseQueueAddRequest::getDeptId).ifPresent(ruleCode::setDeptId);
            }
        } else {
            ruleCode.setOutSourceWay(null);
            caseQueueAddRequestOptional.map(CaseQueueAddRequest::getLockEndDate).ifPresent(lockEndDate -> {
                switch (caseQueueAddRequest.getLockEndDate()) {
                    case N_DAY:
                    case OVERDUE_DAYS:
                        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getExpireDay).ifPresent(ruleCode::setExpireDay);
                        break;
                    case DAY_OF_MONTH:
                        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getExpireDay).ifPresent(ruleCode::setExpireDay);
                        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getExpireMonth).ifPresent(ruleCode::setExpireMonth);
                        break;
                    default:
                        break;
                }
            });
        }
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getDistributionMode).ifPresent(ruleCode::setDistributionMode);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getInjectionType).ifPresent(ruleCode::setInjectionType);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getLockEndDate).ifPresent(ruleCode::setLockEndDate);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getPtpRetainedDays).ifPresent(ruleCode::setPtpRetainedDays);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getAiTransferManualLimit).ifPresent(ruleCode::setAiTransferManualLimit);
        caseQueueAddRequestOptional.map(CaseQueueAddRequest::getAiSupplierCode).ifPresent(ruleCode::setAiSupplierCode);
        if (StringUtils.isNotBlank(caseQueueAddRequest.getRuleRemark())) {
            ruleCode.setRuleRemark(caseQueueAddRequest.getRuleRemark());
        }
        ruleCode.setUpdatedAt(new Date());
        ruleCode.setUpdatedId(userModel.getUserId());
        ruleCode.setUpdatedRealName(userModel.getRealName());
        ruleCodeRepository.saveAndFlush(ruleCode);
        this.createRuleCodeHistory(userModel, caseQueueAddRequest, Operation.UPDATE);
        caseQueueAddRequest.setRuleCode(ruleCode.getRuleCode());
        // 处理算法配置
        if (Objects.isNull(caseQueueAddRequest.getDistributionMode())
                || Objects.equals(caseQueueAddRequest.getDistributionMode(), distributionMode)) {
            caseQueueAddRequest.setBatchUpdate(true);
        }
        this.saveRuleCodeAlgorithm(caseQueueAddRequest, userModel);
    }

    /**
     * @Description 查询所有可用的日期策略
     * @Date 2020/11/24 9:48
     **/
    public List<DateStrategy> queryAllDateStrategy() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QDateStrategy.dateStrategy.state.eq(CommonState.ENABLED));
        return Lists.newArrayList(dateStrategyRepository.findAll(booleanBuilder));
    }

    /**
     * @Description 查询所有的日期策略
     * @Date 2020/11/24 9:48
     **/
    public List<DateStrategy> queryAllDateStrategy1() {
        return Lists.newArrayList(dateStrategyRepository.findAll());
    }

    /**
     * @Description 查询队列下的账户
     * @Date 2020/11/27 9:16
     **/
    public Page<QueueCasesResponse> getAllQueueCases(Pageable pageable, QueueCasesRequest queueCasesRequest, UserModel userModel) {
        BooleanBuilder builder = queueCasesRequest.generateQueryBuilder();
        builder.and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        Page<CaseInfo> search = caseInfoRepository.findAll(builder, pageable);
        return search.map(caseInfoSearch -> {
            QueueCasesResponse queueCasesResponse = new QueueCasesResponse();
            modelMapper.map(caseInfoSearch, queueCasesResponse);
            return queueCasesResponse;
        });

    }

    /**
     * @Description 经办设置
     * @Date 2020/11/27 13:05
     **/
    @Transactional
    public void handlerSetting(HandlerSettingRequest handlerSettingRequest, UserModel userModel) {
        RuleCode ruleCode = ruleCodeRepository.findById(handlerSettingRequest.getRuleId())
                .orElseThrow(() -> new CjjServerException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG));
        Set<Handle> handleSet = new HashSet<>();
        if (!ruleCode.getHandleSet().isEmpty()) {
            handleRepository.deleteInBatch(ruleCode.getHandleSet());
        }
        handlerSettingRequest.getHandleSet().forEach(model -> {
            Handle handle = new Handle();
            handle.setUserId(model.getUserId());
            handle.setRuleId(model.getRuleId());
            handle.setCreatedAt(new Date());
            handle.setUpdatedAt(new Date());
            handle.setCreatedId(userModel.getUserId());
            handle.setCreatedRealName(userModel.getRealName());
            handleSet.add(handle);
        });
        ruleCode.setHandleSet(handleSet);
        ruleCodeRepository.save(ruleCode);
    }

    /**
     * @Description 查询审批业务信息
     * @Date 2020/11/27 13:43
     **/
    public CaseQueueMessageResponse getQueueBusinessMessage(Long id) {
        RuleCode ruleCode = ruleCodeRepository.findById(id)
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG));
        CaseQueueMessageResponse queueMessageResponse = new CaseQueueMessageResponse();
        BeanUtils.copyProperties(ruleCode, queueMessageResponse);
        ArrayList<QueueSignHistory> queueSignHistories = Lists.newArrayList(queueSignHistoryRepository.findAll(QQueueSignHistory.queueSignHistory.queueId.eq(ruleCode.getId())));
        queueMessageResponse.setSignHistoryList(queueSignHistories);
        return queueMessageResponse;
    }


    /**
     * @Description 根据applyID查询审批业务信息
     * @Date 2020/11/27 13:43
     **/
    public CaseQueueMessageResponse getBusinessMessage(Long applyId) {
        RuleCodeModifyLog ruleCodeModifyLog = queueModifyLogRepository.getOne(applyId);
        CaseQueueMessageResponse queueMessageResponse = new CaseQueueMessageResponse();
        BeanUtils.copyProperties(ruleCodeModifyLog.getRuleCodeHistory(), queueMessageResponse);
        ArrayList<QueueSignHistory> queueSignHistories = Lists.newArrayList(queueSignHistoryRepository.findAll(QQueueSignHistory.queueSignHistory.queueId.eq(ruleCodeModifyLog.getRuleId())));
        queueMessageResponse.setSignHistoryList(queueSignHistories);
        return queueMessageResponse;
    }

    /**
     * @Description 查询该规则码设置的经办人
     * @Date 2020/11/27 17:51
     **/
    public List<User> viewHandlerMessage(Long ruleId) {
        RuleCode ruleCode = ruleCodeRepository.findById(ruleId)
                .orElseThrow(() -> new CjjServerException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG));
        Set<Handle> handleSet = ruleCode.getHandleSet();
        List<Long> ids = handleSet.stream().map(Handle::getUserId).collect(Collectors.toList());
        QUser user = QUser.user;
        return IterableUtils.toList(userRepository.findAll(new BooleanBuilder().and(user.id.in(ids)).and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB))));
    }

    /**
     * @Description 查询该规则码设置的经办人
     * @Date 2020/11/27 17:51
     **/
    public Page<HandleResponse> manualHandlerMessage(Long ruleId,Pageable pageable,UserModel userModel,String collectionType,String sourceType) {
        RuleCode ruleCode = ruleCodeRepository.findById(ruleId)
                .orElseThrow(() -> new CjjServerException(ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.RULE_CODE_IS_NOT_EXISTS_MSG));
        Set<Handle> handleSet = ruleCode.getHandleSet();
        List<Long> ids = handleSet.stream().map(Handle::getUserId).collect(Collectors.toList());
        QUser qUser = QUser.user;
        BooleanBuilder builder = new BooleanBuilder().and(qUser.caseSwitch.eq(SwitchState.OPEN)).
                and(qUser.id.in(ids).and(qUser.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
        if("TEAM".equals(sourceType)){
            builder.and(qUser.department.id.in(userModel.getDataAuthDeptIds()));
        }
        if(!StringUtils.equals(collectionType, CollectionTypeEnum.ALL.name())){
            builder.and(qUser.department.deptType.eq(DepartmentType.valueOf(collectionType)));
        }
        Page<User> users = userRepository.findAll(builder, pageable);
        // 根据操作人的tenant_code查询对应角色
        List<PlcRoleTenant> roleDataAuthList = plcRoleDataAuthRepository.findByTenantCode(userModel.getSelectTenantCode());
        List<User> content = users.getContent().stream().filter(user -> {
            if (CollectionUtils.isEmpty(roleDataAuthList)) {
                return false;
            }
            List<Long> userRoleIdList = user.getRoles().stream().map(Role::getId).collect(Collectors.toList());
            for (PlcRoleTenant authRole : roleDataAuthList) {
                if (userRoleIdList.contains(authRole.getRoleId())) {
                    return true;
                }
            }
            return false;
        }).collect(Collectors.toList());
        List<HandleResponse> handleResponses = content.stream().map(this::copyUserToModel).collect(Collectors.toList());
        return new PageImpl<>(handleResponses, users.getPageable(), users.getTotalElements());
    }

    /**
     * user 复制到 userModel
     *
     * @param user
     * @return
     */
    public HandleResponse copyUserToModel(User user) {
       HandleResponse handleResponse = new HandleResponse();
        MyBeanUtils.copyProperties(user, handleResponse);
        handleResponse.setUserId(user.getId());
        handleResponse.setCaseSwitch(user.getCaseSwitch());
        handleResponse.setEmployeeNumber(user.getEmployeeNumber());
        handleResponse.setRealName(user.getRealName());
        handleResponse.setUserStatus(user.getUserStatus());
        handleResponse.setIsAdmin(user.getIsAdmin());
        handleResponse.setDeptName(user.getDepartment().getDeptName());
        handleResponse.setProportion(user.getProportion());
        return handleResponse;
    }

    /**
     * @Description 查修修改历史
     * @Date 2020/12/3 10:30
     **/
    public List<RuleCodeModifyLog> getAllQueueModifyLogs(Long queueId) {
        return IterableUtils.toList(queueModifyLogRepository.findAll(QRuleCodeModifyLog.ruleCodeModifyLog.ruleId.eq(queueId),new Sort(Sort.Direction.DESC, "createTime")));
    }


    /**
     * 队列审批记录查询
     * @param applyId
     * @param userModel
     * @return
     */
    public List<CaseApplyHistoryResponse> applyRecord(Long applyId, UserModel userModel,ApplyCategory applyCategory) {
        return caseApplyRecordService.recordHistory(applyId, userModel,applyCategory);
    }

    /**
     * 队列案件转派下一步
     *
     * @param request
     * @param userModel
     * @return
     */
    public List<CaseTransferModel> telTransferCaseNext(QueueTransferCaseRequest request, UserModel userModel) {
        if (request.getIsFullData() && Objects.nonNull(request.getQueueCasesRequest())) {//全选转派按照搜索条件转派
            BooleanBuilder builder = request.getQueueCasesRequest().generateQueryBuilder();
            Iterable<CaseInfo> all1 = caseInfoRepository.findAll(builder);
            List<Long> caseIds = IterableUtils.toList(all1).stream().map(CaseInfo::getId).collect(Collectors.toList());
            request.setCaseIds(caseIds);
        }
        if (!request.getCaseIds().isEmpty()) {
            return telCaseTransferService.distribute(request, userModel, true, false);
        }
        return null;
    }

    /**
     * 队列案件转派确定
     *
     * @param request
     * @param userModel
     * @return
     */
    public void telTransferCaseConfirm(QueueTransferCaseRequest request, UserModel userModel) {
        if (request.getIsFullData() && Objects.nonNull(request.getQueueCasesRequest())) {//全选转派按照搜索条件转派
            BooleanBuilder builder = request.getQueueCasesRequest().generateQueryBuilder();
            Iterable<CaseInfo> all1 = caseInfoRepository.findAll(builder);
            List<Long> caseIds = IterableUtils.toList(all1).stream().map(CaseInfo::getId).collect(Collectors.toList());
            request.setCaseIds(caseIds);
        }
        if (!request.getCaseIds().isEmpty()) {
            telCaseTransferService.distribute(request, userModel, false, false);
        }
    }

    /**
     * 根据队列id查看队列经办设置注记历史
     *
     * @param id
     */
    public Page<HandleRemark> getHandleRemarksByQueueId(Long id, Pageable pageable) {
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdDate"));
        return handleRemarkRepository.findAll(QHandleRemark.handleRemark.caseQueueId.eq(id), pageable);
    }

    public List<QueueSignHistory> getQueueSignHis(Long queueId){
        return  Lists.newArrayList(queueSignHistoryRepository.findAll(QQueueSignHistory.queueSignHistory.queueId.eq(queueId)));
    }

    public ResponseEntity checkResource(MultipartFile multipartFile, String type) throws IOException {
        String filename = multipartFile.getOriginalFilename();
        if (filename.endsWith(FileType.csv.name())) {
            try {
                InputStream inputStream = multipartFile.getInputStream();
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "GBK");
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String line;
                String readLine = bufferedReader.readLine();
                log.debug("readLine:{}", readLine);
                while (!StringUtils.isEmpty(line = bufferedReader.readLine())){
                    String[] row = line.split(",");
                    boolean ruleCodeExists = ruleCodeRepository.exists(QRuleCode.ruleCode1.ruleCode.eq(row[0]).
                            and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)));
                    if(!ruleCodeExists){
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, row[0] + "规则码不存在或已停用！");
                    }
                    boolean userExists = userRepository.exists(user.userName.eq(row[1]).
                            and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
                    if(!userExists){
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, row[1] + "用户不存在或已离职！");
                    }
                }
                bufferedReader.close();
            } catch (Exception e) {
                log.error("校验失败", e);
                if (e instanceof CjjClientException) {
                    throw e;
                }
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "校验失败！");
            }
        }else if(filename.endsWith(FileType.xls.name()) || filename.endsWith(FileType.xlsx.name())){
            Workbook workbook = null;
            try {
                if (filename.endsWith(FileType.xls.name())) {
                    workbook = new HSSFWorkbook(multipartFile.getInputStream());
                } else {
                    workbook = new XSSFWorkbook(multipartFile.getInputStream());
                }
            } catch (Exception e) {
                log.error("校验失败", e);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "校验失败！");
            }
            Sheet sheet = workbook.getSheet("Sheet1");
            int rowNum = sheet.getLastRowNum();
            for (int i = 1; i < rowNum + 1; i++) {
                Row row = sheet.getRow(i);
                String ruleCode = ExcelUtils.getCellStringVal(row.getCell(0));
                boolean ruleCodeExists = ruleCodeRepository.exists(QRuleCode.ruleCode1.ruleCode.eq(ruleCode).
                        and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)));
                if(!ruleCodeExists){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ruleCode + "规则码不存在或已停用！");
                }
                String userName = ExcelUtils.getCellStringVal(row.getCell(1));
                boolean userExists = userRepository.exists(user.userName.eq(userName).
                        and(user.userStatus.eq(ProfessionalStatus.ONTHEJOB)));
                if(!userExists){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, userName + "用户不存在或已离职！");
                }
            }
        }else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "上传文件格式错误！请重新上传！");
        }
        return ResponseEntity.ok().body(null);
    }


    public ResponseEntity importResource(MultipartFile multipartFile, String type, UserModel userModel) {
        Date date = new Date();
        List<Handle> handleList = new LinkedList<>();
        String filename = multipartFile.getOriginalFilename();
        if (filename.endsWith(FileType.csv.name())) {
            try {
                InputStream inputStream = multipartFile.getInputStream();
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "GBK");
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String line;
                String readLine = bufferedReader.readLine();
                log.debug("readLine:{}", readLine);
                while (!StringUtils.isEmpty(line = bufferedReader.readLine())){
                    String[] row = line.split(",");
                    execute(type, userModel, row[0], row[1], handleList, date);
                }
                bufferedReader.close();
            } catch (Exception e) {
                log.error("导入失败", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("导入失败！");
            }
        }else if(filename.endsWith(FileType.xls.name())||filename.endsWith(FileType.xlsx.name())){
            Workbook workbook = null;
            try {
                if (filename.endsWith(FileType.xls.name())) {
                    workbook = new HSSFWorkbook(multipartFile.getInputStream());
                } else {
                    workbook = new XSSFWorkbook(multipartFile.getInputStream());
                }
            } catch (Exception e) {
                log.error("导入失败", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("导入失败！");
            }
            Sheet sheet = workbook.getSheet("Sheet1");
            int rowNum = sheet.getLastRowNum();
            for (int i = 1; i < rowNum + 1; i++) {
                Row row = sheet.getRow(i);
                String code = ExcelUtils.getCellStringVal(row.getCell(0));
                String name = ExcelUtils.getCellStringVal(row.getCell(1));
                execute(type, userModel, code, name, handleList, date);
            }
            if (!handleList.isEmpty()) {
                handleList.forEach(e ->{
                    handleRepository.save(e);
                });
            }
        }else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("上传文件格式错误！请重新上传！");
        }
        return ResponseEntity.ok().body(null);
    }


    private void execute(String type, UserModel userModel, String code, String name, List handleList, Date date){
        Handle handle = new Handle();
        handle.setCreatedId(userModel.getUserId());
        handle.setCreatedAt(date);
        handle.setCreatedRealName(userModel.getUserName());
        handle.setUpdatedId(userModel.getUserId());
        handle.setUpdatedAt(date);
        handle.setUpdatedRealName(userModel.getUserName());

        Optional<RuleCode> ruleCode = ruleCodeRepository.findOne(QRuleCode.ruleCode1.ruleCode.eq(code));
        Optional<User> user = userRepository.findOne(QUser.user.userName.eq(name));
        RuleCode ruleCode1 = ruleCode.get();
        User user1 = user.get();
        if (UploadType.addition.name().equals(type)) {
            Optional<Handle> handle1 = handleRepository.findOne(QHandle.handle.ruleId.eq(ruleCode1.getId()).
                    and(QHandle.handle.userId.eq(user1.getId())));
            if (!handle1.isPresent()){
                handle.setRuleId(ruleCode1.getId());
                handle.setUserId(user1.getId());
                handleRepository.save(handle);
                //记录历史
                HandleHistory handleHistory = new HandleHistory();
                BeanUtils.copyProperties(handle, handleHistory);
                handleHistory.setCreatedAt(date);
                handleHistory.setCreatedRealName(userModel.getRealName());
                handleHistory.setCreatedBy(userModel.getUserId());
                handleHistory.setUpdatedAt(date);
                handleHistory.setUpdatedRealName(userModel.getRealName());
                handleHistory.setUpdatedBy(userModel.getUserId());
                handleHistory.setType(UploadType.addition);
                handleHistory.setDelFlag(0);
                handleHistoryRepository.save(handleHistory);
            }
        }
        if (UploadType.delete.name().equals(type)) {
            Iterable<Handle> one = handleRepository.findAll(QHandle.handle.ruleId.eq(ruleCode.get().getId()).
                    and(QHandle.handle.userId.eq(user.get().getId())));
            handleRepository.deleteInBatch(one);
            one.forEach(a ->{
                //记录历史
                HandleHistory handleHistory = new HandleHistory();
                BeanUtils.copyProperties(a, handleHistory);
                handleHistory.setCreatedAt(date);
                handleHistory.setCreatedRealName(userModel.getRealName());
                handleHistory.setCreatedBy(userModel.getUserId());
                handleHistory.setUpdatedAt(date);
                handleHistory.setUpdatedRealName(userModel.getRealName());
                handleHistory.setUpdatedBy(userModel.getUserId());
                handleHistory.setDelFlag(0);
                handleHistory.setType(UploadType.findType(type));
                handleHistoryRepository.save(handleHistory);
            });
        }
        if (UploadType.cover.name().equals(type)) {
            Iterable<Handle> all = handleRepository.findAll(QHandle.handle.ruleId.eq(ruleCode.get().getId()));
            if(!IterUtil.isEmpty(all)){
                handleRepository.deleteInBatch(all);
                all.forEach(a ->{
                    //记录历史
                    HandleHistory handleHistory = new HandleHistory();
                    BeanUtils.copyProperties(a, handleHistory);
                    handleHistory.setCreatedAt(date);
                    handleHistory.setCreatedRealName(userModel.getRealName());
                    handleHistory.setCreatedBy(userModel.getUserId());
                    handleHistory.setUpdatedAt(date);
                    handleHistory.setUpdatedRealName(userModel.getRealName());
                    handleHistory.setUpdatedBy(userModel.getUserId());
                    handleHistory.setDelFlag(0);
                    handleHistory.setType(UploadType.findType(type));
                    handleHistoryRepository.save(handleHistory);
                });
            }
            handle.setRuleId(ruleCode1.getId());
            handle.setUserId(user1.getId());
            handleList.add(handle);
        }
    }

    public RuleCode queryByCode(String code){
        return ruleCodeRepository.findFirstByRuleCode(code);
    }

    private void genOutAlgorithm(List<RuleCodeResponse> ruleCodeResponseList) {
        if (CollectionUtils.isEmpty(ruleCodeResponseList)) {
            return;
        }
        List<String> ruleCodeList = ruleCodeResponseList.stream().map(RuleCodeResponse::getRuleCode).collect(Collectors.toList());
        BooleanBuilder algorithmBuilder = new BooleanBuilder();
        algorithmBuilder.and(QRuleCodeAlgorithm.ruleCodeAlgorithm.ruleCode.in(ruleCodeList));
        Iterable<RuleCodeAlgorithm> algorithmIterable = ruleCodeAlgorithmRepository.findAll(algorithmBuilder);
        if (!algorithmIterable.iterator().hasNext()) {
            return;
        }
        // 查出算法
        Map<String, List<RuleCodeAlgorithm>> algorithmMap = IterableUtils.toList(algorithmIterable).stream()
                .collect(Collectors.groupingBy(RuleCodeAlgorithm::getRuleCode));
        // 查出rule_code为自动委外的关联委外公司
        List<String> autoMaticRuleCodeList = ruleCodeResponseList.stream()
                .filter(r -> Objects.equals(r.getOutSourceWay(), OutSourceWay.AUTOMATIC))
                .map(RuleCodeResponse::getRuleCode).collect(Collectors.toList());
        BooleanBuilder outCompanyBuilder = new BooleanBuilder();
        outCompanyBuilder.and(QOutCompanyDistributeConfig.outCompanyDistributeConfig.ruleCode.in(autoMaticRuleCodeList));
        Iterable<OutCompanyDistributeConfig> outCompanyIterable = outCompanyDistributeConfigRepository.findAll(outCompanyBuilder);
        List<OutCompanyDistributeConfig> configList = IterableUtils.toList(outCompanyIterable);
        List<Long> companyIdList =  new ArrayList<>();
        List<Long> deptIdList =  new ArrayList<>();
        Map<String, List<OutCompanyDistributeConfig>> companyConfigMap = configList.stream().peek(config -> {
                    companyIdList.add(config.getCompanyId());
                    deptIdList.add(config.getDeptId());
                })
                .collect(Collectors.groupingBy(OutCompanyDistributeConfig::getRuleCode));
        // 查出公司list
        Map<Long, List<OutSourceCompany>> companyMap = outSourceCompanyService.queryByIdList(companyIdList).stream().collect(Collectors.groupingBy(OutSourceCompany::getId));
        // 查出机构list
        Map<Long, List<Department>> deptMap = departmentService.queryDepartmentByIdList(deptIdList).stream().collect(Collectors.groupingBy(Department::getId));
        // 组装算法与公司配置
        ruleCodeResponseList.forEach(response -> {
            List<RuleCodeAlgorithm> algorithmList = algorithmMap.get(response.getRuleCode());
            if (CollectionUtils.isNotEmpty(algorithmList)) {
                RuleCodeAlgorithm ruleCodeAlgorithm = algorithmList.get(0);
                response.setAlgorithmFlag(Boolean.TRUE);
                RuleCodeAlgorithmDTO algorithmResponse = new RuleCodeAlgorithmDTO();
                algorithmResponse.setId(ruleCodeAlgorithm.getId());
                algorithmResponse.setAvoidType(ruleCodeAlgorithm.getAvoidType());
                algorithmResponse.setAmountType(ruleCodeAlgorithm.getAmountType());
                algorithmResponse.setResourceType(ruleCodeAlgorithm.getResourceType());
                algorithmResponse.setGapLimit(ruleCodeAlgorithm.getGapLimit());
                algorithmResponse.setBalanceFactor(ruleCodeAlgorithm.getBalanceFactor());
                List<OutCompanyDistributeConfig> companyConfigList = companyConfigMap.get(response.getRuleCode());
                if (CollectionUtils.isNotEmpty(companyConfigList)) {
                    List<RuleCodeAlgorithmDTO.Company> companyList = companyConfigList.stream().sorted(Comparator.comparing(OutCompanyDistributeConfig::getSort)).map(config -> {
                        RuleCodeAlgorithmDTO.Company company = new RuleCodeAlgorithmDTO.Company();
                        company.setCompanyId(config.getCompanyId());
                        List<OutSourceCompany> companies = companyMap.get(config.getCompanyId());
                        if (CollectionUtils.isNotEmpty(companies)) {
                            company.setCompanyName(companies.get(0).getCompanyName());
                            company.setCompanyCode(companies.get(0).getCompanyCode());
                        }
                        List<Department> deptList = deptMap.get(config.getDeptId());
                        if (CollectionUtils.isNotEmpty(deptList)) {
                            company.setDeptName(deptList.get(0).getDeptName());
                        }
                        company.setDeptId(config.getDeptId());
                        company.setPercentValue(new BigDecimal(config.getDistributeScore()).divide(new BigDecimal("10"), 1, RoundingMode.HALF_UP));
                        return company;
                    }).collect(Collectors.toList());
                    algorithmResponse.setCompanyList(companyList);
                }
                response.setAlgorithm(algorithmResponse);
            }
        });
    }

    /**
     * 保存规则码算法配置
     */
    private void saveRuleCodeAlgorithm(CaseQueueAddRequest caseQueueAddRequest, UserModel userModel) {
        // 先查询
        BooleanBuilder algorithmBuilder = new BooleanBuilder();
        algorithmBuilder.and(QRuleCodeAlgorithm.ruleCodeAlgorithm.ruleCode.eq(caseQueueAddRequest.getRuleCode()));
        Iterable<RuleCodeAlgorithm> algorithmIterable = ruleCodeAlgorithmRepository.findAll(algorithmBuilder);
        if (!Objects.equals(caseQueueAddRequest.getAlgorithmFlag(), Boolean.TRUE)) {
            if (!caseQueueAddRequest.getBatchUpdate()) {
                ruleCodeAlgorithmRepository.deleteAll(algorithmIterable);
            }
            return;
        }
        // 目前仅支持电催、预测外呼+自动委外 + 调解
        if (Constants.RULECATEGORY_ALGORITHM_LIST.contains(caseQueueAddRequest.getRuleCategory())) {
                // do Nothing
        } else {
            if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
                // do Nothing
            } else {
                return;
            }
        }
        RuleCodeAlgorithmDTO algorithmDTO = caseQueueAddRequest.getAlgorithm();
        Date now = new Date();
        // 更新
        if (algorithmIterable.iterator().hasNext()) {
            RuleCodeAlgorithm ruleCodeAlgorithm = algorithmIterable.iterator().next();
            ruleCodeAlgorithm.setAvoidType(StringUtils.isBlank(algorithmDTO.getAvoidType()) ?
                    AlgorithmAvoidTypeEnum.NOT.getType() : AlgorithmAvoidTypeEnum.findByType(algorithmDTO.getAvoidType()).getType());
            ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.findByType(algorithmDTO.getAmountType()).getType());
            if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
                ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.findByType(algorithmDTO.getResourceType()).getType());
            } else if (Constants.RULECATEGORY_ALGORITHM_LIST.contains(caseQueueAddRequest.getRuleCategory())) {
                ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.HANDLE.getType());
            } else {
                return;
            }
            ruleCodeAlgorithm.setHandLevel(StringUtils.isBlank(caseQueueAddRequest.getHandLevel())? "NOT" : caseQueueAddRequest.getHandLevel());
            ruleCodeAlgorithm.setGapLimit(algorithmDTO.getGapLimit());
            ruleCodeAlgorithm.setBalanceFactor(algorithmDTO.getBalanceFactor());
            ruleCodeAlgorithm.setCreator(userModel.getUserId());
            ruleCodeAlgorithm.setUpdatedAt(now);
            ruleCodeAlgorithmRepository.save(ruleCodeAlgorithm);
        }
        // 新插入
        else {
            RuleCodeAlgorithm ruleCodeAlgorithm = new RuleCodeAlgorithm();
            ruleCodeAlgorithm.setRuleCode(caseQueueAddRequest.getRuleCode());
            ruleCodeAlgorithm.setAvoidType(StringUtils.isBlank(algorithmDTO.getAvoidType()) ?
                    AlgorithmAvoidTypeEnum.NOT.getType() : AlgorithmAvoidTypeEnum.findByType(algorithmDTO.getAvoidType()).getType());
            ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.findByType(algorithmDTO.getAmountType()).getType());
            if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
                ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.findByType(algorithmDTO.getResourceType()).getType());
            } else if (Constants.RULECATEGORY_ALGORITHM_LIST.contains(caseQueueAddRequest.getRuleCategory())) {
                ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.HANDLE.getType());
            } else {
                return;
            }
            ruleCodeAlgorithm.setHandLevel(StringUtils.isBlank(caseQueueAddRequest.getHandLevel())? "NOT" : caseQueueAddRequest.getHandLevel());
            ruleCodeAlgorithm.setGapLimit(algorithmDTO.getGapLimit());
            ruleCodeAlgorithm.setBalanceFactor(algorithmDTO.getBalanceFactor());
            ruleCodeAlgorithm.setCreator(userModel.getUserId());
            ruleCodeAlgorithm.setCreatedAt(now);
            ruleCodeAlgorithm.setUpdatedAt(now);
            ruleCodeAlgorithmRepository.save(ruleCodeAlgorithm);
        }
        // 委外公司配置
        if (Objects.equals(caseQueueAddRequest.getOutSourceWay(), OutSourceWay.AUTOMATIC)) {
            // 先删除
            BooleanBuilder companyConfigBuilder = new BooleanBuilder();
            companyConfigBuilder.and(QOutCompanyDistributeConfig.outCompanyDistributeConfig.ruleCode.eq(caseQueueAddRequest.getRuleCode()));
            Iterable<OutCompanyDistributeConfig> iterable = outCompanyDistributeConfigRepository.findAll(companyConfigBuilder);
            if (iterable.iterator().hasNext()) {
                outCompanyDistributeConfigRepository.deleteAll(iterable);
            }
            // 写入最新配置
            List<RuleCodeAlgorithmDTO.Company> companyList = algorithmDTO.getCompanyList();
            if (Objects.equals(algorithmDTO.getResourceType(), AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType())) {
                BigDecimal totalPercent = companyList.stream().map(RuleCodeAlgorithmDTO.Company::getPercentValue).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (totalPercent.compareTo(new BigDecimal("100")) != 0) {
                    throw new CjjClientException(402, "委外公司权重之和必须为100%");
                }
            }
            int sort = 1;
            List<OutCompanyDistributeConfig> configList = new ArrayList<>();
            for (RuleCodeAlgorithmDTO.Company company : companyList) {
                OutCompanyDistributeConfig config = new OutCompanyDistributeConfig();
                config.setRuleCode(caseQueueAddRequest.getRuleCode());
                config.setCompanyId(company.getCompanyId());
                config.setDeptId(company.getDeptId());
                config.setSort(sort);
                config.setDistributeScore(company.getPercentValue().multiply(new BigDecimal("10")).intValue());
                config.setCreator(userModel.getUserId());
                config.setCreatedAt(now);
                config.setUpdatedAt(now);
                sort++;
                configList.add(config);
            }
            outCompanyDistributeConfigRepository.saveAll(configList);
        }

    }

    public RuleCodeAlgorithm queryAlgorithmByRuleCode(String ruleCode) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QRuleCodeAlgorithm.ruleCodeAlgorithm.ruleCode.eq(ruleCode));
        Optional<RuleCodeAlgorithm> optional = ruleCodeAlgorithmRepository.findOne(booleanBuilder);
        return optional.orElse(null);
    }

    public List<RuleCodeDeptPercentResponse> calculatePercent(DepartmentIdListRequest request) {
        BigDecimal totalProportion = BigDecimal.ZERO;
        List<RuleCodeDeptPercentResponse> result = new ArrayList<>();
        for (Long deptId : request.getDeptIdList()) {
            Optional<Department> optional = departmentService.queryById(deptId);
            if (optional.isPresent()) {
                Department department = optional.get();
                List<User> userList = userService.findUsersByDeptCodeV2(department.getDeptCode());
                BigDecimal proportionByDept = userList.stream()
                        .filter(user -> Objects.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB) && Objects.equals(user.getCaseSwitch(), SwitchState.OPEN))
                        .map(User::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add);
                RuleCodeDeptPercentResponse response = new RuleCodeDeptPercentResponse();
                response.setTotalProportion(proportionByDept);
                response.setDeptId(deptId);
                result.add(response);
                totalProportion = totalProportion.add(proportionByDept);
            } else {
                RuleCodeDeptPercentResponse response = new RuleCodeDeptPercentResponse();
                response.setTotalProportion(BigDecimal.ZERO);
                response.setDeptId(0L);
                result.add(response);
            }
        }
        // 计算占比
        for (RuleCodeDeptPercentResponse response : result) {
            if (totalProportion.compareTo(BigDecimal.ZERO) == 0) {
                response.setPercentValue(BigDecimal.ZERO);
            } else {
                BigDecimal percentValue = response.getTotalProportion()
                        .divide(totalProportion, 3, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                response.setPercentValue(percentValue);
            }
        }
        return result;
    }

}
