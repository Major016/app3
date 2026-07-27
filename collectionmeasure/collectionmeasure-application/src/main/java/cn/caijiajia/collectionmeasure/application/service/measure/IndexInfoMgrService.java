package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.MeasureIndexInfoConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.manager.measure.MeasureIndexManager;
import cn.caijiajia.collectionmeasure.application.service.badge.BadgeConfigureService;
import cn.caijiajia.collectionmeasure.application.service.compute.AviatorExecutor;
import cn.caijiajia.collectionmeasure.application.service.compute.ComputeContextInfo;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.application.utils.MathUtil;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.dto.req.IndexInfoAddReq;
import cn.caijiajia.collectionmeasure.dto.req.IndexInfoChooseReq;
import cn.caijiajia.collectionmeasure.dto.req.IndexInfoModifyReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasureIndexInfoQueryReq;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.MeasureIndexInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureIndexInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformComparisonDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureIndexInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformComparison;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformComparisonExample;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: Vinson
 * @Description: 测算指标管理实现服务
 * @Date: 15:58 2023/07/14
 */

@Slf4j
@Service
public class IndexInfoMgrService {
    @Resource
    private MeasureIndexInfoDAO measureIndexInfoDao;
    @Resource
    private PerformComparisonDAO performComparisonDAO;
    @Lazy
    @Resource
    private MeasureIndexInfoConverter measureIndexInfoConverter;
    @Resource
    private ResourcePermissionsService resourcePermissionsService;

    @Resource
    private Configs configs;

    /**
     * 分页查询指标定义信息
     * @param req
     * @return
     */
    public PageResponse<MeasureIndexInfoResp> queryIndexInfoPage(MeasureIndexInfoQueryReq req){
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        MeasureIndexInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(req.getScene())) {
            criteria.andSceneEqualTo(req.getScene());
        }
        if (StringUtils.isNotBlank(req.getIndexSource())) {
            criteria.andIndexSourceEqualTo(req.getIndexSource());
        }
        if (StringUtils.isNotBlank(req.getIndexType())) {
            criteria.andIndexTypeEqualTo(req.getIndexType());
        }
        if (StringUtils.isNotBlank(req.getIndexCode())) {
            criteria.andIndexCodeLike(StringConvertUtil.escapeAllLike_(req.getIndexCode()));
        }
        if (StringUtils.isNotBlank(req.getIndexName())) {
            criteria.andIndexNameLike(StringConvertUtil.escapeAllLike_(req.getIndexName()));
        }
        if (StringUtils.isNotBlank(req.getStatus())) {
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (StringUtils.isNotBlank(req.getScene())) {
            criteria.andSceneEqualTo(req.getScene());
        }
        if (StringUtils.isNotBlank(req.getIndexSource())) {
            criteria.andIndexSourceEqualTo(req.getIndexSource());
        }
//        if (StringUtils.isNotBlank(tenantCode)) {
//            criteria.andTenantCodeEqualTo(tenantCode);
//        }
        if (!CollectionUtils.isEmpty(andCheckUserTenantCodeList)){
            criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        }
        return queryIndexInfoPageByExample(example, req.getPageNum(), req.getPageSize());
    }

    /**
     * 分页模糊选择指标定义信息
     * @param req
     * @return
     */
    public PageResponse<MeasureIndexInfoResp> chooseIndexInfoPage(IndexInfoChooseReq req){
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        MeasureIndexInfoExample.Criteria criteria = example.createCriteria();
        // 子指标的使用场景条件
        criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        if (StringUtils.isNotBlank(req.getScene())) {
            criteria.andSceneEqualTo(req.getScene());
        }

        // 指标的加工类型
        IndexProcessTypeEnum processTypeEnum = IndexProcessTypeEnum.getByName(req.getProcessType());
        if (processTypeEnum == null || processTypeEnum == IndexProcessTypeEnum.SYSTEM) {
            throw new CjjClientException(ResponseCode.INDEX_INFO_CHOOSE_ARGUS_ERROR.getCode(), "查询子指标时加工方式非法");
        }
        switch (processTypeEnum) {
            case CUSTOM_GC: // 公式精确查询
                if (StringUtils.isNotBlank(req.getIndexCode())) {
                    criteria.andIndexCodeEqualTo(req.getIndexCode());
                }
                if (StringUtils.isNotBlank(req.getIndexName())) {
                    criteria.andIndexNameLike(StringConvertUtil.escapeAllLike_(req.getIndexName()));
                }
                break;
            default:
                // 为空时，按前端要求返回前端空列表
                if (StringUtils.isBlank(req.getIndexName())) {
                    return PageResponse.empty();
                }
                criteria.andIndexNameLike(StringConvertUtil.escapeAllLike_(req.getIndexName()));
                break;
        }
        // 排除自己
        if (StringUtils.isNotBlank(req.getSelfIndexCode())) {
            criteria.andIndexCodeNotEqualTo(req.getSelfIndexCode());
        }
        criteria.andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        return queryIndexInfoPageByExample(example, req.getPageNum(), req.getPageSize());
    }

