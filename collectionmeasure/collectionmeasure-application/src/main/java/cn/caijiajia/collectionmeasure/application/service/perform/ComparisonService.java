package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.ComparisonInfoConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.IndexProcessTypeEnum;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.req.ComparisonAddReq;
import cn.caijiajia.collectionmeasure.dto.req.ComparisonInfoReq;
import cn.caijiajia.collectionmeasure.dto.req.PerformComparisonRatioReq;
import cn.caijiajia.collectionmeasure.dto.req.RatioDetailReq;
import cn.caijiajia.collectionmeasure.dto.resp.ComparisonInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.PageResponse;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureIndexInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformComparisonMapper;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformComparisonRatioMapper;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformRatioDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/21 14:32
 */
@Service
public class ComparisonService {
    @Resource
    private PerformComparisonMapper performComparisonMapper;
    @Resource
    private PerformComparisonRatioMapper performComparisonRatioMapper;
    @Resource
    private PerformRatioDetailMapper performRatioDetailMapper;
    @Resource
    private MeasureIndexInfoDAO measureIndexInfoDAO;
    @Resource
    private ComparisonInfoConverter comparisonInfoConverter;
    @Resource
    private Configs configs;
    @Resource
    private ResourcePermissionsService resourcePermissionsService;

    @Transactional(rollbackOn = Exception.class)
    public void addComparison(ComparisonAddReq req){
        // 对照名称唯一性校验
        PerformComparisonExample performComparisonExample = new PerformComparisonExample();
        performComparisonExample.createCriteria().andComparisonNameEqualTo(req.getComparisonName());
        if (performComparisonMapper.countByExample(performComparisonExample) > 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对照名称重复，请重新输入！");
        }
        PerformComparison performComparison=new PerformComparison();
        performComparison.setComparisonName(req.getComparisonName());
        String comparisonCode = StringConvertUtil.getUUID();
        performComparison.setComparisonCode(comparisonCode);
        performComparison.setRemark(req.getRemark());
        performComparison.setOperator(ParameterThreadLocal.getName());
        performComparison.setOperateTime(new Date());
        performComparison.setTenantCode(req.getTenantCode());
        performComparisonMapper.insertSelective(performComparison);
        req.getRatios().stream().forEach(e->{
            PerformComparisonRatio performComparisonRatio=new PerformComparisonRatio();
            String ratioCode = StringConvertUtil.getUUID();
            performComparisonRatio.setRatioCode(ratioCode);
            performComparisonRatio.setComparisonCode(comparisonCode);
            performComparisonRatio.setComparisonName(req.getComparisonName());
            performComparisonRatio.setIsAll(e.getIsAll());
            performComparisonRatio.setRangeMax(e.getRangeMax());
            performComparisonRatio.setRangeMin(e.getRangeMin());
            performComparisonRatio.setRatioReorder(e.getRatioReorder());
            performComparisonRatioMapper.insertSelective(performComparisonRatio);
            e.getDetails().stream().forEach(x->{
                PerformRatioDetail performRatioDetail=new PerformRatioDetail();
                performRatioDetail.setComparisonCode(comparisonCode);
                performRatioDetail.setComparisonName(req.getComparisonName());
                performRatioDetail.setRatioCode(ratioCode);
                performRatioDetail.setDetailReorder(x.getDetailReorder());
                performRatioDetail.setDefinitionMax(x.getDefinitionMax());
                performRatioDetail.setDefinitionMin(x.getDefinitionMin());
                performRatioDetail.setValueMax(x.getValueMax());
                performRatioDetail.setValueMin(x.getValueMin());
                performRatioDetail.setInputType(x.getInputType());
                performRatioDetail.setPercentage(x.getPercentage());
                performRatioDetailMapper.insertSelective(performRatioDetail);
            });
        });
    }

