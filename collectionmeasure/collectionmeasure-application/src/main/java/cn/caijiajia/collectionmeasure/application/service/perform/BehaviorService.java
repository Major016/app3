package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.BehaviorInfoConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.listener.BehaviorUploadListener;
import cn.caijiajia.collectionmeasure.application.listener.model.BehaviorUploadModel;
import cn.caijiajia.collectionmeasure.application.service.badge.BadgeConfigureService;
import cn.caijiajia.collectionmeasure.application.service.constantconfig.ConstantConfigService;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBehaviorInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformBaseIndicatorMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicator;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicatorExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfoExample;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BehaviorService {

    @Autowired
    private PerformBehaviorInfoDAO performBehaviorInfoDAO;

    @Autowired
    private BehaviorInfoConverter behaviorInfoConverter;

    @Autowired
    private PerformBaseIndicatorMapper performBaseIndicatorMapper;

    @Autowired
    private BehaviorCommonService behaviorCommonService;

    @Autowired
    private Configs configs;

    @Autowired
    private ResourcePermissionsService resourcePermissionsService;

    @Autowired
    private ConstantConfigService constantConfigService;



    /**
     * 查询列表
     *
     * @param req 查询参数
     * @return 列表
     */
    public PageResponse list(BehaviorListReq req) {
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        String realName = req.getRealName();
        Date dealDate = req.getDealDate();
        String employeeNo = req.getEmployeeNo();
        PerformBehaviorInfoExample behaviorInfoExample = new PerformBehaviorInfoExample();
        PerformBehaviorInfoExample.Criteria criteria = behaviorInfoExample.createCriteria();
        if (Objects.nonNull(dealDate)) {
            criteria.andDealDateEqualTo(dealDate);
        }
        if (StringUtils.isNotBlank(employeeNo)) {
            criteria.andEmployeeNoEqualTo(employeeNo);
        }
        if (StringUtils.isNotBlank(realName)) {
            criteria.andRealNameEqualTo(realName);
        }
        if (!CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        }
        criteria.andDeleteStatusEqualTo(0);
        behaviorInfoExample.setOrderByClause("operator_time desc, id desc");
        Page<PerformBehaviorInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<PerformBehaviorInfo> performBehaviorInfos = performBehaviorInfoDAO.selectByExample(behaviorInfoExample);
        List<BehaviorListResp> behaviorListResps = behaviorInfoConverter.toListResp(performBehaviorInfos);
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");

        Map<String, String> collectionmeasureTenantJlkfcllxMap = configs.getCollectionmeasureTenantJlkfcllxMap();
        Map<String, Map<String, String>> dealTypeMap = new HashMap<>();
        behaviorListResps.forEach(res -> {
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
            //翻译dealTypeDesc
            String jlkfcllx = collectionmeasureTenantJlkfcllxMap.get(res.getTenantCode());
            Map<String, String> myMap = dealTypeMap.get(res.getTenantCode());
            if (myMap == null) {
                List<QueryConstantConfigResp> queryConstantConfigResps = constantConfigService.queryByParentParamCode(jlkfcllx);
                Map<String, String> myDealTypeMap = queryConstantConfigResps.stream().collect(Collectors.toMap(QueryConstantConfigResp::getParamCode, QueryConstantConfigResp::getParamName));
                dealTypeMap.put(res.getTenantCode(), myDealTypeMap);
                res.setDealTypeDesc(myDealTypeMap.get(res.getDealType()));
            } else {
                res.setDealTypeDesc(myMap.get(res.getDealType()));
            }

        });
        return PageResponse.of(page.getTotal(), page.getPages(), behaviorListResps);
    }


    public void add(BehaviorAddReq req) {
        PerformBehaviorInfo performBehaviorInfo = behaviorInfoConverter.toPerformBehaviorInfo(req);
        behaviorCommonService.checkBehavior(performBehaviorInfo);
        performBehaviorInfoDAO.insertSelective(performBehaviorInfo);
    }


    public void update(BehaviorUpdateReq req) {
        //业务线不允许修改
        Long id = req.getId();
        PerformBehaviorInfo old = performBehaviorInfoDAO.selectByPrimaryKey(id);
        if (!Objects.equals(old.getTenantCode(), req.getTenantCode())) {
            throw new CjjClientException(ResponseCode.TENANT_CODE_DIFF_ERROR.getCode(), ResponseCode.TENANT_CODE_DIFF_ERROR.getMsg());
        }

        PerformBehaviorInfo performBehaviorInfo = behaviorInfoConverter.toPerformBehaviorInfo(req);
        behaviorCommonService.checkBehavior(performBehaviorInfo);
        performBehaviorInfoDAO.updateByPrimaryKeySelective(performBehaviorInfo);
    }


    public void delete(BehaviorDelReq req) {
        PerformBehaviorInfo performBehaviorInfo = new PerformBehaviorInfo();
        performBehaviorInfo.setId(req.getId());
        performBehaviorInfo.setDeleteStatus(1);
        performBehaviorInfo.setOperatorTime(new Date());
        performBehaviorInfo.setOperator(ParameterThreadLocal.getName());
        performBehaviorInfoDAO.updateByPrimaryKeySelective(performBehaviorInfo);
    }


    public void batchDelete(BehaviorBatchDelReq req) {
        List<Long> ids = req.getIds();
        PerformBehaviorInfo performBehaviorInfo = new PerformBehaviorInfo();
        performBehaviorInfo.setDeleteStatus(1);
        performBehaviorInfo.setOperatorTime(new Date());
        performBehaviorInfo.setOperator(ParameterThreadLocal.getName());
        PerformBehaviorInfoExample behaviorInfoExample = new PerformBehaviorInfoExample();
        behaviorInfoExample.createCriteria().andIdIn(ids);
        performBehaviorInfoDAO.updateByExampleSelective(performBehaviorInfo, behaviorInfoExample);
    }


    /**
     * 行为导入
     * @param file  文件
     * @throws IOException
     */
    public void behaviorImport(MultipartFile file) throws IOException {
        if (Objects.nonNull(file)) {
            //先获取当前用户可操作的业务线
            List<SelectElementResp> userTenantCode = resourcePermissionsService.getUserTenantCode();
            //把数据转换成map name为key
            Map<String, String> tenantCodeMap = userTenantCode.stream().collect(Collectors.toMap(SelectElementResp::getName, SelectElementResp::getValue));
            //如果为空直接返回
            if (CollectionUtils.isEmpty(tenantCodeMap)) {
                throw new CjjClientException(ResponseCode.USER_NO_HAVE_TENANT_CODE.getCode(), ResponseCode.USER_NO_HAVE_TENANT_CODE.getMsg());
            }
            EasyExcel.read(file.getInputStream(), BehaviorUploadModel.class,
                    new BehaviorUploadListener(behaviorCommonService, configs.getBehaviorImportMaxCount(), tenantCodeMap)).sheet().doRead();
        }else {
            throw new CjjClientException(ResponseCode.UPLOAD_FILE_IS_NULL.getCode(), ResponseCode.UPLOAD_FILE_IS_NULL.getMsg());
        }
    }

    /**
     * 查询用户信息
     * @param employeeNo 员工号
     * @param dealDate 时间
     * @param tenantCode 业务线
     * @return 列表
     */
    public List<QueryUserInfoResp> queryUserInfo(String employeeNo, Date dealDate, String tenantCode) {
        //tenantCode必填项
        if (StringUtils.isBlank(tenantCode)) {
            throw new CjjClientException(ResponseCode.BASE_TENANT_CODE_ERROR.getCode(), ResponseCode.BASE_TENANT_CODE_ERROR.getMsg());
        }

        QueryUserInfoResp queryUserInfoResp = new QueryUserInfoResp();
        PerformBaseIndicatorExample baseIndicatorExample = new PerformBaseIndicatorExample();
        baseIndicatorExample.createCriteria().andEmployeeNumberEqualTo(employeeNo).
                andAttendanceDateEqualTo(dealDate).andTenantCodeEqualTo(tenantCode);
        List<PerformBaseIndicator> performBaseIndicators = performBaseIndicatorMapper.selectByExample(baseIndicatorExample);
        if (CollectionUtils.isEmpty(performBaseIndicators)) {
            //员工不存在
            return Lists.newArrayList();
//            throw new CjjClientException(ResponseCode.USER_IS_NOT_EXISTS.getCode(), ResponseCode.USER_IS_NOT_EXISTS.getMsg());
        }
        Map<String, String> map = performBaseIndicators.stream().collect(Collectors.toMap(PerformBaseIndicator::getFieldKey, PerformBaseIndicator::getFieldValue, (v1, v2) -> v1));
        queryUserInfoResp.setEmployeeNo(map.get(PerformFieldKey.EMPLOYEE_NUMBER.getCode()));
        queryUserInfoResp.setRealName(map.get(PerformFieldKey.REAL_NAME.getCode()));
        queryUserInfoResp.setDirectorDeptName(map.get(PerformFieldKey.DIRECTOR_DEPT_NAME.getCode()));
        return Lists.newArrayList(queryUserInfoResp);
    }
}