    private PageResponse<MeasureIndexInfoResp> queryIndexInfoPageByExample(MeasureIndexInfoExample example, int pageNum, int pageSize) {
        Page<MeasureIndexInfo> page = PageHelper.startPage(pageNum, pageSize);
        example.setOrderByClause("OPERATE_TIME DESC");
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            return PageResponse.empty();
        }
        List<MeasureIndexInfoResp> indexInfoRespList = indexInfos.stream().map(measureIndexInfoConverter::toIndexInfoResp).collect(Collectors.toList());
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        indexInfoRespList.forEach(res -> {
            if (qualityConfig != null) {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (StringUtils.equals(node.getDataResourceCode(), res.getTenantCode())) {
                            res.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
        });

        // 组装分页结果
        return PageResponse.of(page.getTotal(), page.getPages(), indexInfoRespList);
    }

    /**
     * 根据指标code查询指标详情
     * @param indexCode
     * @return
     */
    public MeasureIndexDetailResp indexInfoDetail(String indexCode) {
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeEqualTo(indexCode);
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            return null;
        }
        MeasureIndexDetailResp detailResp = measureIndexInfoConverter.toIndexDetailResp(indexInfos.get(0));
        IndexProcessTypeEnum processTypeEnum = IndexProcessTypeEnum.getByName(detailResp.getProcessType());
        if (processTypeEnum == null || processTypeEnum == IndexProcessTypeEnum.SYSTEM) {
            return detailResp;
        }
        // 处理子指标展示
        Map<String, String> codeNameMap = getIndexCodeNameMap(detailResp.getSubIndexCodes());
        if (IndexProcessTypeEnum.getByName(detailResp.getProcessType()) == IndexProcessTypeEnum.CUSTOM_GC) {
            String expStr = StringConvertUtil.expCodeNameConvert(detailResp.getExpression(), codeNameMap);
            detailResp.setSubIndexName(expStr);
        }else {
            detailResp.setSubIndexName(codeNameMap.get(detailResp.getSubIndexCodes()));
        }
        // 处理对照表名称
        PerformComparisonExample comparisonExample = new PerformComparisonExample();
        comparisonExample.createCriteria().andComparisonCodeEqualTo(detailResp.getComparisonCode());
        List<PerformComparison> performComparisonList = performComparisonDAO.selectByExample(comparisonExample);
        if (!CollectionUtils.isEmpty(performComparisonList)) {
            detailResp.setComparisonName(performComparisonList.get(0).getComparisonName());
        }
        //业务线翻译
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (qualityConfig != null) {
            List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
            if (nodes != null) {
                for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                    if (StringUtils.equals(node.getDataResourceCode(), detailResp.getTenantCode())) {
                        detailResp.setTenantCodeDesc(node.getDataResourceName());
                        break;
                    }
                }
            }
        }
        return detailResp;
    }

    /**
     * 指标新增
     * @param req
     */
    public void indexInfoAdd(IndexInfoAddReq req) {
        StringBuilder indexErrMsg = new StringBuilder();
        // 1、基本校验
        indexErrMsg.append(checkIndexCodeOrName(req.getIndexCode(), req.getIndexName()));
        // 2、根据指标类型进行校验
        MeasureIndexInfo indexInfo = measureIndexInfoConverter.toAddIndexInfo(req);
        indexErrMsg.append(checkIndexSpecial(indexInfo));
        // 子指标校验
        indexErrMsg.append(checkSelfAndSubIndexCode(indexInfo, null));
        // 有错误信息
        if (StringUtils.isNotBlank(indexErrMsg)) {
            throw new CjjClientException(ResponseCode.INDEX_INFO_CHOOSE_ARGUS_ERROR.getCode(), indexErrMsg.toString());
        }
        indexInfo.setOperator(ParameterThreadLocal.getName());
        indexInfo.setOperateTime(new Date());
        // 新增保存
        measureIndexInfoDao.insertSelective(indexInfo);
    }

    /**
     * 指标编辑
     * @param req
     */
    public int indexInfoModify(IndexInfoModifyReq req) {
        StringBuilder indexErrMsg = new StringBuilder();
        // 1、基本校验，编码
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        MeasureIndexInfoExample.Criteria criteria = example.createCriteria();
        criteria.andIndexCodeEqualTo(req.getIndexCode());
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            throw new CjjClientException(ResponseCode.INDEX_INFO_CHOOSE_ARGUS_ERROR.getCode(), "要修改的指标代码不存在，请重新修改！");
        }
        // 数据库记录
        MeasureIndexInfo dbIndexInfo = indexInfos.get(0);
        // 1.1 名称不同则校验是否重复
        if (!Objects.equals(dbIndexInfo.getIndexName(), req.getIndexName())) {
            example.clear();
            example.createCriteria().andIndexNameEqualTo(req.getIndexName());
            List<MeasureIndexInfo> indexNameList = measureIndexInfoDao.selectByExample(example);
            if (indexNameList.size() > 0) {
                throw new CjjClientException(ResponseCode.INDEX_INFO_CHOOSE_ARGUS_ERROR.getCode(), "存在相同指标名称，请重新修改！");
            }
        }
        MeasureIndexInfo updIndexInfo = measureIndexInfoConverter.toModifyIndexInfo(req);
        // 2、根据指标类型进行校验
        updIndexInfo.setId(dbIndexInfo.getId());
        indexErrMsg.append(checkIndexSpecial(updIndexInfo));
        indexErrMsg.append(checkSelfAndSubIndexCode(updIndexInfo, dbIndexInfo));
        // 有错误信息
        if (StringUtils.isNotBlank(indexErrMsg)) {
            throw new CjjClientException(ResponseCode.INDEX_INFO_CHOOSE_ARGUS_ERROR.getCode(), indexErrMsg.toString());
        }
        updIndexInfo.setOperator(ParameterThreadLocal.getName());
        updIndexInfo.setOperateTime(new Date());
        // 选择保存
        return measureIndexInfoDao.updateByPrimaryKeySelective(updIndexInfo);
    }

    /**
     * 校验指标代码和名称是否已存在
     * @param indexCode
     * @param indexName
     */
    private StringBuilder checkIndexCodeOrName(String indexCode, String indexName) {
        StringBuilder indexErrMsg = new StringBuilder();
        // 1、基本校验
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        MeasureIndexInfoExample.Criteria criteria1 = example.createCriteria();
        criteria1.andIndexCodeEqualTo(indexCode);
        MeasureIndexInfoExample.Criteria criteria2 = example.createCriteria();
        criteria2.andIndexNameEqualTo(indexName);
        example.or(criteria2);
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (!CollectionUtils.isEmpty(indexInfos)) {
            indexErrMsg.append("存在相同指标代码或指标名称，请重新修改！");
        }
        return indexErrMsg;
    }

    /**
     * 校验子指标
     * @param indexInfo
     * @return
     */
    private StringBuilder checkSelfAndSubIndexCode(MeasureIndexInfo indexInfo, MeasureIndexInfo dbIndexInfo) {
        StringBuilder indexErrMsg = new StringBuilder();
        // 若为原子指标则跳过检验
        IndexProcessTypeEnum processType = IndexProcessTypeEnum.getByName(indexInfo.getProcessType());
        if (IndexProcessTypeEnum.SYSTEM == processType) {
            indexInfo.setLevel(0);
            indexInfo.setExpression(null);
            return indexErrMsg;
        }
        // 1、解析表达式为子指标
        List<String> indexNames = StringConvertUtil.expressionSplit(indexInfo.getExpression());
        if (CollectionUtils.isEmpty(indexNames)) {
            indexErrMsg.append("指标的子指标不合法；");
            return indexErrMsg;
        }
        // 1.1 是否均有效存在
        List<String> distinctNameList = indexNames.stream().distinct().collect(Collectors.toList());
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexNameIn(distinctNameList).andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        List<MeasureIndexInfo> subIndexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(subIndexInfos) || distinctNameList.size() != subIndexInfos.size()) {
            indexErrMsg.append("请检查指标的子指标").append(distinctNameList).append("是否均存在或启用；");
        } else {
            // 2、校验指标使用场景是否一致
//            List<String> sceneList = subIndexInfos.stream()
//                    .map(MeasureIndexInfo::getScene)
//                    .distinct()
//                    .collect(Collectors.toList());
//            if (sceneList.size() > 1 || !sceneList.contains(indexInfo.getScene())) {
//                indexErrMsg.append("指标与子指标使用场景不一致；");
//            }
            // 获取子指标的最高层级
            int subLevel = 0;
            Map<String, String> indexMap = new HashMap<>();
            Map<String, Object> codeParamMap = new HashMap<>();
            for (MeasureIndexInfo item : subIndexInfos) {
                indexMap.put(item.getIndexName(), item.getIndexCode());
                codeParamMap.put(item.getIndexCode(), MathUtil.random(item.getIndexType()));
                if (subLevel <= item.getLevel()) {
                    subLevel = item.getLevel() + 1;
                }
            }
            indexInfo.setLevel(subLevel);
            // 3、公式中子指标替换为code并赋值
            String expressionCode = StringConvertUtil.expCodeNameConvert(indexInfo.getExpression(), indexMap);
            if (IndexProcessTypeEnum.CUSTOM_GC == processType && StringUtils.isNotBlank(expressionCode)) {
                // 公式再次编译
                ComputeContextInfo context = ComputeContextInfo.builder()
                        .expression(expressionCode.replaceAll(Constants.SINGLE_QUOTA, ""))
                        .paramsMap(codeParamMap)
                        .cached(false).build();
                String retStr = AviatorExecutor.compileExp(context);
                if (!CommonFlag.YES.name().equals(retStr)) {
                    indexErrMsg.append(ResponseCode.EXPRESSION_STR_COMPILE_ERROR.getMsg());
                }
            }
            indexInfo.setExpression(expressionCode);
            indexInfo.setSubIndexCodes(StringConvertUtil.list2Str(indexMap.values(), Constants.COMMA_EN));
        }
        String dbSubIndexCodes = dbIndexInfo == null ? null : dbIndexInfo.getSubIndexCodes();
        // 4、子指标(表达式)校验,非编辑跳过
        if (StringUtils.isBlank(dbSubIndexCodes) || StringUtils.isNotBlank(indexErrMsg)) {
            return indexErrMsg;
        }
        // 5、指标本身是否被套用依赖,启用改为禁用则不许
        StringBuilder dependencyBuild = checkIndexDependency(indexInfo);
        if (dependencyBuild == null) {
            return indexErrMsg;
        }
        // 6、子指标是否发生变更(新增或删除)
        List<String> newIndexCodes = StringConvertUtil.str2List(indexInfo.getSubIndexCodes(), Constants.COMMA_EN);
        List<String> dbIndexCodes = StringConvertUtil.str2List(dbSubIndexCodes, Constants.COMMA_EN);
        // 请求子指标集去重
        List<String> newIndexList = newIndexCodes == null ? null : newIndexCodes.stream().distinct().collect(Collectors.toList());
        // 启用改为禁用时不能被依赖
        boolean isStatusModify = RecordStatusEnum.DISABLE.name().equals(indexInfo.getStatus()) && RecordStatusEnum.ENABLE.name().equals(dbIndexInfo.getStatus());
        log.info("指标的新旧子指标信息，isStatusModify={}. newIndexList={}，dbIndexCodes={}", isStatusModify, newIndexCodes, dbIndexCodes);
        if (isStatusModify || newIndexList == null || newIndexList.size() > dbIndexCodes.size()) {
            indexErrMsg.append(dependencyBuild);
        } else {
            for (String code : dbIndexCodes) {
                if (!newIndexList.contains(code)) {
                    indexErrMsg.append(dependencyBuild);
                    break;
                }
            }
        }
        return indexErrMsg;
    }

    private StringBuilder checkIndexDependency(MeasureIndexInfo indexInfo) {
        // 模糊查询有效的非原生子指标(不精确)
        List<MeasureIndexInfo> parentList = measureIndexInfoDao.selectInSubIndexCodesByCode(indexInfo.getIndexCode(), RecordStatusEnum.ENABLE.name());
        // 没有被依赖则可以任意修改
        if (CollectionUtils.isEmpty(parentList)) {
            return null;
        }
        List<String> nameList = new ArrayList<>();
        parentList.stream().forEach(item -> {
            if (nameList.size() < 3) {
                nameList.add(item.getIndexName());
            }
        });
        StringBuilder indexErrMsg = new StringBuilder("当前指标被");
        indexErrMsg.append(nameList)
                .append(nameList.size() < parentList.size() ? "等" : "")
                .append(parentList.size())
                .append("个指标引用，无法变更内容！");
        return indexErrMsg;
    }

    /**
     * 校验指标各类型的特殊字段
     * @param info
     * @return
     */
    private StringBuilder checkIndexSpecial(MeasureIndexInfo info) {
        StringBuilder indexErrMsg = new StringBuilder();
        // 指标的加工类型
        IndexProcessTypeEnum processTypeEnum = IndexProcessTypeEnum.getByName(info.getProcessType());
        if (processTypeEnum == null) {
            indexErrMsg.append("指标的加工方式为空或非法；");
        }
        switch (processTypeEnum) {
            case CUSTOM_GC:
                String expression = info.getExpression();
                if (StringUtils.isBlank(expression) || !expression.contains(Constants.SINGLE_QUOTA)
                        || expression.length() > Constants.INDEX_EXP_STR_LENGTH_LIMIT) {
                    indexErrMsg.append("指标的公式非法或长度不能超过[").append(Constants.INDEX_EXP_STR_LENGTH_LIMIT).append("]个字符；");
                }
                break;
            case CUSTOM_PM:
                if (StringUtils.isBlank(info.getRankType())) {
                    indexErrMsg.append("指标的排名方式不能为空；");
                }
                if (StringUtils.isBlank(info.getQueueName())) {
                    indexErrMsg.append("指标的队列不能为空；");
                }
                if (StringUtils.isBlank(info.getJobLabel())) {
                    indexErrMsg.append("指标的作业标签不能为空；");
                }
                if (StringUtils.isBlank(info.getWorkplace())) {
                    indexErrMsg.append("指标的职场不能为空；");
                }
                break;
            case CUSTOM_DZ:
                if (StringUtils.isBlank(info.getComparisonCode())) {
                    indexErrMsg.append("指标的对照表名称不能为空；");
                }
                if (StringUtils.isBlank(info.getQueueName())) {
                    indexErrMsg.append("指标的队列不能为空；");
                }
                if (StringUtils.isBlank(info.getJobLabel())) {
                    indexErrMsg.append("指标的作业标签不能为空；");
                }
                if (StringUtils.isBlank(info.getWorkplace())) {
                    indexErrMsg.append("指标的职场不能为空；");
                }
                break;
            case CUSTOM_TJ:
                if (StringUtils.isBlank(info.getFunction())) {
                    indexErrMsg.append("指标的统计函数不能为空；");
                }
                if (StringUtils.isBlank(info.getQueueName())) {
                    indexErrMsg.append("指标的队列不能为空；");
                }
                if (StringUtils.isBlank(info.getJobLabel())) {
                    indexErrMsg.append("指标的作业标签不能为空；");
                }
                if (StringUtils.isBlank(info.getWorkplace())) {
                    indexErrMsg.append("指标的职场不能为空；");
                }
                if (StringUtils.isBlank(info.getFunction())) {
                    indexErrMsg.append("指标的日期范围不能为空；");
                }
                break;
            default:
                break;
        }
        return indexErrMsg;
    }

    /**
     * 获取指标代码名称Map
     * @param indexCodes
     * @return
     */
    public Map<String, String> getIndexCodeNameMap(String indexCodes) {
        if(StringUtils.isBlank(indexCodes)){
            return null;
        }
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeIn(StringConvertUtil.str2List(indexCodes, Constants.COMMA_EN));
        List<MeasureIndexInfo> indexInfos = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfos)) {
            return null;
        }
        Map<String, String> codeNameMap = new HashMap<>();
        for (MeasureIndexInfo self : indexInfos) {
            codeNameMap.put(self.getIndexCode(), self.getIndexName());
        }
        return codeNameMap;
    }

    /**
     * 查询所有指标树（平铺list，去重）
     * @param indexCodes
     * @return
     */
    public List<MeasureIndexInfoResp> getIndexAllListByIndexCodes(List<String> indexCodes) {
        // 查询顶层指标
        MeasureIndexInfoExample example = new MeasureIndexInfoExample();
        example.createCriteria().andIndexCodeIn(indexCodes)
                .andStatusEqualTo(RecordStatusEnum.ENABLE.name());
        List<MeasureIndexInfo> indexInfoList = measureIndexInfoDao.selectByExample(example);
        if (CollectionUtils.isEmpty(indexInfoList)) {
            return null;
        }
        List<MeasureIndexInfo> indexInfos = findChildrenFlat(new ArrayList<>(), indexInfoList);
        return indexInfos.stream().map(measureIndexInfoConverter::toIndexInfoResp).collect(Collectors.toList());
    }

    /**
     * 递归获取子指标
     * @param curList
     * @param indexTreeVos
     * @return
     */
    private List<MeasureIndexInfo> findChildrenFlat(List<MeasureIndexInfo> curList, List<MeasureIndexInfo> indexTreeVos) {
        log.info("打印当前指标集合：{}", JSON.toJSONString(curList));
        log.info("打印当前待遍历集合：{}", JSON.toJSONString(indexTreeVos));
        MeasureIndexInfoExample example = null;
        for (MeasureIndexInfo self : indexTreeVos) {
            // 有平铺需要时组装
            if (!curListContains(curList, self)) {
                curList.add(self);
            }
            String indexCodes = self.getSubIndexCodes();
            if (StringUtils.isBlank(indexCodes)) {
                continue;
            }
            example = new MeasureIndexInfoExample();
            example.createCriteria()
                    .andIndexCodeIn(StringConvertUtil.str2List(indexCodes, Constants.COMMA_EN))
                    .andStatusEqualTo(RecordStatusEnum.ENABLE.name());
            List<MeasureIndexInfo> childList = measureIndexInfoDao.selectByExample(example);
            if (CollectionUtils.isEmpty(childList)) {
                continue;
            }
            // 递归查询
            findChildrenFlat(curList, childList);
        }
        return new ArrayList(curList);
    }

    /**
     * 是否已有
     * @param curList
     * @param self
     * @return
     */
    public boolean curListContains(List<MeasureIndexInfo> curList, MeasureIndexInfo self) {
        for (MeasureIndexInfo item : curList) {
            if (Objects.equals(self.getIndexCode(), item.getIndexCode())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成指标代码
     * @param indexSource
     * @return
     */
    public String generateIndexCode(String indexSource) {
        if (StringUtils.isBlank(indexSource)) indexSource = IndexSourceEnum.SYSTEM.getCode();
        // 指标编码自动化生成
        List<String> indexCodes = StringConvertUtil.generateIndexCode(indexSource);
        // 判断是否已存在
        List<MeasureIndexInfo> dbIndexInfoList = measureIndexInfoDao.selectByIndexCodeList(indexCodes);
        if (CollectionUtils.isEmpty(dbIndexInfoList)) {
            return indexCodes.get(0);
        }
        // 存在则返回db没有的
        indexCodes.removeAll(dbIndexInfoList.stream().map(MeasureIndexInfo::getIndexCode).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(indexCodes)) {
            return generateIndexCode(indexSource);
        }
        return indexCodes.get(0);
    }

    /**
     * 新建测算指标
     *
     * @param indexCode 指标Code
     * @param indexName 指标名称
     * @param indexType 指标类型
     */
    @Transactional(rollbackFor = Exception.class)
    public void createMeasureIndexInfo(String indexCode, String indexName, IndexTypeEnum indexType) {
        // 指标配置是否存在
        int count = measureIndexInfoDao.countByIndexCode(indexCode);
        if (count > 0) {
            log.debug("create measure index fail:exists,indexCode:{}", indexCode);
            return;
        }
        MeasureIndexInfo measureIndexInfo = this.assembleMeasureIndexInfo(indexCode, indexName, indexType);
        measureIndexInfoDao.insertSelective(measureIndexInfo);
    }

    /**
     * 组装测算指标
     *
     * @param indexCode 指标Code
     * @param indexName 指标名称
     * @param indexType 指标类型
     * @return MeasureIndexInfo
     */
    private MeasureIndexInfo assembleMeasureIndexInfo(String indexCode, String indexName, IndexTypeEnum indexType) {
        // 新增
        MeasureIndexInfo measureIndexInfo = new MeasureIndexInfo();
        measureIndexInfo.setIndexSource(IndexSourceEnum.JX_KB.getCode());
        measureIndexInfo.setScene(Scene.dhjx1.getCode());
        measureIndexInfo.setIndexType(indexType.getCode());
        measureIndexInfo.setIndexCode(indexCode);
        measureIndexInfo.setIndexName(indexName);
        measureIndexInfo.setProcessType(IndexProcessTypeEnum.SYSTEM.getCode());
        measureIndexInfo.setLevel(0);
        measureIndexInfo.setSubIndexCodes(StringUtils.EMPTY);
        measureIndexInfo.setStatus(RecordStatusEnum.ENABLE.name());
        measureIndexInfo.setOperator(Constants.SYSTEM);
        measureIndexInfo.setOperateTime(new Date());
        return measureIndexInfo;
    }

}