    @Transactional(rollbackOn = Exception.class)
    public void updateComparison(ComparisonAddReq req){
        this.checkBeforeUpdate(req);
        String comparisonCode = req.getComparisonCode();
        //删除原有对照系数
        PerformComparisonRatioExample performComparisonRatioExample=new PerformComparisonRatioExample();
        performComparisonRatioExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        performComparisonRatioMapper.deleteByExample(performComparisonRatioExample);
        //删除原有系数明细
        PerformRatioDetailExample performRatioDetailExample=new PerformRatioDetailExample();
        performRatioDetailExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        performRatioDetailMapper.deleteByExample(performRatioDetailExample);
        //更新对照基础信息
        PerformComparisonExample performComparisonExample=new PerformComparisonExample();
        performComparisonExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        PerformComparison performComparison=new PerformComparison();
        performComparison.setComparisonName(req.getComparisonName());
        performComparison.setRemark(req.getRemark());
        performComparison.setOperator(ParameterThreadLocal.getName());
        performComparison.setOperateTime(new Date());
        performComparisonMapper.updateByExampleSelective(performComparison,performComparisonExample);
        //添加新对照系数
        req.getRatios().stream().forEach(e->{
            PerformComparisonRatio performComparisonRatio=new PerformComparisonRatio();
            String ratioCode = StringConvertUtil.getUUID();
            performComparisonRatio.setRatioCode(ratioCode);
            performComparisonRatio.setComparisonCode(comparisonCode);
            performComparisonRatio.setComparisonName(req.getComparisonName());
            performComparisonRatio.setIsAll(e.getIsAll());
            performComparisonRatio.setRangeMax(e.getRangeMax());
            performComparisonRatio.setRangeMin(e.getRangeMin());
            performComparisonRatio.setRatioReorder(e.getRatioReorder());
            performComparisonRatioMapper.insertSelective(performComparisonRatio);
            e.getDetails().stream().forEach(x->{
                PerformRatioDetail performRatioDetail=new PerformRatioDetail();
                performRatioDetail.setComparisonCode(comparisonCode);
                performRatioDetail.setComparisonName(req.getComparisonName());
                performRatioDetail.setRatioCode(ratioCode);
                performRatioDetail.setDetailReorder(x.getDetailReorder());
                performRatioDetail.setDefinitionMax(x.getDefinitionMax());
                performRatioDetail.setDefinitionMin(x.getDefinitionMin());
                performRatioDetail.setValueMax(x.getValueMax());
                performRatioDetail.setValueMin(x.getValueMin());
                performRatioDetail.setInputType(x.getInputType());
                performRatioDetail.setPercentage(x.getPercentage());
                performRatioDetailMapper.insertSelective(performRatioDetail);
            });
        });

    }

    public ComparisonInfoResp getComparisonInfo(String comparisonCode){
        ComparisonInfoResp comparisonInfoResp=new ComparisonInfoResp();
        PerformComparisonExample performComparisonExample=new PerformComparisonExample();
        performComparisonExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        List<PerformComparison> performComparisonList=performComparisonMapper.selectByExample(performComparisonExample);
        if(CollectionUtils.isEmpty(performComparisonList)){return null;}
        PerformComparison performComparison=performComparisonList.get(0);
        comparisonInfoResp.setComparisonCode(comparisonCode);
        comparisonInfoResp.setComparisonName(performComparison.getComparisonName());
        comparisonInfoResp.setId(performComparison.getId());
        comparisonInfoResp.setRemark(performComparison.getRemark());
        comparisonInfoResp.setOperator(performComparison.getOperator());
        comparisonInfoResp.setOperateTime(performComparison.getOperateTime());
        comparisonInfoResp.setTenantCode(performComparison.getTenantCode());
        //对业务线进行描述
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (qualityConfig != null) {
            List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
            if (nodes != null) {
                for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                    if (StringUtils.equals(node.getDataResourceCode(), comparisonInfoResp.getTenantCode())) {
                        comparisonInfoResp.setTenantCodeDesc(node.getDataResourceName());
                        break;
                    }
                }
            }
        }

