package cn.fintecher.fplms.service.service;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.ExportUtil;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.CaseTagBatchApplyModel;
import cn.fintecher.fplms.service.model.CaseTagImportModel;
import cn.fintecher.fplms.service.model.TagModel;
import cn.fintecher.fplms.service.model.request.AllTagRequest;
import cn.fintecher.fplms.service.model.request.FindTagAdjustApplyRequest;
import cn.fintecher.fplms.service.model.request.PauseCaseRequest;
import cn.fintecher.fplms.service.model.request.TagSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.response.AllTagResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.BatchAdjustResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.batch.CaseTagAdjustApplyBatchRepository;
import cn.fintecher.fplms.service.repository.jdbc.CaseTagJdbcTemplate;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.exception.ExcelCommonException;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 3:11 下午 2020/11/21
 */

@Service("caseTagAdjustApplyService")
public class CaseTagAdjustApplyService extends TextService {
    private static final Logger log = LoggerFactory.getLogger(CaseTagAdjustApplyService.class);

    @Autowired
    private CaseTagAdjustApplyRepository caseTagAdjustApplyRepository;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private UserTagRepository userTagRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TagLogRepository tagLogRepository;

    @Autowired
    private UploadFileService uploadFileService;

    @Autowired
    private CaseTagJdbcTemplate caseTagJdbcTemplate;

    @Value("${file.base.url}")
    private String baseUrl;

    @Autowired
    private MagicService magicService;

    @Resource
    private FeaturehubService featurehubService;

    @Autowired
    private Configs configs;
    @Autowired
    private CaseTagAdjustApplyBatchRepository caseTagAdjustApplyBatchRepository;
    @Resource
    private CaseInfoExtRepository caseInfoExtRepository;
    /**
     * 标签调整
     */
    private static final ForkJoinPool caseTagAdjustApplyForkJoinPool =
            new ForkJoinPool(Runtime.getRuntime().availableProcessors() * 4);

