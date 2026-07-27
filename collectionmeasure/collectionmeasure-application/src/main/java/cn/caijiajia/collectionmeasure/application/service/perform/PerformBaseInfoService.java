package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.PerformBaseInfoConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.CityBaseRes;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.dto.resp.PerformBaseInfoDetailsResp;
import cn.caijiajia.collectionmeasure.dto.resp.PerformBaseInfoListResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformCityBaseDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformQueueMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PerformBaseInfoService {

    @Autowired
    private PerformBaseInfoDAO performBaseInfoDAO;

    @Autowired
    private PerformBaseInfoConverter performBaseInfoConverter;

    @Autowired
    private PerformCityBaseDAO performCityBaseDAO;

    @Autowired
    private PerformQueueMapper performQueueMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private ResourcePermissionsService resourcePermissionsService;

    private static final String match = "^\\d+(\\.\\d{1,2})?$";


    /**
     * 列表
     *
     * @param req 请求参数
     * @return PageResponse<PerformBaseInfoListResp>
     */
    public PageResponse<PerformBaseInfoListResp> list(PerformBaseInfoListReq req) {
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (org.springframework.util.CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }

        PerformBaseInfoExample performBaseInfoExample = new PerformBaseInfoExample();
        PerformBaseInfoExample.Criteria criteria = performBaseInfoExample.createCriteria();
        if(Objects.nonNull(req.getDifficultyDegree())){
            criteria.andDifficultyDegreeEqualTo(req.getDifficultyDegree());
        }
        if(!CollectionUtils.isEmpty(req.getQueueName())){
            criteria.andQueueNameIn(req.getQueueName());
        }
        if(!CollectionUtils.isEmpty(andCheckUserTenantCodeList)){
            criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        }
        performBaseInfoExample.setOrderByClause("operator_time desc, id desc");
        Page<PerformBehaviorInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<PerformBaseInfo> performBaseInfos = performBaseInfoDAO.selectByExample(performBaseInfoExample);
        List<PerformBaseInfoListResp> res = performBaseInfoConverter.toListResp(performBaseInfos);
        res.forEach(vo -> {
            Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
            AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
            if (qualityConfig != null) {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (StringUtils.equals(node.getDataResourceCode(), vo.getTenantCode())) {
                            vo.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
            if (StringUtils.isBlank(vo.getTenantCodeDesc())) {
                vo.setTenantCodeDesc("-");
            }
        });
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }

    /**
     * 详情
     * @param req 详情参数
     * @return PerformBaseInfoDetailsResp
     */
    public PerformBaseInfoDetailsResp details(PerformBaseInfoDetailsReq req) {
        PerformBaseInfo performBaseInfo = performBaseInfoDAO.selectByPrimaryKey(req.getId());
        if (Objects.nonNull(performBaseInfo)) {
            PerformBaseInfoDetailsResp res = new PerformBaseInfoDetailsResp();
            List<CityBaseRes> cityBaseList = Lists.newArrayList();
            res.setQueueName(performBaseInfo.getQueueName());
            res.setDifficultyDegree(performBaseInfo.getDifficultyDegree());
            PerformCityBaseExample performCityBaseExample = new PerformCityBaseExample();
            performCityBaseExample.createCriteria().andQueueNameEqualTo(performBaseInfo.getQueueName());
            List<PerformCityBase> cityBases = performCityBaseDAO.selectByExample(performCityBaseExample);
            cityBases.forEach(v -> {
                CityBaseRes cityBaseRes = new CityBaseRes();
                cityBaseRes.setCity(v.getCity());
                cityBaseRes.setBase(v.getBase());
                cityBaseList.add(cityBaseRes);
            });
            res.setCityBaseList(cityBaseList);
            res.setTenantCode(performBaseInfo.getTenantCode());

            Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
            AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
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
            if (StringUtils.isBlank(res.getTenantCodeDesc())) {
                res.setTenantCodeDesc("-");
            }

            return res;
        }
        return null;
    }

    /**
     * 批量添加
     * @param req 批量添加参数
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchAdd(PerformBaseInfoBatchAddReq req) {
        List<String> queueNames = req.getQueueNames();
        String tenantCode = req.getTenantCode();
        PerformBaseInfoExample baseInfoExample = new PerformBaseInfoExample();
        //队列是否已存在
        baseInfoExample.createCriteria().andQueueNameIn(queueNames);
        List<PerformBaseInfo> performBaseInfos = performBaseInfoDAO.selectByExample(baseInfoExample);
        if(!CollectionUtils.isEmpty(performBaseInfos)){
            List<String> existsQueue = performBaseInfos.stream().map(PerformBaseInfo::getQueueName).collect(Collectors.toList());
            throw new CjjClientException(ResponseCode.BASE_QUEUE_EXISTS.getCode(),
                    String.format(ResponseCode.BASE_QUEUE_EXISTS.getMsg(), existsQueue));
        }
        //校验难度系数
        Integer difficultyDegree = req.getDifficultyDegree();
        if(difficultyDegree < 0){
            throw new CjjClientException(ResponseCode.BASE_DIFFICULTY_DEGREE_LESS_THAN_ZERO.getCode(),
                    ResponseCode.BASE_DIFFICULTY_DEGREE_LESS_THAN_ZERO.getMsg());
        }
        //校验基数
        List<CityBaseReq> cityBases = req.getCityBases();
        cityBases.forEach(v -> {
            BigDecimal base = v.getBase();
            if (base.compareTo(BigDecimal.ZERO) < 0) {
                throw new CjjClientException(ResponseCode.BASE_CITY_BASE_ERROR.getCode(),
                        ResponseCode.BASE_CITY_BASE_ERROR.getMsg());
            }
            if (!base.toString().matches(match)) {
                throw new CjjClientException(ResponseCode.BASE_CITY_BASE_ERROR.getCode(),
                        ResponseCode.BASE_CITY_BASE_ERROR.getMsg());
            }
        });
        List<PerformBaseInfo> performBaseInfoList = Lists.newArrayList();
        List<PerformCityBase> cityBaseList = Lists.newArrayList();
        queueNames.forEach(q -> {
            PerformBaseInfo performBaseInfo = new PerformBaseInfo();
            performBaseInfo.setQueueName(q);
            performBaseInfo.setDifficultyDegree(difficultyDegree);
            performBaseInfo.setOperator(ParameterThreadLocal.getName());
            performBaseInfo.setOperatorTime(new Date());
            performBaseInfo.setTenantCode(tenantCode);
            performBaseInfoList.add(performBaseInfo);
            cityBases.forEach(c -> {
                PerformCityBase cityBase = new PerformCityBase();
                cityBase.setBase(c.getBase());
                cityBase.setCity(c.getCity());
                cityBase.setQueueName(q);
                cityBaseList.add(cityBase);
            });
        });
        performBaseInfoDAO.batchInsert(performBaseInfoList);
        int count = configs.getBatchCount();
        List<List<PerformCityBase>> cityBaseLists = Lists.partition(cityBaseList, count);
        cityBaseLists.forEach(performCityBaseDAO::batchInsert);
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchUpdate(PerformBaseInfoBatchUpdateReq req) {
        List<PerformBaseInfo> performBaseInfos = performBaseInfoDAO.selectByIds(req.getIds());
        //新校验，performBaseInfos中的业务线字段必须相同，不相同就报错
        if(performBaseInfos.stream().map(PerformBaseInfo::getTenantCode).distinct().count() > 1){
            throw new CjjClientException(ResponseCode.TENANT_CODE_MUST_SAME.getCode(), ResponseCode.TENANT_CODE_MUST_SAME.getMsg());
        }
        Integer difficultyDegree = req.getDifficultyDegree();
        //更新绩效base表难度系数
        if (Objects.nonNull(difficultyDegree)) {
            if(difficultyDegree < 0){
                throw new CjjClientException(ResponseCode.BASE_DIFFICULTY_DEGREE_LESS_THAN_ZERO.getCode(),
                        ResponseCode.BASE_DIFFICULTY_DEGREE_LESS_THAN_ZERO.getMsg());
            }
            PerformBaseInfo performBaseInfo = new PerformBaseInfo();
            performBaseInfo.setDifficultyDegree(req.getDifficultyDegree());
            performBaseInfo.setOperatorTime(new Date());
            performBaseInfo.setOperator(ParameterThreadLocal.getName());
            PerformBaseInfoExample baseInfoExample = new PerformBaseInfoExample();
            baseInfoExample.createCriteria().andIdIn(req.getIds());
            performBaseInfoDAO.updateByExampleSelective(performBaseInfo, baseInfoExample);
        }
        List<CityBaseReq> cityBases = req.getCityBases();
        //更新城市基数
        if (!CollectionUtils.isEmpty(cityBases)) {
            cityBases.forEach(v -> {
                BigDecimal base = v.getBase();
                if (base.compareTo(BigDecimal.ZERO) < 0) {
                    throw new CjjClientException(ResponseCode.BASE_CITY_BASE_ERROR.getCode(),
                            ResponseCode.BASE_CITY_BASE_ERROR.getMsg());
                }
                if (!base.toString().matches(match)) {
                    throw new CjjClientException(ResponseCode.BASE_CITY_BASE_ERROR.getCode(),
                            ResponseCode.BASE_CITY_BASE_ERROR.getMsg());
                }
            });
            Map<String, BigDecimal> cityMap = cityBases.stream().collect(Collectors.toMap(CityBaseReq::getCity, CityBaseReq::getBase, (v1, v2) -> v1));
            List<String> queueNames = performBaseInfos.stream().map(PerformBaseInfo::getQueueName).collect(Collectors.toList());
            Set<String> citys = cityMap.keySet();
            PerformCityBaseExample cityBaseExample = new PerformCityBaseExample();
            cityBaseExample.createCriteria().andQueueNameIn(queueNames).andCityIn(Lists.newArrayList(citys));
            List<PerformCityBase> performCityBases = performCityBaseDAO.selectByExample(cityBaseExample);
            performCityBases.forEach(v -> v.setBase(cityMap.get(v.getCity())));
            performCityBaseDAO.batchUpdate(performCityBases);
            //更新操作时间
            if (Objects.isNull(req.getDifficultyDegree())) {
                PerformBaseInfo performBaseInfo = new PerformBaseInfo();
                performBaseInfo.setOperatorTime(new Date());
                performBaseInfo.setOperator(ParameterThreadLocal.getName());
                PerformBaseInfoExample baseInfoExample = new PerformBaseInfoExample();
                baseInfoExample.createCriteria().andIdIn(req.getIds());
                performBaseInfoDAO.updateByExampleSelective(performBaseInfo, baseInfoExample);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchDelete(PerformBaseInfoBatchDeleteReq req) {
        //删除城市基数
        List<PerformBaseInfo> performBaseInfos = performBaseInfoDAO.selectByIds(req.getIds());
        List<String> queueNames = performBaseInfos.stream().map(v -> v.getQueueName()).collect(Collectors.toList());
        PerformCityBaseExample cityBaseExample = new PerformCityBaseExample();
        cityBaseExample.createCriteria().andQueueNameIn(queueNames);
        performCityBaseDAO.deleteByExample(cityBaseExample);
        //删除绩效base表
        PerformBaseInfoExample baseInfoExample = new PerformBaseInfoExample();
        baseInfoExample.createCriteria().andQueueNameIn(queueNames);
        performBaseInfoDAO.deleteByExample(baseInfoExample);
    }

    public List<String> queryBaseQueueList(String queueName) {
        PerformBaseInfoExample performBaseInfoExample = new PerformBaseInfoExample();
        if (StringUtils.isNotBlank(queueName)) {
            performBaseInfoExample.createCriteria().andQueueNameLike(queueName + Constants.LIKE);
        }
        List<PerformBaseInfo> performBaseInfos = performBaseInfoDAO.selectByExample(performBaseInfoExample);
        List<String> queueNames = performBaseInfos.stream().map(v -> v.getQueueName()).collect(Collectors.toList());
        return queueNames;
    }

    /**
     * 查询队列列表
     *
     * @param queueName  队列名称
     * @param tenantCode 租户编码
     * @return 队列列表
     */
    public List<String> queryQueueList(String queueName, String tenantCode) {
        //tenantCode必填
        if (StringUtils.isBlank(tenantCode)) {
            throw new CjjClientException(ResponseCode.BASE_TENANT_CODE_ERROR.getCode(),
                    ResponseCode.BASE_TENANT_CODE_ERROR.getMsg());
        }
        PerformQueueExample queueExample = new PerformQueueExample();
        PerformQueueExample.Criteria criteria = queueExample.createCriteria();
        criteria.andTenantCodeEqualTo(tenantCode);
        if (StringUtils.isNotBlank(queueName)) {
            criteria.andQueueNameLike(queueName + Constants.LIKE);
        }
        List<PerformQueue> performQueues = performQueueMapper.selectByExample(queueExample);
        if (!CollectionUtils.isEmpty(performQueues)) {
            List<String> queueNames = performQueues.stream().map(PerformQueue::getQueueName).collect(Collectors.toList());
            PerformBaseInfoExample baseInfoExample = new PerformBaseInfoExample();
            List<PerformBaseInfo> baseInfos = performBaseInfoDAO.selectByExample(baseInfoExample);
            List<String> baseQueueNames = baseInfos.stream().map(PerformBaseInfo::getQueueName).collect(Collectors.toList());
            queueNames.removeAll(baseQueueNames);
            return queueNames;
        }
        return null;
    }
}