        PerformComparisonRatioExample performComparisonRatioExample=new PerformComparisonRatioExample();
        performComparisonRatioExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        List<PerformComparisonRatio> performComparisonRatios=performComparisonRatioMapper.selectByExample(performComparisonRatioExample);
        if(!CollectionUtils.isEmpty(performComparisonRatios)){
            List<PerformComparisonRatioReq> ratios=new ArrayList<>();
            performComparisonRatios.stream().forEach(x->{
                PerformComparisonRatioReq performComparisonRatioReq=new PerformComparisonRatioReq();
                performComparisonRatioReq.setRatioReorder(x.getRatioReorder());
                performComparisonRatioReq.setIsAll(x.getIsAll());
                performComparisonRatioReq.setRangeMax(x.getRangeMax());
                performComparisonRatioReq.setRangeMin(x.getRangeMin());
                PerformRatioDetailExample performRatioDetailExample=new PerformRatioDetailExample();
                performRatioDetailExample.createCriteria().andRatioCodeEqualTo(x.getRatioCode());
                List<PerformRatioDetail> performRatioDetails=performRatioDetailMapper.selectByExample(performRatioDetailExample);
                if(!CollectionUtils.isEmpty(performRatioDetails)){
                    List<RatioDetailReq> details=new ArrayList<>();
                    performRatioDetails.stream().forEach(e->{
                        RatioDetailReq ratioDetailReq=new RatioDetailReq();
                        ratioDetailReq.setDetailReorder(e.getDetailReorder());
                        ratioDetailReq.setDefinitionMax(e.getDefinitionMax());
                        ratioDetailReq.setValueMin(e.getValueMin());
                        ratioDetailReq.setPercentage(e.getPercentage());
                        ratioDetailReq.setInputType(e.getInputType());
                        ratioDetailReq.setDefinitionMin(e.getDefinitionMin());
                        ratioDetailReq.setValueMax(e.getValueMax());
                        details.add(ratioDetailReq);
                    });
                    performComparisonRatioReq.setDetails(details);
                }
                ratios.add(performComparisonRatioReq);
            });
            comparisonInfoResp.setRatios(ratios);
        }
        return comparisonInfoResp;
    }

    @Transactional(rollbackOn = Exception.class)
    public void deleteComparison(String comparisonCode){
        this.checkBeforeDelete(comparisonCode);
        //删除对照基础信息
        PerformComparisonExample performComparisonExample=new PerformComparisonExample();
        performComparisonExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        performComparisonMapper.deleteByExample(performComparisonExample);
        //删除对照系数
        PerformComparisonRatioExample performComparisonRatioExample=new PerformComparisonRatioExample();
        performComparisonRatioExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        performComparisonRatioMapper.deleteByExample(performComparisonRatioExample);
        //删除系数明细
        PerformRatioDetailExample performRatioDetailExample=new PerformRatioDetailExample();
        performRatioDetailExample.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        performRatioDetailMapper.deleteByExample(performRatioDetailExample);
    }

    /**
     * 查询
     * @param req 查询参数
     * @return 列表
     */
    public PageResponse<ComparisonInfoResp> listComparison(ComparisonInfoReq req) {
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (org.springframework.util.CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        PerformComparisonExample performComparisonExample = new PerformComparisonExample();
        PerformComparisonExample.Criteria criteria = performComparisonExample.createCriteria();
        String comparisonName = req.getComparisonName();
        if (StringUtils.isNotBlank(comparisonName)) {
            criteria.andComparisonNameLike("%" + comparisonName + "%");
        }
        if(CollectionUtils.isNotEmpty(andCheckUserTenantCodeList)) {
            criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        }
        performComparisonExample.setOrderByClause("OPERATE_TIME DESC");
        try (Page<PerformComparison> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<PerformComparison> performComparisonList = performComparisonMapper.selectByExample(performComparisonExample);
            List<ComparisonInfoResp> comparisonInfoRespList = comparisonInfoConverter.toListResp(performComparisonList);
            //对业务线翻译
            Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
            AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
            comparisonInfoRespList.stream().forEach(x->{
                if (qualityConfig != null) {
                    List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                    if (nodes != null) {
                        for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                            if (StringUtils.equals(node.getDataResourceCode(), x.getTenantCode())) {
                                x.setTenantCodeDesc(node.getDataResourceName());
                                break;
                            }
                        }
                    }
                }
            });
            return PageResponse.of(page.getTotal(), page.getPages(), comparisonInfoRespList);
        }
    }

    /**
     * checkBeforeUpdate
     *
     * @param req req
     */
    private void checkBeforeUpdate(ComparisonAddReq req) {
        String comparisonCode = req.getComparisonCode();
        if (StringUtils.isBlank(comparisonCode)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对照code必传！");
        }
        // 对照名称唯一性校验
        PerformComparisonExample performComparisonExample = new PerformComparisonExample();
        performComparisonExample.createCriteria()
                .andComparisonNameEqualTo(req.getComparisonName())
                .andComparisonCodeNotEqualTo(comparisonCode);
        if (performComparisonMapper.countByExample(performComparisonExample) > 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对照名称重复，请重新输入！");
        }
        //comparisonCode查询到数据，然后业务线必须一致
        PerformComparisonExample performComparisonExample1 = new PerformComparisonExample();
        performComparisonExample1.createCriteria().andComparisonCodeEqualTo(comparisonCode);
        List<PerformComparison> performComparisonList = performComparisonMapper.selectByExample(performComparisonExample1);
        if(CollectionUtils.isNotEmpty(performComparisonList)){
            String tenantCode = performComparisonList.get(0).getTenantCode();
            if(!StringUtils.equals(tenantCode, req.getTenantCode())){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "业务线不可改变，请重新输入！");
            }
        }
    }

    /**
     * checkBeforeDelete
     *
     * @param comparisonCode comparisonCode
     */
    private void checkBeforeDelete(String comparisonCode) {
        MeasureIndexInfoExample measureIndexInfoExample = new MeasureIndexInfoExample();
        measureIndexInfoExample.createCriteria().andProcessTypeEqualTo(IndexProcessTypeEnum.CUSTOM_DZ.name())
                .andComparisonCodeEqualTo(comparisonCode);
        List<MeasureIndexInfo> measureIndexInfoList = measureIndexInfoDAO.selectByExample(measureIndexInfoExample);
        if (CollectionUtils.isNotEmpty(measureIndexInfoList)) {
            String indexNames = measureIndexInfoList.stream().map(MeasureIndexInfo::getIndexName).collect(Collectors.joining(Constants.PAUSE_CN));
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "存在指标" + indexNames + "使用该指标，请修改后再禁用操作！");
        }
    }
}