    /**
     * 账户标签单笔调整
     */
    public void singleAdjustment(TagSingleAdjustmentRequest request, UserModel userModel) {
        boolean b = caseTagAdjustApplyRepository.exists(QCaseTagAdjustApply.caseTagAdjustApply.caseNumber.eq(request.getCaseNumber())
                .and(QCaseTagAdjustApply.caseTagAdjustApply.applyStatus.eq(ApplyStatus.PENDING)));
        if (b) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "存在待审批的账户标签调整申请,不能重复申请");
        }
        generateApply(request.getAddTags(), request.getDelTags(), request.getCaseNumber(), request.getNote(), userModel);
    }

    /**
     * 更新申请状态，供审批通过后调用
     */
    public void updateApplyStatus(ApplyStatus applyStatus, String applyNo, UserModel userModel) {
        Iterable<CaseTagAdjustApply> allTagApply = caseTagAdjustApplyRepository.findAll(QCaseTagAdjustApply.caseTagAdjustApply.applyNo.eq(applyNo));
        List<CaseTagAdjustApply> allTagApplyList = IterableUtils.toList(allTagApply);
        if (allTagApplyList.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户标签调整申请不存在");
        }
        allTagApplyList.forEach(apply -> updateCaseTagApplyStatus(apply, applyStatus, userModel));
    }

    private void updateCaseTagApplyStatus(CaseTagAdjustApply caseTagAdjustApply, ApplyStatus applyStatus, UserModel userModel) {
        //更新申请
        caseTagAdjustApply.setApplyStatus(applyStatus);
        caseTagAdjustApply.setReviewerId(userModel.getUserId());
        caseTagAdjustApply.setReviewerCode(userModel.getUserCode());
        caseTagAdjustApply.setReviewerName(userModel.getRealName());
        caseTagAdjustApply.setReviewerDate(ZwDateUtil.getNowDateTime());
        caseTagAdjustApply.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseTagAdjustApplyRepository.save(caseTagAdjustApply);

        //修改账户标签
        if (Objects.equals(applyStatus, ApplyStatus.PASS)) { //通过
            BooleanBuilder builder = new BooleanBuilder();
            builder.and(QCaseInfo.caseInfo.caseNumber.eq(caseTagAdjustApply.getCaseNumber()));
            Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findOne(builder);
            if (!caseInfoOptional.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户信息不存在或者其组合标识与操作人权限不符");
            }
            CaseInfo caseInfo = caseInfoOptional.get();
            Set<UserTag> set = userTagRepository.findUserTagSetByCaseId(caseInfo.getId());
            List<UserTag> delTags = new ArrayList<>();
            //标签日志
            TagLog tagLog = generateLog(TagLevel.AT, caseInfo, caseInfo.getCustomerName(),
                    caseTagAdjustApply.getPhoneNo(), caseTagAdjustApply.getIdCard(),
                    caseTagAdjustApply.getAgentId(), caseTagAdjustApply.getAgentName(), caseTagAdjustApply.getAgentCode());
            //记录上一次AT
            List<String> names = new ArrayList<>();
            set.forEach(e -> names.add(e.getDescription()));
            tagLog.setLastAt(StringUtils.join(names, ","));
            Optional<UserTag> maxOptional = set.stream().min(Comparator.comparingInt(UserTag::getPriority));
            maxOptional.ifPresent(userTag -> tagLog.setLastMaxAt(userTag.getDescription()));

            if (StringUtils.isNoneBlank(caseTagAdjustApply.getDelTagIds())) {
                String[] strings = caseTagAdjustApply.getDelTagIds().split(",");
                List<Long> delIds = new ArrayList<>();
                for (String string : strings) {
                    delIds.add(Long.parseLong(string));
                }
                Iterable<UserTag> delTagIterable = userTagRepository.findAllById(delIds);
                delTags = IterableUtils.toList(delTagIterable);
                set.removeAll(IterableUtils.toList(delTagIterable));
            }
            if (StringUtils.isNoneBlank(caseTagAdjustApply.getAddTagIds())) {
                String[] strings = caseTagAdjustApply.getAddTagIds().split(",");
                List<Long> addIds = new ArrayList<>();
                for (String string : strings) {
                    addIds.add(Long.parseLong(string));
                }
                Iterable<UserTag> addTagIterable = userTagRepository.findAllById(addIds);
                List<UserTag> userTags = IterableUtils.toList(addTagIterable);
                List<UserTag> adds = new ArrayList<>();
                for (UserTag userTag : userTags) {
                    UserTag ref = new UserTag();
                    ref.setCode(userTag.getCode());
                    ref.setTagStatus(userTag.getTagStatus());
                    ref.setApplyStatus(userTag.getApplyStatus());
                    ref.setNote(userTag.getNote());
                    ref.setPriority(userTag.getPriority());
                    ref.setDescription(userTag.getDescription());
                    ref.setSystemGroup(userTag.getSystemGroup());
                    ref.setProperty(userTag.getProperty());
                    ref.setTagLevel(userTag.getTagLevel());
                    ref.setIsMaintain(userTag.getIsMaintain());
                    ref.setExpireType(userTag.getExpireType());
                    ref.setExpirationDate(userTag.getExpirationDate());
                    ref.setExpirationMonth(userTag.getExpirationMonth());
                    ref.setId(null);
                    ref.setIsSystem(CommonFlag.NO);
                    ref.setAgentId(caseTagAdjustApply.getAgentId());
                    ref.setAgentCode(caseTagAdjustApply.getAgentCode());
                    ref.setAgentName(caseTagAdjustApply.getAgentName());
                    ref.setMaintainDate(caseTagAdjustApply.getMaintainDate());
                    ref.setUpdatedAt(ZwDateUtil.getNowDateTime());
                    ref.setCreatedAt(ZwDateUtil.getNowDateTime());
                    ref.setReviewerId(userModel.getUserId());
                    ref.setReviewerCode(userModel.getUserCode());
                    ref.setReviewerName(userModel.getRealName());
                    ref.setReviewerDate(ZwDateUtil.getNowDateTime());
                    ref.setTenantCode(userModel.getSelectTenantCode());
                    adds.add(ref);
                }
                adds = userTagRepository.saveAll(adds);
                //去掉重复的标签，用新打的标签覆盖老的标签
                Iterator<UserTag> iterator = set.iterator();
                for (UserTag userTag : adds) {
                    while (iterator.hasNext()) {
                        UserTag next = iterator.next();
                        if (next.getDescription().equals(userTag.getDescription())) {
                            iterator.remove();
                        }
                    }
                }
                set.addAll(adds);
                set.forEach(this::calcExpirationDate);
            }
            //记录当前AT
            List<String> currentNames = new ArrayList<>();
            set.forEach(e -> currentNames.add(e.getDescription()));
            tagLog.setCurrentAt(StringUtils.join(currentNames, ","));
            Optional<UserTag> maxCurrentOptional = set.stream().min(Comparator.comparingInt(UserTag::getPriority));
            maxCurrentOptional.ifPresent(userTag -> tagLog.setCurrentMaxAt(userTag.getDescription()));
            tagLog.setCaseId(caseInfo.getId());
            tagLog.setAgentCode(caseTagAdjustApply.getAgentCode());
            tagLogRepository.save(tagLog);

            caseInfo.setUserTags(set);
            caseInfoRepository.save(caseInfo);
            userTagRepository.deleteAll(delTags);
        }
    }

    /**
     * 分页查询账户标签调整申请
     */
    public Page<CaseTagAdjustApply> findAllCaseTagAdjustApply(FindTagAdjustApplyRequest request, Pageable pageable) {
        BooleanBuilder builder = request.getCaseBuilder();
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "updatedAt"));
        return caseTagAdjustApplyRepository.findAll(builder, pageable);
    }

    /**
     * 查询所有账户标签
     */
    public Page<AllTagResponse> findAllCaseTags(AllTagRequest request, Pageable pageable,UserModel userModel) {
        if(Objects.equals(request.getTagSource(),TagSourceCategory.FETURE_HUB) || Objects.equals(request.getTagSource(),TagSourceCategory.MAGIC)){
            List<String> caseNumbers = new ArrayList<>();
            if (StringUtils.isNotEmpty(request.getCaseNumber())) {
                caseNumbers = Arrays.asList(request.getCaseNumber().split(","));
            }
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNumbers.get(0)).
                    and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode())));//渠道编码
            if (one.isPresent()) {
                Optional<UserTag> userTag = userTagRepository.findOne(QUserTag.userTag.description.eq(request.getTagName())
                        .or(QUserTag.userTag.code.eq(request.getTagName())).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES)
                                .and(QUserTag.userTag.tenantCode.eq(userModel.getSelectTenantCode()))));
                if (userTag.isPresent()) {
                    UserTag userTag1 = userTag.get();
                    CaseInfo caseInfo = one.get();
                    Map<String, String> value ;
                    if (Objects.equals(request.getTagSource(), TagSourceCategory.MAGIC)) {
                        Map<String, Object> params = Maps.newHashMap();
                        params.put("uid", caseInfo.getUid());
                        value = magicService.getValue(caseInfo.getUid(), Arrays.asList(userTag1.getCode()), params);
                    }else {
                        FeatureValueReq featureValueReq = new FeatureValueReq();
                        featureValueReq.setFeatureList(userTag1.getCode());
                        featureValueReq.setIdentifier(caseInfo.getUid());
                        featureValueReq.setIdType("UID");
                        value = featurehubService.getValue(featureValueReq);
                    }
                    AllTagResponse allTagResponse = new AllTagResponse();
                    allTagResponse.setCustomerName(caseInfo.getCustomerName());
                    allTagResponse.setCaseNumber(caseInfo.getCaseNumber());
                    allTagResponse.setTagContent(userTag1.getCode() + "(" +value.get(userTag1.getCode()) + ")");
                    return new PageImpl<>(Arrays.asList(allTagResponse), pageable, 1);
                }else {
                    throw new CjjClientException(1000100, "标签不存在");
                }
            }else {
                throw new CjjClientException(1000100, "客户号不存在");
            }
        }else {
            List<Long> caseIdList = caseTagJdbcTemplate.pageQuery(request);
            if (caseIdList.isEmpty()) {
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }
            BooleanBuilder builder = new BooleanBuilder();
            builder.and(QCaseInfo.caseInfo.id.in(caseIdList).and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode())));
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdAt"));
            Page<CaseInfo> page = caseInfoRepository.findAll(builder, pageable);
            Map<String, CaseInfo> caseInfoMap = page.getContent().stream().collect(Collectors.toMap(CaseInfo::getCaseNumber, Function.identity(), (key1, key2) -> key2));
            Page<AllTagResponse> result = page.map(e -> {
                AllTagResponse response = modelMapper.map(e, AllTagResponse.class);
                CaseInfo caseInfo = caseInfoMap.get(response.getCaseNumber());
                if (null != caseInfo) {
                    Set<UserTag> userTags = userTagRepository.findUserTagSetByCaseId(caseInfo.getId());
                    if(ObjectUtil.isNotEmpty(userTags)){
                        userTags.removeIf(userTag -> {
                            if (!userTag.getTenantCode().equals(userModel.getSelectTenantCode())) {
                                return true;
                            } else {
                                return  false;}
                        });
                    }
                    response.setUserTags(userTags);
                }
                return response;
            });
            result.map(e -> {
                Set<UserTag> set = e.getUserTags();
                set.removeIf(userTag -> {
                    if (userTag.getExpirationDate() == null) {
                        return false;
                    } else {
                        return userTag.getExpirationDate().before(ZwDateUtil.getNowDate());
                    }
                });
                if (Objects.nonNull(request.getMinReviewerDate()) && Objects.nonNull(request.getMaxReviewerDate())) {
                    set.removeIf(userTag -> userTag.getReviewerDate().getTime() < request.getMinReviewerDate().getTime() || userTag.getReviewerDate().getTime() > request.getMaxReviewerDate().getTime());
                }
                if (Objects.nonNull(request.getMinExpirationDate()) && Objects.nonNull(request.getMaxExpirationDate())) {
                    set.removeIf(userTag -> {
                        if (userTag.getExpirationDate() != null) {
                            return userTag.getExpirationDate().getTime() < request.getMinExpirationDate().getTime() || userTag.getExpirationDate().getTime() > request.getMaxExpirationDate().getTime();
                        } else {
                            return false;
                        }
                    });
                }
                Optional<UserTag> optional = set.stream().min(Comparator.comparingInt(UserTag::getPriority));
                optional.ifPresent(userTag -> e.setMax(userTag.getCode() + "(" + userTag.getDescription() + ")"));
                return e;
            });
            //如果查询条件含有maxAt条件，则去掉非max的tag
            String maxAt = request.getMax();
            if (StringUtils.isNotEmpty(maxAt)) {
                List<AllTagResponse> content = result.getContent();
                List<AllTagResponse> contentNew = new ArrayList<>();
                for (AllTagResponse tagResponse : content) {
                    String max = tagResponse.getMax();
                    String code = max.substring(0, max.indexOf("("));
                    String description = max.substring(max.indexOf("(") + 1, max.indexOf(")"));
                    if (code.equals(maxAt) || description.equals(maxAt)) {
                        contentNew.add(tagResponse);
                    }
                }
                return new PageImpl<>(contentNew, pageable, contentNew.size());
            }
            return result;
        }
    }

    /**
     * 根据ID获取账户标签调整申请
     */
    public CaseTagAdjustApply getApplyByNo(String applyNo) {
        Optional<CaseTagAdjustApply> optional = caseTagAdjustApplyRepository.findOne(QCaseTagAdjustApply.caseTagAdjustApply.applyNo.eq(applyNo));
        if (!optional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户标签调整申请不存在");
        }
        return optional.get();
    }

    /**
     * 根据账户号获账户标签
     */
    public List<UserTag> getCaseTags(String caseNumber,UserModel userModel) {
        Optional<CaseInfo> optional = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNumber).
                and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode())));
        if (optional.isPresent()) {
            CaseInfo caseInfo = optional.get();
            Set<UserTag> userTags = userTagRepository.findUserTagSetByCaseId(caseInfo.getId());
            Set<UserTag> userTags1 = new HashSet<>();
            Date date = new Date();
            for (UserTag userTag : userTags) {
                Date expirationDate = userTag.getExpirationDate();
                if (expirationDate == null || expirationDate.after(date)) {
                    if (userTag.getProperty().equals(CommonFlag.YES)) {
                        userTags1.add(userTag);
                    }
                }
            }
            // 查询客户唯一标识
            String channelCustNo = caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber);
            // 优先取客户唯一标识，其次取客户号
            String uid = StringUtils.isBlank(channelCustNo) ? caseInfo.getUid() : channelCustNo;
            Iterable<UserTag> all = userTagRepository.findAll(QUserTag.userTag.tagSource.in(TagSourceCategory.MAGIC, TagSourceCategory.FETURE_HUB)
                    .and(QUserTag.userTag.tagStatus.eq(CommonState.ENABLED)).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES))
                    .and(QUserTag.userTag.tenantCode.eq(userModel.getSelectTenantCode())));
            List<UserTag> userTags2 = IterableUtils.toList(all);
            // 特征
            List<String> collect1 = userTags2.stream().filter(v -> Objects.equals(v.getTagSource(), TagSourceCategory.FETURE_HUB)).map(v -> v.getCode()).collect(Collectors.toList());
            Map<String, String> featurehub = null;
            // 为空判断
            if (CollectionUtils.isNotEmpty(collect1)) {
                FeatureValueReq featureValueReq = new FeatureValueReq();
                featureValueReq.setFeatureList(StringUtils.join(collect1, ","));
                featureValueReq.setIdentifier(uid);
                featureValueReq.setIdType("UID");
                featurehub = featurehubService.getValue(featureValueReq);
            }
            // 魔方
            List<String> collect2 = userTags2.stream().filter(v -> Objects.equals(v.getTagSource(), TagSourceCategory.MAGIC)).map(v -> v.getCode()).collect(Collectors.toList());
            Map<String, String> magic = null;
            // 为空判断
            if (CollectionUtils.isNotEmpty(collect2)) {
                Map<String, Object> params = Maps.newHashMap();
                params.put("uid", uid);
                magic = magicService.getValue(caseInfo.getUid(), collect2, params);
            }
            List<String> aresIgnoreTagValue = configs.getAresIgnoreTagValue();
            for (UserTag userTag : userTags2) {
                // 特征
                if (featurehub != null && Objects.equals(userTag.getTagSource(), TagSourceCategory.FETURE_HUB)) {
                    String value = featurehub.get(userTag.getCode());
                    if (StringUtils.isNotBlank(value) && !aresIgnoreTagValue.contains(value)) {
                        UserTag userTagHUB = new UserTag();
                        BeanUtils.copyProperties(userTag,userTagHUB);
                        if(userTag.getVisible() == 1){
                            userTagHUB.setDescription(userTag.getDescription() + "[" + value + "]");
                        }
                        userTags1.add(userTagHUB);
                    }
                // 魔方
                } else if (magic != null && Objects.equals(userTag.getTagSource(), TagSourceCategory.MAGIC)) {
                    String value = magic.get(userTag.getCode());
                    if (StringUtils.isNotBlank(value) && !aresIgnoreTagValue.contains(value)) {
                        UserTag userTagMag = new UserTag();
                        BeanUtils.copyProperties(userTag,userTagMag);
                        if(userTag.getVisible() == 1){
                            userTagMag.setDescription(userTag.getDescription() + "[" + value + "]");
                        }
                        userTags1.add(userTagMag);
                    }
                }
            }
            List<UserTag> userTagList = userTags1.stream().sorted(Comparator.comparingInt(UserTag::getPriority)
                    .thenComparing(Comparator.comparing(UserTag::getCreatedAt).reversed()))
                    .collect(Collectors.toList());
            return userTagList;
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户信息不存在或者其组合标识与操作人权限不符");
        }
    }

    /**
     * 下载账户模版
     */
    public String downloadCaseTemplate() {
        String filePath = FileUtils.getTempDirectoryPath().concat("客户标签批量调整模版".concat(".xlsx"));
        ExportUtil.export(filePath, "客户标签批量调整模版", 0, -1, new ArrayList<>(), CaseTagImportModel.class);
        File file = new File(filePath);

        try (FileInputStream fileInputStream = new FileInputStream(file);) {
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return baseUrl + "/" + uploadFile.getId();
        } catch (Exception e) {
            log.error("error", e);
            throw new CjjServerException(ErrorResponseConstant.TAG_FILE_TEMPLATE_NOT_EXISTS_CODE,
                    ErrorResponseConstant.TAG_FILE_TEMPLATE_NOT_EXISTS_MSG);
        }
    }

    /**
     * 批量调整
     */
    public BatchAdjustResponse caseTagBatchAdjust(MultipartFile multipartFile, UserModel userModel) {
        BatchAdjustResponse result = new BatchAdjustResponse();
        List<CaseTagBatchApplyModel> caseTagBatchApplyModelList = this.tryReadCaseTagBatchAdjustExcel(multipartFile);
        List<String> errors = this.checkCaseTagBatchAdjust(caseTagBatchApplyModelList,userModel);
        if (CollectionUtils.isNotEmpty(errors)) {
            result.setIsSuccess(CommonFlag.NO);
            result.setErrorMsg(errors);
            return result;
        }
        if (caseTagBatchApplyModelList.size() == 1) {
            this.generateSingleCaseTagAdjustApply(caseTagBatchApplyModelList.get(0), userModel);
            result.setIsSuccess(CommonFlag.YES);
            return result;
        }
        this.generateBatchCaseTagAdjustApply(caseTagBatchApplyModelList, userModel);
        result.setIsSuccess(CommonFlag.YES);
        return result;
    }

    /**
     * 尝试读取客户标签批量调整申请文件
     *
     * @param multipartFile 文件
     * @return List<CaseTagBatchApplyModel>
     */
    private List<CaseTagBatchApplyModel> tryReadCaseTagBatchAdjustExcel(MultipartFile multipartFile) {
        List<CaseTagBatchApplyModel> caseTagBatchApplyModelList;
        try {
            caseTagBatchApplyModelList = EasyExcelFactory.read(multipartFile.getInputStream(),
                    CaseTagBatchApplyModel.class, null).sheet().doReadSync();
        } catch (Exception e) {
            log.error("error", e);
            if (e instanceof ExcelCommonException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件解析失败,请重新上传");
            }
            if (e instanceof ExcelDataConvertException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件数据转换有误,请确保数据正确性");
            }
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "System error");
        }
        return caseTagBatchApplyModelList;
    }

    /**
     * 校验客户标签批量调整申请
     *
     * @param caseTagBatchApplyModelList 客户标签批量调整申请
     * @return List<String> 错误信息
     */
    private List<String> checkCaseTagBatchAdjust(List<CaseTagBatchApplyModel> caseTagBatchApplyModelList,UserModel userModel) {
        if (CollectionUtils.isEmpty(caseTagBatchApplyModelList)) {
            return Collections.singletonList("需要调整标签的客户数为0,请重新上传");
        }
        Map<Integer, ForkJoinTask<List<String>>> checkTaskMap = new HashMap<>();
        for (int i = 0; i < caseTagBatchApplyModelList.size(); i++) {
            Callable<List<String>> caseTagApplyCheckCallableTask = this.getCaseTagBatchAdjustCheckTask(i + 1,
                    caseTagBatchApplyModelList.get(i),userModel);
            ForkJoinTask<List<String>> forkJoinTask = caseTagAdjustApplyForkJoinPool.submit(caseTagApplyCheckCallableTask);
            checkTaskMap.put(i, forkJoinTask);
        }
        Map<Integer, List<String>> rowErrorMap = new TreeMap<>();
        checkTaskMap.forEach((k, v) -> {
            try {
                rowErrorMap.put(k, v.get());
            } catch (InterruptedException | ExecutionException e) {
                log.error("index:{}", k, e);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "System error");
            }
        });
        List<String> errorList = new ArrayList<>();
        rowErrorMap.values().forEach(errorList::addAll);
        return errorList;
    }

    /**
     * 获取客户标签调整申请校验任务
     *
     * @param index index
     * @param caseTagBatchApplyModel 标签调整申请
     * @return Callable<List<String>>
     */
    private Callable<List<String>> getCaseTagBatchAdjustCheckTask(int index, CaseTagBatchApplyModel caseTagBatchApplyModel,UserModel userModel) {
        return () -> this.checkCaseTagBatchAdjust(caseTagBatchApplyModel, index,userModel);
    }

    /**
     * 校验客户标签调整申请
     *
     * @param caseTagBatchApplyModel 客户标签调整申请
     * @param rowIndex rowIndex
     * @return List<String> 错误信息
     */
    private List<String> checkCaseTagBatchAdjust(CaseTagBatchApplyModel caseTagBatchApplyModel, Integer rowIndex,UserModel userModel) {
        List<String> errors = new ArrayList<>();
        // caseNumber
        if (StringUtils.isBlank(caseTagBatchApplyModel.getCaseNumber())) {
            errors.add("第" + rowIndex + "行【账户号】为空");
        } else {
            Map<String, Object> caseInfoMap =
                    caseInfoRepository.findOneByCaseNumber(caseTagBatchApplyModel.getCaseNumber());
            if (MapUtils.isNotEmpty(caseInfoMap)) {
                caseTagBatchApplyModel.setCustomerName(Optional.ofNullable(caseInfoMap.get("customerName")).map(String::valueOf).orElse(null));
                boolean isExistsAdjustApply = caseTagAdjustApplyRepository.exists
                        (QCaseTagAdjustApply.caseTagAdjustApply.caseNumber.eq(caseTagBatchApplyModel.getCaseNumber())
                        .and(QCaseTagAdjustApply.caseTagAdjustApply.applyStatus.eq(ApplyStatus.PENDING)));
                if (isExistsAdjustApply) {
                    errors.add("第" + rowIndex + "行【账户号】【" + caseTagBatchApplyModel.getCaseNumber() + "】在系统中存在未审批完成的账户标签调整申请，不能重复申请");
                }
                if(!userModel.getSelectTenantCode().equals(caseInfoMap.get("tenantCode"))){//上传名单的「租户标识」与当前系统切换的租户标识不一致
                    errors.add("第" + rowIndex + "行【账户号】【" + caseTagBatchApplyModel.getCaseNumber() + "，其租户标识与当前系统租户标识不符！");
                }
            } else {
                errors.add("第" + rowIndex + "行【账户号】【" + caseTagBatchApplyModel.getCaseNumber() + "】在系统中不存在");
            }
        }
        // tags
        List<TagModel> addTagList = new ArrayList<>();
        List<TagModel> delTagList = new ArrayList<>();
        if (StringUtils.isBlank(caseTagBatchApplyModel.getAddTags()) && StringUtils.isBlank(caseTagBatchApplyModel.getDeleteTags())) {
            errors.add("第" + rowIndex + "行【需要释放的标签】和【需要新增的标签】至少需要填写一项");
        } else {
            if (StringUtils.isNotBlank(caseTagBatchApplyModel.getDeleteTags())) {
                List<UserTag> userTagList = userTagRepository.findByCaseNumberAndStatus(caseTagBatchApplyModel.getCaseNumber(),
                        CommonState.ENABLED.name());
                if (CollectionUtils.isEmpty(userTagList)) {
                    errors.add("第" + rowIndex + "行【需要释放的标签】中的标签在案件中不存在");
                } else {
                    Map<String, UserTag> tagMap = new HashMap<>(userTagList.size());
                    userTagList.forEach(userTag -> tagMap.put(userTag.getDescription(), userTag));
                    Arrays.stream(caseTagBatchApplyModel.getDeleteTags().split(",")).forEach(tag -> {
                        Optional<UserTag> optional = userTagRepository.findOne(QUserTag.userTag.description.eq(tag)
                                .and(QUserTag.userTag.tagLevel.eq(TagLevel.AT)).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES))
                                .and(QUserTag.userTag.tagSource.eq(TagSourceCategory.SYSTEM)));
                        if (optional.isPresent()) {
                            UserTag userTag = optional.get();
                            if (Objects.equals(userTag.getTagStatus(), CommonState.DISABLED)) {
                                errors.add("第" + rowIndex + "行【需要释放的标签】中的【" + tag + "】标签的系统标签不是生效状态");
                            } else {
                                UserTag caseTag = tagMap.get(tag);
                                if (null != caseTag) {
                                    TagModel tagModel = new TagModel();
                                    tagModel.setTagId(caseTag.getId());
                                    tagModel.setTagName(caseTag.getDescription());
                                    delTagList.add(tagModel);
                                }
                            }
                        } else {
                            errors.add("第" + rowIndex + "行【需要释放的标签】中的【" + tag + "】标签不存在系统标签或非系统标签");
                        }
                    });
                }
            }
            if (StringUtils.isNotBlank(caseTagBatchApplyModel.getAddTags())) {
                Stream.of(caseTagBatchApplyModel.getAddTags().split(",")).forEach(tag -> {
                    Optional<UserTag> optional = userTagRepository.findOne(QUserTag.userTag.description.eq(tag)
                            .and(QUserTag.userTag.tagLevel.eq(TagLevel.AT)).and(QUserTag.userTag.isSystem.eq(CommonFlag.YES))
                            .and(QUserTag.userTag.tagSource.eq(TagSourceCategory.SYSTEM)));
                    if (optional.isPresent()) {
                        UserTag userTag = optional.get();
                        if (!Objects.equals(userTag.getTagStatus(), CommonState.ENABLED)) {
                            errors.add("第" + rowIndex + "行【需要新增的标签】中的【" + tag + "】标签不是生效状态");
                        } else {
                            TagModel tagModel = new TagModel();
                            tagModel.setTagId(userTag.getId());
                            tagModel.setTagName(userTag.getDescription());
                            addTagList.add(tagModel);
                        }
                    } else {
                        errors.add("第" + rowIndex + "行【需要新增的标签】中的【" + tag + "】标签在系统中不存在或非系统标签");
                    }
                });
            }
        }
        // note
        if (StringUtils.isBlank(caseTagBatchApplyModel.getNote())) {
            errors.add("第" + rowIndex + "行【调整注记】为空");
        }
        caseTagBatchApplyModel.setDelTagModels(delTagList);
        caseTagBatchApplyModel.setAddTagModels(addTagList);
        return errors;
    }

    /**
     * 生成客户标签单笔调整申请
     *
     * @param caseTagBatchApplyModel caseTagBatchApplyModel
     * @param userModel              userModel
     */
    private void generateSingleCaseTagAdjustApply(CaseTagBatchApplyModel caseTagBatchApplyModel, UserModel userModel) {
        PauseCaseRequest applyRequest = new PauseCaseRequest();
        ApplyCategory applyCategory = ApplyCategory.TAG_USER;
        applyRequest.setApplyCategory(applyCategory);
        applyRequest.setCaseNumber(caseTagBatchApplyModel.getCaseNumber());
        applyRequest.setApplyDescription(caseTagBatchApplyModel.getNote());
        ApplyResponse applyResponse = caseApplyRecordService.createApproval(applyRequest, userModel);
        String applyNo = applyResponse.getApplyNo();
        CaseTagAdjustApply caseTagAdjustApply = this.generateCaseTagAdjustApply(caseTagBatchApplyModel, CommonFlag.NO, userModel, applyNo);
        caseTagAdjustApplyRepository.save(caseTagAdjustApply);
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
    }

    /**
     * 生成客户标签批量调整申请
     *
     * @param caseTagBatchApplyModelList list
     * @param userModel                  userModel
     */
    private void generateBatchCaseTagAdjustApply(List<CaseTagBatchApplyModel> caseTagBatchApplyModelList, UserModel userModel) {
        PauseCaseRequest applyRequest = new PauseCaseRequest();
        ApplyCategory applyCategory = ApplyCategory.TAG_USER;
        applyRequest.setApplyCategory(applyCategory);
        ApplyResponse applyResponse = caseApplyRecordService.createApproval(applyRequest, userModel);
        String applyNo = applyResponse.getApplyNo();
        List<CaseTagAdjustApply> caseTagAdjustApplyList =
                caseTagBatchApplyModelList.parallelStream()
                        .map(caseTagBatchApplyModel -> this.generateCaseTagAdjustApply(caseTagBatchApplyModel, CommonFlag.YES, userModel, applyNo))
                        .collect(Collectors.toList());
        int count = caseTagAdjustApplyBatchRepository.batchPageInsert(caseTagAdjustApplyList, configs.getCaseTagAdjustApplyBatchInsertSize());
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
        log.info("count:{}", count);
    }

    /**
     * 生成客户标签调整申请
     *
     * @param caseTagBatchApplyModel caseTagBatchApplyModel
     * @param isUpload isUpload
     * @param userModel userModel
     * @param applyNo applyNo
     * @return CaseTagAdjustApply
     */
    private CaseTagAdjustApply generateCaseTagAdjustApply(CaseTagBatchApplyModel caseTagBatchApplyModel,
                                                          CommonFlag isUpload, UserModel userModel, String applyNo) {
        String caseNumber = caseTagBatchApplyModel.getCaseNumber();
        CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setCaseNumber(caseNumber);
        caseTagAdjustApply.setApplyStatus(ApplyStatus.PENDING);
        caseTagAdjustApply.setNote(caseTagBatchApplyModel.getNote());
        caseTagAdjustApply.setIsUpload(isUpload);
        caseTagAdjustApply.setCustomerName(caseTagBatchApplyModel.getCustomerName());
        Optional.ofNullable(caseTagBatchApplyModel.getAddTagModels()).ifPresent(addTagModelList -> {
            List<Long> addIds = new ArrayList<>();
            List<String> addNames = new ArrayList<>();
            addTagModelList.forEach(e -> {
                addIds.add(e.getTagId());
                addNames.add(e.getTagName());
            });
            caseTagAdjustApply.setAddTagIds(StringUtils.join(addIds, ","));
            caseTagAdjustApply.setAddTagNames(StringUtils.join(addNames, ","));
        });
        Optional.ofNullable(caseTagBatchApplyModel.getDelTagModels()).ifPresent(delTagModelList -> {
            List<Long> delIds = new ArrayList<>();
            List<String> delNames = new ArrayList<>();
            delTagModelList.forEach(e -> {
                delIds.add(e.getTagId());
                delNames.add(e.getTagName());
            });
            caseTagAdjustApply.setDelTagIds(StringUtils.join(delIds, ","));
            caseTagAdjustApply.setDelTagNames(StringUtils.join(delNames, ","));
        });
        caseTagAdjustApply.setAgentId(userModel.getUserId());
        caseTagAdjustApply.setAgentCode(userModel.getHandCode());
        caseTagAdjustApply.setAgentName(userModel.getRealName());
        caseTagAdjustApply.setMaintainDate(ZwDateUtil.getNowDateTime());
        caseTagAdjustApply.setCreatedAt(ZwDateUtil.getNowDateTime());
        caseTagAdjustApply.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseTagAdjustApply.setApplyNo(applyNo);
        caseTagAdjustApply.setTenantCode(userModel.getSelectTenantCode());
        return caseTagAdjustApply;
    }

    /**
     * 生成申请
     */
    private void generateApply(List<TagModel> addTags, List<TagModel> delTags, String caseNumber, String note, UserModel userModel) {
        // 生成账户标签单笔调整审批流
        ApplyCategory applyCategory = ApplyCategory.TAG_USER;
        PauseCaseRequest applyRequest = new PauseCaseRequest();
        applyRequest.setApplyCategory(applyCategory);
        applyRequest.setCaseNumber(caseNumber);
        applyRequest.setApplyDescription(note);
        ApplyResponse apply = caseApplyRecordService.createApproval(applyRequest, userModel);
        String applyNo = apply.getApplyNo();
        generateApply(addTags, delTags, caseNumber, note, CommonFlag.NO, userModel, applyNo);
        caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
    }

    private void generateApply(List<TagModel> addTags, List<TagModel> delTags, String caseNUmber, String note, CommonFlag isUpload, UserModel userModel, String applyNo) {
        CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        //账户号
        caseTagAdjustApply.setCaseNumber(caseNUmber);
        //状态 待审批
        caseTagAdjustApply.setApplyStatus(ApplyStatus.PENDING);
        Optional<CaseInfo> caseInfoOptional = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseNUmber));
        if (!caseInfoOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该账户信息不存在或者其组合标识与操作人权限不符");
        }
        CaseInfo caseInfo = caseInfoOptional.get();
        //调整注记
        caseTagAdjustApply.setNote(note);
        caseTagAdjustApply.setIsUpload(isUpload);
        caseTagAdjustApply.setCustomerName(caseInfo.getCustomerName());
        if (Objects.nonNull(addTags) && !addTags.isEmpty()) {
            List<Long> addIds = new ArrayList<>();
            List<String> addNames = new ArrayList<>();
            addTags.forEach(e -> {
                addIds.add(e.getTagId());
                addNames.add(e.getTagName());
            });
            caseTagAdjustApply.setAddTagIds(StringUtils.join(addIds, ","));
            caseTagAdjustApply.setAddTagNames(StringUtils.join(addNames, ","));
        }
        if (Objects.nonNull(delTags) && !delTags.isEmpty()) {
            List<Long> delIds = new ArrayList<>();
            List<String> delNames = new ArrayList<>();
            delTags.forEach(e -> {
                delIds.add(e.getTagId());
                delNames.add(e.getTagName());
            });
            caseTagAdjustApply.setDelTagIds(StringUtils.join(delIds, ","));
            caseTagAdjustApply.setDelTagNames(StringUtils.join(delNames, ","));
        }
        //经办人ID
        caseTagAdjustApply.setAgentId(userModel.getUserId());
        //经办人代号
        caseTagAdjustApply.setAgentCode(userModel.getHandCode());
        //经办人姓名
        caseTagAdjustApply.setAgentName(userModel.getRealName());
        //经办时间
        caseTagAdjustApply.setMaintainDate(ZwDateUtil.getNowDateTime());
        //创建时间
        caseTagAdjustApply.setCreatedAt(ZwDateUtil.getNowDateTime());
        //修改时间
        caseTagAdjustApply.setUpdatedAt(ZwDateUtil.getNowDateTime());
        caseTagAdjustApply.setApplyNo(applyNo);
        caseTagAdjustApply.setTenantCode(userModel.getSelectTenantCode());
        caseTagAdjustApplyRepository.save(caseTagAdjustApply);
    }

    /**
     * 案件标签调整申请过期
     *
     * @param applyNo
     */
    public void caseTagAdjustApplyIsOverdue(String applyNo) {
        caseTagAdjustApplyRepository.updatedApplyStatus(ApplyStatus.OVERDUE.toString(), applyNo);
    }
}
