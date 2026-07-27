package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.UserModelConverter;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.repository.caseinfo.PtpRepository;
import cn.caijiajia.aresplus.application.repository.caseinfo.UserTagRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.service.AbstractBaseCaseInfoService;
import cn.caijiajia.aresplus.application.service.AresGrayService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.PageUtils;
import cn.caijiajia.aresplus.application.utils.StringConvertUtils;
import cn.caijiajia.aresplus.domain.bo.caseinfo.NextCasePoolResultBo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.*;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.PoolType;
import cn.caijiajia.aresplus.dto.enums.SearchType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseInfoResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.aresplus.infrastructure.es.pojo.EsCaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CasePtpCheckRecord;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.es.core.EsClientManager;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TelCaseManageService extends AbstractBaseCaseInfoService {

    @Resource
    private Executor queryCaseTaskExecutor;

    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Resource
    private PtpRepository ptpRepository;

    @Resource
    private UserTagRepository userTagRepository;
    @Resource
    private ModelMapper modelMapper;

    @Resource
    private Configs configs;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private EsClientManager esClientManager;

    @Resource
    private UserModelConverter userModelConverter;

    @Resource
    private SwitchConfigs switchConfigs;
    /**
     * ES集群名称
     */
    @Value("${caijiajia.es.clusters[0].clusterName}")
    private String esClusterName;
    @Resource
    private AresGrayService aresGrayService;

    /**
     * 查询下一个案件信息
     * @param telNextCasePoolRequestBase 请求对象
     * @return Map<String, Object>
     */
    public Map<String, Object> queryNextCaseInfo(TelNextCasePoolRequestBase telNextCasePoolRequestBase) {
        Map<String, Object> message = new HashMap<>();
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(telNextCasePoolRequestBase.getUserModel());
        if (userModel == null) {
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }
        return queryNextCaseInfo(telNextCasePoolRequestBase, userModel);
    }

    /**
     * 查询下一个案件信息
     * @param telNextCasePoolRequestBase 请求对象
     * @return Map<String, Object>
     */
    public Map<String, Object> queryNextCaseInfo(TelNextCasePoolRequestBase telNextCasePoolRequestBase, UserModel userModel) {
        Map<String, Object> message = new HashMap<>();
        NextCaseInfoQueryVo queryVo = modelMapper.map(telNextCasePoolRequestBase, NextCaseInfoQueryVo.class);

        /*
         * SQL 防注入
         */
        StringConvertUtils.mutiAntiInjection(queryVo);

        prepareCaseRequest(telNextCasePoolRequestBase, queryVo, userModel);

        int type = queryVo.getType();
        if (PoolType.TEAM.getCode() == type) {
            this.setDataAuthDeptIds(userModel, queryVo);
            if (CollectionUtils.isEmpty(queryVo.getDeptIds())
                    || CollectionUtils.isEmpty(queryVo.getUserIds())) {
                message.put("result", "202");
                message.put("description", "该案件已不在查询结果内！");
                return message;
            }
            queryVo.setCollectionAchieve(null);
        }

        boolean ifCaseExists = caseInfoRecordRepository.queryIfCaseExists(queryVo);

        if(!ifCaseExists){
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        boolean isUserTagMiss = CollectionUtils.isEmpty(queryVo.getUserTagCaseNumbers())
                && (StringUtils.isNotEmpty(telNextCasePoolRequestBase.getCustTag())
                || !CollectionUtils.isEmpty(telNextCasePoolRequestBase.getCustTags()));
        if (isUserTagMiss) {
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }

        // 如果  IsRetainedCase 为true，且 RetainedCases 查询为空，返回空值
        if(null != telNextCasePoolRequestBase.getIsRetainedCase() && telNextCasePoolRequestBase.getIsRetainedCase() &&
                CollectionUtils.isEmpty(queryVo.getRetainedCases())){
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }

        List<NextCasePoolResultBo> nextCasePoolResultBos = caseInfoRecordRepository.queryNextCaseNumberByCondition(queryVo);

        // 当前index = 页数 * 页大小 + index, 从1开始计算
        // 下一页等于 index + 1, 但是数组要减去1, 因此序号不变, 取数组中序号为 index 的
        // 当前 第三个，page = 2, index = 1, 取 数组中 第四个，index = 3, 返回 page = 3, index = 1
        // currentIndex = 2*1 + 1 =3
        // 如果 size = 20, index = 3, page = 10, 序号为 10*20 +1, 第201个（从1开始）
        // 返回 page 201,index 1, size 1, 取数组 第 201 个
        int currentIndex = telNextCasePoolRequestBase.getPage() * telNextCasePoolRequestBase.getSize()
                + telNextCasePoolRequestBase.getIndex();

        if (currentIndex >= nextCasePoolResultBos.size()) {
            message.put("result", "201");
            message.put("description", "已经是最后一个案件！");
            return message;
        }
        NextCasePoolResultBo nextCasePoolResultBo = nextCasePoolResultBos.get(currentIndex);
        message.put("result", "200");
        message.put("description", "查询成功！");
        message.put("caseNumber", nextCasePoolResultBo.getCaseNumber());
        message.put("uid", nextCasePoolResultBo.getUid());
        message.put("index", 1);
        message.put("size", 1);
        message.put("page", currentIndex);

        return message;
    }

    /**
     * 查询个人案件池详情
     *
     * @param telPersonalCasePoolRequest 请求对象
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    public PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(TelPersonalCasePoolRequestBase telPersonalCasePoolRequest) {
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(telPersonalCasePoolRequest.getUserModel());
        return queryPersonalCaseInfo(telPersonalCasePoolRequest, userModel);
    }

    /**
     * 查询个人案件池详情
     *
     * @param telPersonalCasePoolRequest 请求对象
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    public PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(TelPersonalCasePoolRequestBase telPersonalCasePoolRequest, UserModel userModel) {
        PersonalCaseInfoQueryVo personalCaseInfoQueryVo = modelMapper.map(telPersonalCasePoolRequest, PersonalCaseInfoQueryVo.class);

        /*
         * SQL 防注入
         */
        StringConvertUtils.baseAntiInjection(personalCaseInfoQueryVo);

        // 构造请求体
        prepareCaseRequest(telPersonalCasePoolRequest, personalCaseInfoQueryVo, userModel);

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        boolean isUserTagMiss = CollectionUtils.isEmpty(personalCaseInfoQueryVo.getUserTagCaseNumbers())
                && (StringUtils.isNotEmpty(telPersonalCasePoolRequest.getCustTag())
                || !CollectionUtils.isEmpty(telPersonalCasePoolRequest.getCustTags()));
        if (isUserTagMiss) {
            return new PageInfo<>();
        }

        // 如果  IsRetainedCase 为true，且 RetainedCases 查询为空，返回空值
        if(null != telPersonalCasePoolRequest.getIsRetainedCase() && telPersonalCasePoolRequest.getIsRetainedCase() &&
                CollectionUtils.isEmpty(personalCaseInfoQueryVo.getRetainedCases())) return new PageInfo<>();

        return caseInfoRecordRepository.queryPersonalCaseByCondition(telPersonalCasePoolRequest, personalCaseInfoQueryVo);
    }

    /**
     * 查询所有案件信息
     *
     * @param telAllCasePoolRequest
     * @param userModel
     * @return
     */
    public PageInfo<TelAllCasePoolResponse> queryAllCaseInfo(TelAllCasePoolRequestBase telAllCasePoolRequest, UserModel userModel) {
        AllCaseInfoQueryVo allCaseInfoQueryVo = modelMapper.map(telAllCasePoolRequest, AllCaseInfoQueryVo.class);

        // 构造请求体
        prepareAllCaseRequest(telAllCasePoolRequest, allCaseInfoQueryVo, userModel);

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        if(StringUtils.isNotEmpty(telAllCasePoolRequest.getCustTag() ) &&
                CollectionUtils.isEmpty(allCaseInfoQueryVo.getUserTagCaseNumbers())) return new PageInfo<>();

        // 如果  IsRetainedCase 为true，且 RetainedCases 查询为空，返回空值
        if(null != telAllCasePoolRequest.getIsRetainedCase() && telAllCasePoolRequest.getIsRetainedCase() &&
                CollectionUtils.isEmpty(allCaseInfoQueryVo.getRetainedCases())) return new PageInfo<>();

        PageUtils.pageDivision(telAllCasePoolRequest.getPage(), telAllCasePoolRequest.getSize(), allCaseInfoQueryVo);

        // 是否Es总开关：关闭
        if (CommonFlag.NO.getCodeIntValue().equals(switchConfigs.getEsSwitch())) {
            // 查询Mysql
            return this.aSynAllExecuteQuery(allCaseInfoQueryVo, telAllCasePoolRequest);
        }
        try {
            // 判断是否灰度用户
            if (aresGrayService.isEsGrayUser(userModel.getUserId())) {
                // 查询Es
                return this.queryAllCaseInfoFromEs(allCaseInfoQueryVo);
            }
            // 查询Mysql
            return this.aSynAllExecuteQuery(allCaseInfoQueryVo, telAllCasePoolRequest);
        } catch (Exception e) {
            log.warn("query from es error", e);
            // 查询Mysql
            return this.aSynAllExecuteQuery(allCaseInfoQueryVo, telAllCasePoolRequest);
        }
    }

    /**
     * 查询团队案件信息
     *
     * @param telTeamCasePoolRequest TelTeamCasePoolRequestBase
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    public PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(TelTeamCasePoolRequestBase telTeamCasePoolRequest){
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(telTeamCasePoolRequest.getUserModel());
        return queryTeamCaseInfo(telTeamCasePoolRequest, userModel);
    }

    /**
     * 查询团队案件信息
     *
     * @param telTeamCasePoolRequest TelTeamCasePoolRequestBase
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    public PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(TelTeamCasePoolRequestBase telTeamCasePoolRequest, UserModel userModel) {
        TeamCaseInfoQueryVo teamCaseInfoQueryVo = modelMapper.map(telTeamCasePoolRequest, TeamCaseInfoQueryVo.class);
        /**
         * SQL 防注入
         */
        StringConvertUtils.mutiAntiInjection(teamCaseInfoQueryVo);

        prepareCaseRequest(telTeamCasePoolRequest, teamCaseInfoQueryVo, userModel);
        //团队案件池不支持该条件
        teamCaseInfoQueryVo.setCollectionAchieve(null);

        /**
         * 数据权限配置
         */
        setDataAuthDeptIds(userModel, teamCaseInfoQueryVo);
        if (CollectionUtils.isEmpty(teamCaseInfoQueryVo.getDeptIds())
                || CollectionUtils.isEmpty(teamCaseInfoQueryVo.getUserIds())) {
            return new PageInfo<>();
        }
        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        boolean isUserTagMiss = CollectionUtils.isEmpty(teamCaseInfoQueryVo.getUserTagCaseNumbers())
                && (StringUtils.isNotEmpty(telTeamCasePoolRequest.getCustTag())
                || !CollectionUtils.isEmpty(telTeamCasePoolRequest.getCustTags()));
        if (isUserTagMiss) {
            return new PageInfo<>();
        }

        // 如果  IsRetainedCase 为true，且 RetainedCases 查询为空，返回空值
        if(null != telTeamCasePoolRequest.getIsRetainedCase() && telTeamCasePoolRequest.getIsRetainedCase() &&
                CollectionUtils.isEmpty(teamCaseInfoQueryVo.getRetainedCases())) return new PageInfo<>();

        PageUtils.pageDivision(telTeamCasePoolRequest.getPage(), telTeamCasePoolRequest.getSize(), teamCaseInfoQueryVo);

        return this.aSynTeamExecuteQuery(teamCaseInfoQueryVo, telTeamCasePoolRequest);

    }

    /**
     * 查询所有案件池的准备工作
     * @param telAllCasePoolRequest
     * @param allCaseInfoQueryVo
     * @param userModel
     */
    private void prepareAllCaseRequest(TelAllCasePoolRequestBase telAllCasePoolRequest,
                                       AllCaseInfoQueryVo allCaseInfoQueryVo, UserModel userModel) {
        List<String> stopCollectionWhiteRuleCode = configs.getAresRuleCodes();
        allCaseInfoQueryVo.setStopCollectionWhiteRuleCode(CollectionUtils.isEmpty(stopCollectionWhiteRuleCode)? null :stopCollectionWhiteRuleCode);

        // 查询是否承诺还款留案案件
        if (telAllCasePoolRequest.getIsRetainedCase() != null){
            List<String> retainedCaseNumbers = ptpRepository.listRetainedCaseNumber();
            if(!CollectionUtils.isEmpty(telAllCasePoolRequest.getCaseNumberList())){
                allCaseInfoQueryVo.getCaseNumberList().removeAll(retainedCaseNumbers);
            }
            allCaseInfoQueryVo.setRetainedCases(retainedCaseNumbers);
        }

        // 逾期状态处理 M0,M1,M2,M3
        if(StringUtils.isNotEmpty(telAllCasePoolRequest.getOverdueStatus())){
            allCaseInfoQueryVo.setOverdueStatus(
                    Arrays.stream(telAllCasePoolRequest.getOverdueStatus().split(",")).collect(Collectors.toList()));
        }

        // 用户标签的处理
        if(StringUtils.isNotEmpty(telAllCasePoolRequest.getCustTag())){
            List<String> caseNumbersFromTag = userTagRepository.queryCaseInfoFromUserTag(allCaseInfoQueryVo);
            allCaseInfoQueryVo.setUserTagCaseNumbers(caseNumbersFromTag);
        }

        setUserModelData(userModel, allCaseInfoQueryVo);
    }

    /**
     * 查询 个人/团队/一个人案件的准备动作
     * @param baseSearchReq caseBaseSearchRequest
     * @param baseCaseInfoQueryVo baseCaseInfoQueryVo
     * @param userModel userModel
     */
    private void prepareCaseRequest(BaseCommonCaseBaseSearchRequest baseSearchReq,
                                    BaseCaseInfoQueryVo baseCaseInfoQueryVo, UserModel userModel) {
        // 最近进线时间
        if (Objects.nonNull(baseSearchReq.getInboundTag()) && Objects.equals(baseSearchReq.getInboundTag(), (byte) 1)){
            String inboundTagDay = constantConfigRepository.queryConstantByParamCache(Constants.inboundTagDay);

            if(StringUtils.isNotEmpty(inboundTagDay)){
                int days = Integer.parseInt(inboundTagDay);
                Date lastInboundDate = DateUtils.subtractDays(new Date(), days);

                baseCaseInfoQueryVo.setLastInboundTime(lastInboundDate);
            }
        }

        /*
          停催code处理，修改为直接查询停催状态参数
         */
        baseCaseInfoQueryVo.setStopCollectionStatus(StringUtils.isBlank(baseSearchReq.getStopCollectionStatus())? "NO" :baseSearchReq.getStopCollectionStatus());

        /*
         * 排序条件的处理
         * 后期需要方法抽出来，目前和 getSortParam 方法相同
         */
        if(!CollectionUtils.isEmpty(baseSearchReq.getSorts())){
            List<String> sorts = baseSearchReq.getSorts();
            ArrayList<String> sortList = new ArrayList<>();

            for (String item: sorts) {
                item = item.replace(",", " ");
                item = item.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
                sortList.add(item);
            }

            baseCaseInfoQueryVo.setSorts(sortList);
        }

        // 查询是否承诺还款留案案件
        if (baseSearchReq.getIsRetainedCase() != null){
            List<String> retainedCaseNumbers = ptpRepository.listRetainedCaseNumber();
            baseCaseInfoQueryVo.setRetainedCases(retainedCaseNumbers);
        }

        /*
         * 逾期状态的处理
         */
        if(StringUtils.isNotEmpty(baseSearchReq.getOverdueStatus())){
            baseCaseInfoQueryVo.setOverdueStatus(
                    Arrays.stream(baseSearchReq.getOverdueStatus().split(",")).collect(Collectors.toList()));
        }

        /*
         * 用户标签的查询
         */
        if (StringUtils.isNotEmpty(baseCaseInfoQueryVo.getCustTag())
                || !CollectionUtils.isEmpty(baseCaseInfoQueryVo.getCustTags())) {
            List<String> caseNumbersFromTag = userTagRepository.queryCaseInfoFromUserTag(baseCaseInfoQueryVo);
            baseCaseInfoQueryVo.setUserTagCaseNumbers(caseNumbersFromTag);
        }

        /*
         * 队列时，对应多个规则码数据处理
         */
        List<String> ruleCodesList = baseCaseInfoQueryVo.getRuleCodes();
        if (!CollectionUtils.isEmpty(ruleCodesList)) {
            List<String> allRuleCodesList = new ArrayList<>();
            ruleCodesList.forEach(ruleCode -> {
                allRuleCodesList.addAll(Arrays.asList(ruleCode.split(Constants.COMMA_EN)));
            });
            baseCaseInfoQueryVo.setRuleCodes(allRuleCodesList);
        }
        setUserModelData(userModel, baseCaseInfoQueryVo);

        // 是否使用案件分案信息扩展表
        baseCaseInfoQueryVo.setUseCaseInfoExt(SearchType.REAL_TIME_OVERDUE_AMOUNT_GREATER_ZERO.getCode().equals(baseCaseInfoQueryVo.getSearchType()));
        //催收达成查询条件需要开关控制 1：打开，0：关闭
        Integer aresUserModelSwitch = switchConfigs.getAresUserModelSwitch();
        if(0 == aresUserModelSwitch){
            //判断是否有催收达成查询条件
            baseCaseInfoQueryVo.setCollectionAchieve(null);
        }
        // 是否使用案件分案信息扩展表
        baseCaseInfoQueryVo.setUseCaseInfoRecordExt(StringUtils.isNotBlank(baseCaseInfoQueryVo.getPtpCode()) || StringUtils.isNotBlank(baseCaseInfoQueryVo.getCaseRemark()));
    }

    /**
     * 根据案件号查询承诺还款留案案件标识
     *
     * @param isRetainedCase 是否查询承诺还款留案案件
     * @param caseNumbers 案件号列表
     * @return 案件号-是否承诺还款留案案件映射
     */
    public Map<String, Boolean> listRetainedFlag(Boolean isRetainedCase, List<String> caseNumbers) {
        if (CollectionUtils.isEmpty(caseNumbers)) {
            return Maps.newHashMap();
        }
        if (isRetainedCase != null) {
            return caseNumbers.stream().distinct().collect(Collectors.toMap(caseNumber -> caseNumber, caseNumber -> isRetainedCase));
        } else {
            Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
            List<CasePtpCheckRecord> casePtpCheckRecords = ptpRepository.findByCaseNumberIn(caseNumbers);
            // key为caseNumber,value为checkAt
            Map<String, Date> map = casePtpCheckRecords.stream()
                    .collect(Collectors.toMap(CasePtpCheckRecord::getCaseNumber,
                            CasePtpCheckRecord::getCheckAt,
                            (oldValue, newValue) -> oldValue.before(newValue) ? newValue : oldValue));
            // key 为caseNumber,value为ture or false
            return caseNumbers.stream().distinct().collect(Collectors.toMap(caseNumber -> caseNumber,
                    caseNumber -> map.get(caseNumber) != null && (currentDate.equals(map.get(caseNumber)) || map.get(caseNumber).after(currentDate))
            ));
        }
    }

    /**
     * 异步执行全部案件查询
     * @param allCaseInfoQueryVo 查询全部案件条件
     * @param allCasePoolRequestBase 分页请求参数
     * @return 分页全部案件池响应
     */
    private PageInfo<TelAllCasePoolResponse> aSynAllExecuteQuery(AllCaseInfoQueryVo allCaseInfoQueryVo, TelAllCasePoolRequestBase allCasePoolRequestBase){
        // 模糊查询
        StringConvertUtils.mutiAntiInjection(allCaseInfoQueryVo);

        CompletableFuture<Long> countAsync = CompletableFuture.supplyAsync(() -> {
            Long count = caseInfoRecordRepository.queryAllCaseCount(allCaseInfoQueryVo);
            return count;
        }, queryCaseTaskExecutor);

        CompletableFuture<List<TelAllCasePoolResponse>> queryAsync = CompletableFuture.supplyAsync(() -> {
            List<TelAllCasePoolResponse> responses = caseInfoRecordRepository.queryAllCaseByCondition(allCaseInfoQueryVo);
            return responses;
        }, queryCaseTaskExecutor);

        try {
            CompletableFuture.allOf(countAsync, queryAsync).get(60, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new CjjClientException(500, "执行查询全部案件SQL查询语句超时，超过60秒!", e);
        }

        Long caseCount = null;
        List<TelAllCasePoolResponse> responses = null;
        try {
            caseCount = countAsync.get();
            responses = queryAsync.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }

        List<String> caseNumberList = responses.stream().map(CaseInfoResponse::getCaseNumber).collect(Collectors.toList());
        Map<String, Boolean> retainedFlagMap = listRetainedFlag(allCasePoolRequestBase.getIsRetainedCase(), caseNumberList);
        responses.forEach(item->{
            item.setPtpRetainedCaseFlag(retainedFlagMap.get(item.getCaseNumber()));
        });

        PageInfo<TelAllCasePoolResponse> responsePageInfo = new PageInfo<>(responses);
        responsePageInfo.setTotal(caseCount);
        responsePageInfo.setPages((int) (caseCount/allCasePoolRequestBase.getSize()));
        responsePageInfo.setPageSize(allCasePoolRequestBase.getSize());

        return responsePageInfo;
    }

    /**
     * 电催全部案件池-Es查询
     *
     * @param allCaseInfoQueryVo allCaseInfoQueryVo
     * @return PageInfo<TelAllCasePoolResponse>
     */
    private PageInfo<TelAllCasePoolResponse> queryAllCaseInfoFromEs(AllCaseInfoQueryVo allCaseInfoQueryVo) {
        // 组装查询条件
        BoolQueryBuilder boolQueryBuilder = this.assembleTelAllCaseQuery(allCaseInfoQueryVo);
        if (boolQueryBuilder == null) {
            return new PageInfo<>();
        }
        // 构建查询
        NativeSearchQuery nativeSearchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        // 查询ES
        ElasticsearchRestTemplate elasticsearchRestTemplate = esClientManager.elasticRestTemplate(esClusterName);
        // 统计总数
        long total = elasticsearchRestTemplate.count(nativeSearchQuery, EsCaseInfo.class);
        if (total == 0) {
            return new PageInfo<>();
        }
        // 分页查询
        int page = allCaseInfoQueryVo.getPage();
        int size = allCaseInfoQueryVo.getSize();
        PageRequest pageRequest = PageRequest.of(page, size);
        nativeSearchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(pageRequest)
                .build();
        SearchHits<EsCaseInfo> searchHits = elasticsearchRestTemplate.search(nativeSearchQuery, EsCaseInfo.class);
        // 组装响应
        List<TelAllCasePoolResponse> respList = this.assembleSynthesizeCaseResp(allCaseInfoQueryVo, searchHits);
        // 返回
        PageInfo<TelAllCasePoolResponse> responsePageInfo = new PageInfo<>(respList);
        responsePageInfo.setTotal(total);
        responsePageInfo.setPages((int) (total / size));
        responsePageInfo.setPageSize(size);
        return responsePageInfo;
    }

    /**
     * 异步执行团队案件查询
     * @param teamCaseInfoQueryVo 团队案件池数据库查询VO
     * @param teamCasePoolRequestBase 团队案件池查询请求
     * @return 分页团队案件池响应
     */
    private PageInfo<TelTeamCasePoolResponse> aSynTeamExecuteQuery(TeamCaseInfoQueryVo teamCaseInfoQueryVo, TelTeamCasePoolRequestBase teamCasePoolRequestBase){
        // 异步查询团队案件总数
        CompletableFuture<Long> countAsync = CompletableFuture.supplyAsync(() -> caseInfoRecordRepository.queryTeamCaseCount(teamCaseInfoQueryVo), queryCaseTaskExecutor);

        // 异步查询团队案件池案件
        CompletableFuture<List<TelTeamCasePoolResponse>> queryAsync = CompletableFuture.supplyAsync(() -> caseInfoRecordRepository.queryTeamCaseByCondition(teamCaseInfoQueryVo), queryCaseTaskExecutor);

        try {
            CompletableFuture.allOf(countAsync, queryAsync).get(60, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new CjjClientException(500, "执行查询团队案件池案件SQL查询语句超时，超过60秒!", e);
        }

        Long caseCount = null;
        List<TelTeamCasePoolResponse> responses = null;
        try {
            caseCount = countAsync.get();
            responses = queryAsync.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }

        List<String> caseNumberList = responses.stream().map(CaseInfoResponse::getCaseNumber).collect(Collectors.toList());
        Map<String, Boolean> retainedFlagMap = listRetainedFlag(teamCasePoolRequestBase.getIsRetainedCase(), caseNumberList);
        responses.forEach(item->{
            item.setPtpRetainedCaseFlag(retainedFlagMap.get(item.getCaseNumber()));
        });

        PageInfo<TelTeamCasePoolResponse> responsePageInfo = new PageInfo<>(responses);
        responsePageInfo.setTotal(caseCount);
        responsePageInfo.setPages((int) (caseCount/teamCasePoolRequestBase.getSize()));
        responsePageInfo.setPageSize(teamCasePoolRequestBase.getSize());

        return responsePageInfo;
    }

    /**
     * 构建电催-全部案件池返回
     *
     * @param allCaseInfoQueryVo allCaseInfoQueryVo
     * @param searchHits         searchHits
     * @return List<TelAllCasePoolResponse>
     */
    private List<TelAllCasePoolResponse> assembleSynthesizeCaseResp(AllCaseInfoQueryVo allCaseInfoQueryVo,
                                                                    SearchHits<EsCaseInfo> searchHits) {
        List<SearchHit<EsCaseInfo>> searchHitList = searchHits.getSearchHits();
        if (CollectionUtils.isEmpty(searchHitList)) {
            return Collections.emptyList();
        }
        List<String> caseNumberList = new ArrayList<>();
        // 转换结果
        List<TelAllCasePoolResponse> respList = searchHits.getSearchHits().stream()
                .map(esCaseInfoSearchHit -> {
                    EsCaseInfo esCaseInfo = esCaseInfoSearchHit.getContent();
                    // 客户号
                    caseNumberList.add(esCaseInfo.getCaseNumber());
                    // 转换对象
                    return this.assembleTelAllCasePoolResponse(esCaseInfo);
                }).collect(Collectors.toList());
        // 补充
        // 查询承诺还款留案案件标识
        Boolean isRetainedCase = allCaseInfoQueryVo.getIsRetainedCase();
        Map<String, Boolean> retainedFlagMap = this.listRetainedFlag(isRetainedCase, caseNumberList);
        // 补充承诺还款留案案件标识
        respList.forEach(item -> item.setPtpRetainedCaseFlag(retainedFlagMap.get(item.getCaseNumber())));
        return respList;
    }

    /**
     * 构建电催-全部案件池查询条件
     *
     * @param queryVo queryVo
     * @return BoolQueryBuilder
     */
    private BoolQueryBuilder assembleTelAllCaseQuery(AllCaseInfoQueryVo queryVo) {
        // 构建ES BoolQuery
        BoolQueryBuilder boolQuery = new BoolQueryBuilder();

        // 合并caseNumber
        Set<String> allCaseNumberSet = new HashSet<>();
        // 客户号
        String caseNumber = queryVo.getCaseNumber();
        if (StringUtils.isNotBlank(caseNumber)) {
            allCaseNumberSet.add(caseNumber);
        }
        // 客户号[批量]
        List<String> caseNumberList = queryVo.getCaseNumberList();
        if (CollectionUtils.isNotEmpty(caseNumberList)) {
            if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                allCaseNumberSet.addAll(caseNumberList);
            } else {
                // 取交集
                allCaseNumberSet.retainAll(caseNumberList);
                if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                    return null;
                }
            }
        }
        // 客户标签
        List<String> userTagCaseNumberList = queryVo.getUserTagCaseNumbers();
        if (CollectionUtils.isNotEmpty(userTagCaseNumberList)) {
            if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                allCaseNumberSet.addAll(userTagCaseNumberList);
            } else {
                // 取交集
                allCaseNumberSet.retainAll(userTagCaseNumberList);
                if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                    return null;
                }
            }
        }
        // 承若还款留案案件
        Boolean isRetainedCase = queryVo.getIsRetainedCase();
        if (isRetainedCase != null) {
            List<String> retainedCases = queryVo.getRetainedCases();
            if (isRetainedCase) {
                if (CollectionUtils.isNotEmpty(allCaseNumberSet)) {
                    // 取交集
                    allCaseNumberSet.retainAll(retainedCases);
                    if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                        return null;
                    }
                    boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", caseNumberList));
                }
                boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", retainedCases));
            } else {
                boolQuery.mustNot(QueryBuilders.termsQuery("caseNumber.keyword", retainedCases));
            }
        } else {
            if (CollectionUtils.isNotEmpty(allCaseNumberSet)) {
                boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", allCaseNumberSet));
            }
        }
        // 客户姓名
        String customerName = queryVo.getCustomerName();
        if (StringUtils.isNotBlank(customerName)) {
            boolQuery.must(QueryBuilders.matchPhraseQuery("customerName", customerName));
        }
        // uid
        String uid = queryVo.getUid();
        if (StringUtils.isNotBlank(uid)) {
            boolQuery.must(QueryBuilders.termsQuery("uid.keyword", uid));
        } else {
            List<String> uidList = queryVo.getUidList();
            if (CollectionUtils.isNotEmpty(uidList)) {
                boolQuery.must(QueryBuilders.termsQuery("uid.keyword", uidList));
            }
        }
        // 规则名称
        String ruleName = queryVo.getRuleName();
        if (StringUtils.isNotBlank(ruleName)) {
            boolQuery.must(QueryBuilders.matchPhraseQuery("ruleName", ruleName));
        }
        // 逾期天数
        Integer overdueDaysMin = queryVo.getOverdueDaysMin();
        if (overdueDaysMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("overdueDays").gte(overdueDaysMin));
        }
        Integer overdueDaysMax = queryVo.getOverdueDaysMax();
        if (overdueDaysMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("overdueDays").lte(overdueDaysMax));
        }
        // 逾期阶段
        List<String> overdueStatusList = queryVo.getOverdueStatus();
        if (CollectionUtils.isNotEmpty(overdueStatusList)) {
            boolQuery.must(QueryBuilders.termsQuery("overdueStatus.keyword", overdueStatusList));
        }
        // 逾期总金额
        BigDecimal overMoneyMin = queryVo.getOverMoneyMin();
        if (overMoneyMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalOverdueAmount").gte(overMoneyMin));
        }
        BigDecimal overMoneyMax = queryVo.getOverMoneyMax();
        if (overMoneyMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalOverdueAmount").lte(overMoneyMax));
        }
        // 总欠款金额
        BigDecimal totalUnpaidAmountMin = queryVo.getTotalUnpaidAmountMin();
        if (totalUnpaidAmountMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalUnpaidAmount").gte(totalUnpaidAmountMin));
        }
        BigDecimal totalUnpaidAmountMax = queryVo.getTotalUnpaidAmountMax();
        if (totalUnpaidAmountMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalUnpaidAmount").lte(totalUnpaidAmountMax));
        }
        // 案件状态
        String collectionStatus = queryVo.getCollectionStatus();
        if (StringUtils.isNotBlank(collectionStatus)) {
            boolQuery.must(QueryBuilders.termQuery("collectionStatus.keyword", collectionStatus));
        }
        // 留存到期日期
        Date caseExpireDateStart = queryVo.getCaseExpireDateStart();
        if (caseExpireDateStart != null) {
            boolQuery.must(QueryBuilders.rangeQuery("caseExpireDate")
                    .gte(DateUtils.convert2Str(caseExpireDateStart, DateUtils.YMD2)));
        }
        Date caseExpireDateEnd = queryVo.getCaseExpireDateEnd();
        if (caseExpireDateEnd != null) {
            boolQuery.must(QueryBuilders.rangeQuery("caseExpireDate")
                    .lte(DateUtils.convert2Str(caseExpireDateEnd, DateUtils.YMD2)));
        }
        // 催收员
        String currentCollectorRealName = queryVo.getCurrentCollectorRealName();
        if (StringUtils.isNotBlank(currentCollectorRealName)) {
            boolQuery.must(QueryBuilders.prefixQuery("currentCollectorRealName.keyword", currentCollectorRealName));
        }
        // 协催催收员
        String assistCollectorRealName = queryVo.getAssistCollectorRealName();
        if (StringUtils.isNotBlank(assistCollectorRealName)) {
            boolQuery.must(QueryBuilders.prefixQuery("assistCollectorRealName.keyword", assistCollectorRealName));
        }
        // 协催到期日期
        Date assistCaseExpireDateStart = queryVo.getAssistCaseExpireDateStart();
        if (assistCaseExpireDateStart != null) {
            boolQuery.must(QueryBuilders.rangeQuery("assistCaseExpireDate")
                    .gte(assistCaseExpireDateStart));
        }
        Date assistCaseExpireDateEnd = queryVo.getAssistCaseExpireDateEnd();
        if (assistCaseExpireDateEnd != null) {
            boolQuery.must(QueryBuilders.rangeQuery("assistCaseExpireDate")
                    .lte(assistCaseExpireDateEnd));
        }
        // API标识
        String apiCustomer = queryVo.getApiCustomer();
        if (StringUtils.isNotBlank(apiCustomer)) {
            boolQuery.must(QueryBuilders.matchPhraseQuery("apiCustomer", apiCustomer));
        }
        // 分案时间
        Date distributeTimeStart = queryVo.getDistributeTimeStart();
        if (distributeTimeStart != null) {
            boolQuery.must(QueryBuilders.rangeQuery("distributeTime")
                    .gte(distributeTimeStart));
        }
        Date distributeTimeEnd = queryVo.getDistributeTimeEnd();
        if (distributeTimeEnd != null) {
            boolQuery.must(QueryBuilders.rangeQuery("distributeTime")
                    .lte(distributeTimeEnd));
        }
        // 最近电话码时间
        Date latelyFollowupTimeStart = queryVo.getLatelyFollowupTimeStart();
        if (latelyFollowupTimeStart != null) {
            boolQuery.must(QueryBuilders.rangeQuery("latelyFollowupTime")
                    .gte(latelyFollowupTimeStart));
        }
        Date latelyFollowupTimeEnd = queryVo.getLatelyFollowupTimeEnd();
        if (latelyFollowupTimeEnd != null) {
            boolQuery.must(QueryBuilders.rangeQuery("latelyFollowupTime")
                    .lte(latelyFollowupTimeEnd));
        }
        // 当日跟进状态
        String followupStatus = queryVo.getFollowupStatus();
        if (StringUtils.isNotBlank(followupStatus)) {
            boolQuery.must(QueryBuilders.termQuery("followupStatus.keyword", followupStatus));
        }

        // 默认
        // 限制电催
        BoolQueryBuilder telInnerOrBool = QueryBuilders.boolQuery();
        telInnerOrBool.should(QueryBuilders.termsQuery("ruleCategory.keyword", "TEL", "AI", "FORECAST"));
        telInnerOrBool.should(QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery("ruleCode")));
        telInnerOrBool.minimumShouldMatch(1);
        boolQuery.must(telInnerOrBool);
        // 限制停催规则码
        BoolQueryBuilder stopInnerOrBool = QueryBuilders.boolQuery();
        stopInnerOrBool.should(QueryBuilders.termQuery("stopCollectionStatus.keyword", "NO"));
        List<String> stopCollectionWhiteRuleCode = queryVo.getStopCollectionWhiteRuleCode();
        if (CollectionUtils.isNotEmpty(stopCollectionWhiteRuleCode)) {
            stopInnerOrBool.should(QueryBuilders.termsQuery("ruleCode.keyword", stopCollectionWhiteRuleCode));
        }
        stopInnerOrBool.minimumShouldMatch(1);
        boolQuery.must(stopInnerOrBool);

        // 租户限制
        String tenantCode = queryVo.getTenantCode();
        boolQuery.must(QueryBuilders.termQuery("tenantCode.keyword", tenantCode));
        return boolQuery;
    }

    /**
     * 组装全部案件池
     *
     * @param esCaseInfo esCaseInfo
     * @return TelAllCasePoolResponse
     */
    private TelAllCasePoolResponse assembleTelAllCasePoolResponse(EsCaseInfo esCaseInfo) {
        TelAllCasePoolResponse telAllCasePoolResponse = new TelAllCasePoolResponse();
        telAllCasePoolResponse.setCaseNumber(esCaseInfo.getCaseNumber());
        telAllCasePoolResponse.setUid(esCaseInfo.getUid());
        telAllCasePoolResponse.setCustomerName(esCaseInfo.getCustomerName());
        telAllCasePoolResponse.setRuleName(esCaseInfo.getRuleName());
        if (esCaseInfo.getOverdueDays() != null) {
            telAllCasePoolResponse.setOverdueDays(esCaseInfo.getOverdueDays().intValue());
        }
        telAllCasePoolResponse.setOverdueStatus(esCaseInfo.getOverdueStatus());
        telAllCasePoolResponse.setTotalOverdueAmount(esCaseInfo.getTotalOverdueAmount());
        telAllCasePoolResponse.setTotalUnpaidAmount(esCaseInfo.getTotalUnpaidAmount());
        telAllCasePoolResponse.setTotalUnpaidPrincipal(esCaseInfo.getTotalUnpaidPrincipal());
        telAllCasePoolResponse.setOutsourceName(esCaseInfo.getOutsourceName());
        telAllCasePoolResponse.setAllocatedStatus(esCaseInfo.getAllocatedStatus());
        if (esCaseInfo.getLatelyFollowupTime() != null) {
            telAllCasePoolResponse.setLatelyFollowupTime(Date.from(esCaseInfo.getLatelyFollowupTime()));
        }
        telAllCasePoolResponse.setPhoneCode(esCaseInfo.getPhoneCode());
        telAllCasePoolResponse.setFollowupStatus(esCaseInfo.getFollowupStatus());
        if (esCaseInfo.getOverDate() != null) {
            telAllCasePoolResponse.setOverDate(Date.from(esCaseInfo.getOverDate().atStartOfDay(ZoneOffset.UTC).toInstant()));
        }
        telAllCasePoolResponse.setApiCustomer(esCaseInfo.getApiCustomer());
        telAllCasePoolResponse.setApiChannelList(esCaseInfo.getApiChannelList());
        telAllCasePoolResponse.setAssistCaseExpireDate(esCaseInfo.getAssistCaseExpireDate());
        if (esCaseInfo.getCaseExpireDate() != null) {
            telAllCasePoolResponse.setCaseExpireDate(DateTimeFormatter.ISO_LOCAL_DATE.format(esCaseInfo.getCaseExpireDate()));
        }
        telAllCasePoolResponse.setCurrentCollectorRealName(esCaseInfo.getCurrentCollectorRealName());
        telAllCasePoolResponse.setAssistCollectorRealName(esCaseInfo.getAssistCollectorRealName());
        telAllCasePoolResponse.setCollectionStatus(esCaseInfo.getCollectionStatus());
        telAllCasePoolResponse.setDistributeTime(esCaseInfo.getDistributeTime());
        telAllCasePoolResponse.setTodayMoney(esCaseInfo.getTodayMoney());
        return telAllCasePoolResponse;
    }

}
