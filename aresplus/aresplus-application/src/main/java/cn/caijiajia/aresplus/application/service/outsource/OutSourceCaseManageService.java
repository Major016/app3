package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.OutSourceConverter;
import cn.caijiajia.aresplus.application.converter.UserModelConverter;
import cn.caijiajia.aresplus.application.repository.caseinfo.UserTagRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.outsource.OutsourceCustomerRepository;
import cn.caijiajia.aresplus.application.repository.outsource.OutsourceRepository;
import cn.caijiajia.aresplus.application.service.AbstractBaseCaseInfoService;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.PageUtils;
import cn.caijiajia.aresplus.application.utils.SortMapper;
import cn.caijiajia.aresplus.application.utils.StringConvertUtils;
import cn.caijiajia.aresplus.domain.bo.caseinfo.NextCasePoolResultBo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.Attribute;
import cn.caijiajia.aresplus.dto.enums.DataAuthType;
import cn.caijiajia.aresplus.dto.enums.PoolType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.ConstantConfig;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class OutSourceCaseManageService extends AbstractBaseCaseInfoService {

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private UserTagRepository userTagRepository;

    @Resource
    private OutsourceRepository outsourceRepository;

    @Resource
    private Executor queryCaseTaskExecutor;

    @Resource
    private OutsourceCustomerRepository outsourceCustomerRepository;

    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;

    @Resource
    private OutSourceConverter outSourceConverter;

    @Resource
    private UserModelConverter userModelConverter;

    @Resource
    private SwitchConfigs switchConfigs;

    /**
     * 查询下一条案件
     *
     * @param casePoolRequest 请求体
     * @return Map
     */
    public Map<String, Object> queryOutsourceNextCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest) {
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(casePoolRequest.getUserModel());
        return this.queryOutsourceNextCaseInfo(casePoolRequest, userModel);
    }

    /**
     * 查询下一条案件
     * @param casePoolRequest casePoolRequest
     * @param userModel userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> queryOutsourceNextCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest, UserModel userModel){
        Map<String, Object> message = new HashMap<>();
        OutsourceQueryVo queryVo = modelMapper.map(casePoolRequest, OutsourceQueryVo.class);

        /*
         * SQL 防注入
         */
        StringConvertUtils.outSourceAntiInjection(queryVo);

        prepareCaseRequest(casePoolRequest, queryVo, userModel);

        int type = queryVo.getType();
        if (PoolType.TEAM.getCode() == type) {
            queryVo.setCollectionAchieve(null);
        }

        boolean ifCaseExists = outsourceRepository.queryIfCaseExists(queryVo);

        if(!ifCaseExists){
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        if(StringUtils.isNotEmpty(casePoolRequest.getCustTag() ) &&
                CollectionUtils.isEmpty(queryVo.getUserTagCaseNumbers())){
            message.put("result", "202");
            message.put("description", "该案件已不在查询结果内！");
            return message;
        }

        /*
         * 新增权限校验
         */
        if (null != userModel.getIsAdmin() && userModel.getIsAdmin() == 1) {
            List<Long> subDepartmentsId = userModel.getDataAuthDeptIds() == null ? queryVo.getDeptIds() : userModel.getDataAuthDeptIds();
            queryVo.setDeptIds(subDepartmentsId);
        }

        List<NextCasePoolResultBo> nextCasePoolResultBos = outsourceRepository.queryNextCaseNumberByCondition(queryVo);
        int currentIndex = casePoolRequest.getPage() * casePoolRequest.getSize()
                + casePoolRequest.getIndex();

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
     * @param casePoolRequest 请求体
     * @return PageInfo
     */
    public PageInfo<OutsourceCaseInfoResponse> queryOutsourcePersonalCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest) {
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(casePoolRequest.getUserModel());
        return this.queryOutsourcePersonalCaseInfo(casePoolRequest, userModel);
    }

    /**
     * 查询个人案件池详情
     *
     * @param casePoolRequest 请求体
     * @param userModel userModel
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    public PageInfo<OutsourceCaseInfoResponse> queryOutsourcePersonalCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest, UserModel userModel) {
        OutsourceQueryVo outsourceQueryVo = modelMapper.map(casePoolRequest, OutsourceQueryVo.class);

        /*
         * SQL 防注入
         */
        StringConvertUtils.outSourceAntiInjection(outsourceQueryVo);

        // 构造请求体
        prepareCaseRequest(casePoolRequest, outsourceQueryVo, userModel);

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        if(StringUtils.isNotEmpty(casePoolRequest.getCustTag() ) &&
                CollectionUtils.isEmpty(outsourceQueryVo.getUserTagCaseNumbers())) return new PageInfo<>();

        /*
         * warning!!!
         * 使用 PageHelper 在分页后需要立即封装数据，不能做任何其他额外的操作
         * 使用 PageHelper 需要额外注意，此处发生过生产问题
         */
        Page<Object> page = PageHelper.startPage(casePoolRequest.getPage() + 1, casePoolRequest.getSize());
        List<OutsourceCaseInfoResponse> responses =
                outsourceRepository.queryPersonalCaseByCondition(outsourceQueryVo);

        if (!responses.isEmpty()){
            responses.stream().forEach(batchNoRecord ->{
                batchNoRecord.setHandLevel(constantConfigRepository.findParamNameByCode(batchNoRecord.getHandLevel()));
            });
        }
        PageInfo<OutsourceCaseInfoResponse> pageInfo = new PageInfo<>(responses);
        pageInfo.setTotal(page.getTotal());
        pageInfo.setPageSize(page.getPageSize());
        pageInfo.setPages(page.getPages());
        pageInfo.setPageNum(page.getPageNum());

        return pageInfo;
    }

    /**
     * 查询全部案件池详情
     *
     * @param casePoolRequest casePoolRequest
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    public PageInfo<OutsourceCaseInfoResponse> queryAllCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest, UserModel userModel) {
        OutsourceQueryVo outsourceQueryVo = modelMapper.map(casePoolRequest, OutsourceQueryVo.class);

        /*
         * SQL 防注入
         */
        StringConvertUtils.outSourceAntiInjection(outsourceQueryVo);

        // 构造请求体
        prepareCaseRequest(casePoolRequest, outsourceQueryVo, userModel);

        /*
         * 委外全部案件池权限校验
         */
        outsourceDataAuth(userModel, outsourceQueryVo);

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        if(StringUtils.isNotEmpty(casePoolRequest.getCustTag() ) &&
                CollectionUtils.isEmpty(outsourceQueryVo.getUserTagCaseNumbers())) return new PageInfo<>();

        /*
         * 全部案件池排序可能会存在多个表相同字段的情况，需要消歧义
         */
        outsourceQueryVo.setSorts(SortMapper.convertOutsourceSortParam(outsourceQueryVo.getSorts()));

        /*
         * 执行分页设置
         */
        PageUtils.pageDivision(casePoolRequest.getPage(), casePoolRequest.getSize(), outsourceQueryVo);

        /*
         * 异步执行查询
         */
        return aSynAllExecuteQuery(outsourceQueryVo, casePoolRequest);
    }

    /**
     * 查询团队案件池详情
     *
     * @param casePoolRequest casePoolRequest
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    public PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest) {
        //现在不在直接用token获取userModel，而是数据直接传输
        UserModel userModel = userModelConverter.toUserModel(casePoolRequest.getUserModel());
        return this.queryTeamCaseInfo(casePoolRequest, userModel);
    }

    public PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(BaseOutSourceCasePoolRequest casePoolRequest, UserModel userModel) {
        // 转换
        OutsourceQueryVo outsourceQueryVo = outSourceConverter.toOutsourceQueryVo(casePoolRequest);
        /*
         * true默认条件查询，false有别的条件查询；已废弃
         */
        outsourceQueryVo.setIsDefaultQuery(false);
        outsourceQueryVo.setUserIds(userModel.getDeptAllUserId());
        /*
         * SQL 防注入
         */
        StringConvertUtils.outSourceAntiInjection(outsourceQueryVo);

        prepareCaseRequest(casePoolRequest, outsourceQueryVo, userModel);

        /*
         * 团队案件池不需要催收达成
         */
        outsourceQueryVo.setCollectionAchieve(null);

        /*
         * 新增权限校验
         */
        if (null != userModel.getIsAdmin() && userModel.getIsAdmin() == 1) {
            List<Long> subDepartmentsId = userModel.getDataAuthDeptIds();
            outsourceQueryVo.setDeptIds(subDepartmentsId);
        }else{
            return new PageInfo<>();
        }

        // 如果 userTag 不为空，且 userTagCaseNumber 查询为空，返回空值
        if(StringUtils.isNotEmpty(casePoolRequest.getCustTag() ) &&
                CollectionUtils.isEmpty(outsourceQueryVo.getUserTagCaseNumbers())) return new PageInfo<>();

        PageUtils.pageDivision(casePoolRequest.getPage(), casePoolRequest.getSize(), outsourceQueryVo);

        return aSynTeamExecuteQuery(outsourceQueryVo, casePoolRequest);

    }

    /**
     * c
     * @param caseBaseSearchRequest caseBaseSearchRequest
     * @param outsourceQueryVo outsourceQueryVo
     * @param userModel userModel
     */
    private void prepareCaseRequest(BaseOutSourceCasePoolRequest caseBaseSearchRequest,
                                    OutsourceQueryVo outsourceQueryVo, UserModel userModel) {
        // 属性：协催，有无协催：无
        if (Attribute.HELP.name().equals(caseBaseSearchRequest.getAttribute())
                && CommonFlag.NO.name().equals(caseBaseSearchRequest.getAssistCollectorFlag())) {
            // 条件冲突，返回空
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请勿同时选中属性：协催，有无协催：无！");
        }

        // 最近进线时间
        if (Objects.nonNull(caseBaseSearchRequest.getInboundTag()) && Objects.equals(caseBaseSearchRequest.getInboundTag(), (byte) 1)){
            String inboundTagDay = constantConfigRepository.queryConstantByParamCache(Constants.inboundTagDay);

            if(StringUtils.isNotEmpty(inboundTagDay)){
                int days = Integer.parseInt(inboundTagDay);
                Date lastInboundDate = DateUtils.subtractDays(new Date(), days);
                outsourceQueryVo.setLastInboundTime(lastInboundDate);
            }
        }

        // 处理多个批次号的输入项
        String batchNo = caseBaseSearchRequest.getBatchNo();
        if(StringUtils.isNotEmpty(batchNo) && batchNo.contains(",")){
            List<String> stringList = Arrays.stream(batchNo.split(","))
                    .map(String::trim).collect(Collectors.toList());
            outsourceQueryVo.setBatchNoList(stringList);
            outsourceQueryVo.setBatchNo(null);
        }

        getSortParam(caseBaseSearchRequest, outsourceQueryVo);

        /*
         * 逾期状态的处理
         */
        if(StringUtils.isNotEmpty(caseBaseSearchRequest.getOverdueStatus())){
            outsourceQueryVo.setOverdueStatus(
                    Arrays.stream(caseBaseSearchRequest.getOverdueStatus().split(",")).collect(Collectors.toList()));
        }

        /*
         * 用户标签的查询
         */
        if(StringUtils.isNotEmpty(outsourceQueryVo.getCustTag())){
            List<String> caseNumbersFromTag = userTagRepository.queryCaseInfoFromUserTag(outsourceQueryVo);
            outsourceQueryVo.setUserTagCaseNumbers(caseNumbersFromTag);
        }

        setUserModelData(userModel, outsourceQueryVo);

        //催收达成查询条件需要开关控制 1：打开，0：关闭
        Integer aresUserModelSwitch = switchConfigs.getAresUserModelSwitch();
        if(0 == aresUserModelSwitch){
            //判断是否有催收达成查询条件
            outsourceQueryVo.setCollectionAchieve(null);
        }

        // 停催code处理，修改为直接查询停催状态参数
        outsourceQueryVo.setStopCollectionStatus(StringUtils.isBlank(outsourceQueryVo.getStopCollectionStatus())? "NO" :outsourceQueryVo.getStopCollectionStatus());
    }

    /**
     * 委外全部案件，新增数据校验
     * @param userModel userModel
     * @param outsourceQueryVo outsourceQueryVo
     */
    private void outsourceDataAuth(UserModel userModel, OutsourceQueryVo outsourceQueryVo) {
        if (null != userModel.getIsAdmin() && userModel.getIsAdmin() == 1) {
            List<Long> subDepartmentsId = userModel.getDataAuthDeptIds() == null ? outsourceQueryVo.getDeptIds() : userModel.getDataAuthDeptIds();
            outsourceQueryVo.setDeptIds(subDepartmentsId);
        }

        if (userRoleDataAuthService.isDataAuthAll(userModel)) {
            outsourceQueryVo.setDataAuth(DataAuthType.ALL.name());
        } else if (userRoleDataAuthService.isDataAuthDepartment(userModel)) {
            outsourceQueryVo.setDataAuth(DataAuthType.DEPARTMENT.name());
            List<Long> deptIdList = userRoleDataAuthService.getLimitDeptIdByDataAuth(userModel);
            outsourceQueryVo.setDeptIds(deptIdList);
        } else if (userRoleDataAuthService.isDataAuthSelf(userModel)) {
            outsourceQueryVo.setDataAuth(DataAuthType.SELF.name());
        }
    }

    private PageInfo<OutsourceCaseInfoResponse> aSynAllExecuteQuery(OutsourceQueryVo outsourceQueryVo, BaseOutSourceCasePoolRequest poolRequest){
        CompletableFuture<Long> countAsync = CompletableFuture.supplyAsync(() -> outsourceCustomerRepository.queryAllCaseCount(outsourceQueryVo), queryCaseTaskExecutor);

        CompletableFuture<List<OutsourceCaseInfoResponse>> queryAsync = CompletableFuture.supplyAsync(() -> outsourceCustomerRepository.queryAllCaseByCondition(outsourceQueryVo), queryCaseTaskExecutor);

        try {
            CompletableFuture.allOf(countAsync, queryAsync).get(60, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new CjjClientException(HttpStatus.SC_INTERNAL_SERVER_ERROR, "执行查询全部案件SQL查询语句超时，超过60秒!", e);
        }

        Long caseCount = null;
        List<OutsourceCaseInfoResponse> responses = null;
        try {
            caseCount = countAsync.get();
            responses = queryAsync.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }

        if (!responses.isEmpty()){
            responses.stream().forEach(batchNoRecord ->{
                batchNoRecord.setHandLevel(constantConfigRepository.findParamNameByCode(batchNoRecord.getHandLevel()));
            });
        }

        PageInfo<OutsourceCaseInfoResponse> responsePageInfo = new PageInfo<>(responses);
        responsePageInfo.setTotal(caseCount);
        responsePageInfo.setPages((int) (caseCount/poolRequest.getSize()));
        responsePageInfo.setPageSize(poolRequest.getSize());

        return responsePageInfo;
    }

    private PageInfo<OutsourceCaseInfoResponse> aSynTeamExecuteQuery(OutsourceQueryVo outsourceQueryVo, BaseOutSourceCasePoolRequest poolRequest){
        CompletableFuture<Long> countAsync = CompletableFuture.supplyAsync(() -> {
            return outsourceRepository.queryTeamCaseCount(outsourceQueryVo);
        }, queryCaseTaskExecutor);

        CompletableFuture<List<OutsourceCaseInfoResponse>> queryAsync = CompletableFuture.supplyAsync(() -> {
            return outsourceRepository.queryTeamCaseByCondition(outsourceQueryVo);
        }, queryCaseTaskExecutor);

        try {
            CompletableFuture.allOf(countAsync, queryAsync).get(60, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new CjjClientException(500, "执行查询全部案件SQL查询语句超时，超过60秒!", e);
        }

        Long caseCount = null;
        List<OutsourceCaseInfoResponse> responses = null;
        try {
            caseCount = countAsync.get();
            responses = queryAsync.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }

        if (!responses.isEmpty()){
            Set<String> handLevel = responses.stream().filter(req-> req.getHandLevel()!=null).map(OutsourceCaseInfoResponse::getHandLevel).collect(Collectors.toSet());
            if(!CollectionUtils.isEmpty(handLevel)){


                List<String> handLevelList= new ArrayList<>(handLevel);
                List<ConstantConfig> constantConfigList = constantConfigRepository.findByParamCodeList(handLevelList);
                if(!CollectionUtils.isEmpty(constantConfigList)){
                    Map<String,String> constantConfigMap = constantConfigList.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
                    responses.stream().forEach(batchNoRecord ->{
                        batchNoRecord.setHandLevel(constantConfigMap.get(batchNoRecord.getHandLevel()));
                    });
                }
            }
        }

        PageInfo<OutsourceCaseInfoResponse> responsePageInfo = new PageInfo<>(responses);
        responsePageInfo.setTotal(caseCount);
        responsePageInfo.setPages((int) (caseCount/poolRequest.getSize()));
        responsePageInfo.setPageSize(poolRequest.getSize());

        return responsePageInfo;
    }


}
