package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.QualityItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.resp.QualityItemDefineResp;
import cn.caijiajia.collectioncore.common.resp.QualityParamDefineResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityBindSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityProcessKeyVo;
import cn.caijiajia.collectioncore.common.vo.QualityUnionPageVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualityItemDefineStructMapper;
import cn.caijiajia.collectioncore.config.structmap.QualitySelfParamDefineStructMapper;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindIllegalItemMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindSelfParamMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemDefineInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualitySelfParamDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.collectioncore.util.StringConvertUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 质检项定义仓储
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-07 18:09
 **/
@Slf4j
@Repository
public class QualityItemDefineBoRepository {

    @Resource
    private QualityItemDefineInfoMapper qualityItemDefineInfoMapper;
    @Resource
    private QualityItemBindIllegalItemMapper qualityItemBindIllegalItemMapper;
    @Resource
    private QualityItemDefineStructMapper qualityItemDefineStructMapper;
    @Resource
    private QualityItemBindSelfParamMapper qualityItemBindSelfParamMapper;
    @Resource
    private QualitySelfParamDefineMapper qualitySelfParamDefineMapper;
    @Autowired
    private QualitySelfParamDefineStructMapper qualitySelfParamDefineStructMapper;
    @Autowired
    private QualityIllegalItemBoRepository qualityIllegalItemBoRepository;
    @Autowired
    private Configs configs;



    /**
     * 查询违规项列表
     * @param qualityItemCode
     * @return
     */
    public List<QualityIllegalItemResp> getItemBindIllegalItemRespList(String qualityItemCode) {
        List<QualityIllegalItemDefine> illegalItemDefineList = qualityItemBindIllegalItemMapper.selectByQualityItemCode(qualityItemCode);
        if (CollectionUtils.isEmpty(illegalItemDefineList)){
            return null;
        }
        return qualityIllegalItemBoRepository.getIllegalItemRespListByItemCode(illegalItemDefineList);
    }

    public List<QualityBindSelfParamVo> getItemBindSelfParamList(String qualityItemCode) {
        return qualityItemBindSelfParamMapper.selectByQualityItemCode(qualityItemCode);
    }

    /**
     * 根据请求获取违规项简要信息的列表
     * @param req
     * @return
     */
    public List<QualityItemDefineResp> getQualityItemSampleList(QualityItemDefineQueryReq req) {
        Condition<QualityItemDefineInfo> graphCondition = new Condition<>(QualityItemDefineInfo.class);
        if(StringUtils.isNotBlank(req.getQualityItemCode())){
            graphCondition.and().andLike(QualityItemDefineInfo::getQualityItemCode,"%"+req.getQualityItemCode()+"%");
        }
        if(StringUtils.isNotBlank(req.getQualityItemName())){
            graphCondition.and().andLike(QualityItemDefineInfo::getQualityItemName,"%"+req.getQualityItemName()+"%");
        }
        if(req.getEnabledStatus() != null){
            graphCondition.and().andEqual(QualityItemDefineInfo::getEnabledStatus,req.getEnabledStatus());
        }
        if(!CollectionUtils.isEmpty(req.getBizSceneCodes()) && req.getBizSceneCodes().size() > 0){
            graphCondition.and().andIn(QualityItemDefineInfo::getTenant,req.getBizSceneCodes());
        }
        List<QualityItemDefineInfo> itemDefineInfoList = qualityItemDefineInfoMapper.findAllByConditionHints(graphCondition,
                new Hints<>().addSort("updated_at", Direction.DESC));
        if (CollectionUtils.isEmpty(itemDefineInfoList)){
            return new ArrayList<>();
        }
        return itemDefineInfoList.stream().map(itemDefine->{
            QualityItemDefineResp itemResp = qualityItemDefineStructMapper.mapItemDefineResp(itemDefine);
            QualityProcessKeyVo processKeyVo = configs.getQualityBpmProcessKeyConfig().get(itemResp.getBpmProcessKey());
            if (processKeyVo != null) {
                itemResp.setBpmProcessKeyName(processKeyVo.getProcessName());
            }
            return itemResp;
        }).collect(Collectors.toList());
    }

    /**
     * 分页查询质检项列表
     * @param req
     * @return
     */
    public PageBean<QualityItemDefineResp> queryItemDefinePageBean(QualityItemDefineQueryReq req) {
        int pageNo = req.getPageNum() == null ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNo, pageSize);
        Condition<QualityItemDefineInfo> graphCondition = new Condition<>(QualityItemDefineInfo.class);
        if(StringUtils.isNotBlank(req.getQualityItemCode())){
            String likeStr = StringConvertUtil.escapeLike_(req.getQualityItemCode());
            graphCondition.and().andLike(QualityItemDefineInfo::getQualityItemCode,"%"+likeStr+"%");
        }
        if(StringUtils.isNotBlank(req.getQualityItemName())){
            String likeStr = StringConvertUtil.escapeLike_(req.getQualityItemName());
            graphCondition.and().andLike(QualityItemDefineInfo::getQualityItemName,"%"+likeStr+"%");
        }
        if(req.getEnabledStatus() != null){
            graphCondition.and().andEqual(QualityItemDefineInfo::getEnabledStatus,req.getEnabledStatus());
        }
        if(!CollectionUtils.isEmpty(req.getBizSceneCodes()) && req.getBizSceneCodes().size() > 0){
            graphCondition.and().andIn(QualityItemDefineInfo::getTenant,req.getBizSceneCodes());
        }
        Page<QualityItemDefineInfo> itemDefineInfos = (Page<QualityItemDefineInfo>) qualityItemDefineInfoMapper.findAllByConditionHints(graphCondition,
                new Hints<>().addSort("updated_at", Direction.DESC));
        //转换并返回
        PageBean<QualityItemDefineResp> resultPage = new PageBean<>();
        Set<String> resourceCodeSet = new HashSet<>();
        List<QualityItemDefineResp> itemRespList = itemDefineInfos.stream().map(itemDefine -> {
            QualityItemDefineResp itemResp = qualityItemDefineStructMapper.mapItemDefineResp(itemDefine);
            resourceCodeSet.add(itemResp.getTenant());
            return itemResp;
        }).collect(Collectors.toList());
        // 获取业务场景名称路径
//        Map<String, ResourceDto> resourceDtoMap = authppDelegator.getResourcesByCodes(resourceCodeSet);
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        resultPage.setList(itemRespList.stream().map(itemDefineResp -> {
            QualityProcessKeyVo processKeyVo = configs.getQualityBpmProcessKeyConfig().get(itemDefineResp.getBpmProcessKey());
            if (processKeyVo != null) {
                itemDefineResp.setBpmProcessKeyName(processKeyVo.getProcessName());
            }
            String namePath = itemDefineResp.getTenant();
            if (tenantInfoConfigMap.get(itemDefineResp.getTenant()) != null) {
                namePath = tenantInfoConfigMap.get(itemDefineResp.getTenant()).getTenantName();
            }
            itemDefineResp.setBizSceneCode(itemDefineResp.getTenant());
            itemDefineResp.setBizSceneNamePath(namePath);
            return itemDefineResp;
        }).collect(Collectors.toList()));
        resultPage.setTotal(itemDefineInfos.getTotal());
        return resultPage;
    }
    /**
     * 查询质检项编码和名称
     * @param qualityItemCode
     * @return
     */
    public QualityItemDefineInfo queryQualityItemCode(String qualityItemCode){
        //查询质检项配置是否存在
        Condition<QualityItemDefineInfo> graphCondition = new Condition<>(QualityItemDefineInfo.class);
        graphCondition.and().andEqual(QualityItemDefineInfo::getQualityItemCode,qualityItemCode);
        QualityItemDefineInfo qualityItemDefineInfo = qualityItemDefineInfoMapper.findOne(graphCondition);
        return qualityItemDefineInfo;
    }

    public QualityItemDefineInfo queryQualityItemName(String queryQualityItemName){
        //查询质检项配置是否存在
        Condition<QualityItemDefineInfo> graphCondition = new Condition<>(QualityItemDefineInfo.class);
        graphCondition.and().andEqual(QualityItemDefineInfo::getQualityItemName,queryQualityItemName);
        QualityItemDefineInfo qualityItemDefineInfo = qualityItemDefineInfoMapper.findOne(graphCondition);
        return qualityItemDefineInfo;
    }

    public void addQualityItemDefine(QualityItemDefineSaveReq req) {
        QualityItemDefineInfo itemDefineInfo = new QualityItemDefineInfo();
        BeanUtils.copyProperties(req,itemDefineInfo);
        itemDefineInfo.setTenant(req.getBizSceneCode());
        itemDefineInfo.setUpdatedBy(ParameterThreadLocal.getName());
        itemDefineInfo.setCreatedBy(ParameterThreadLocal.getName());
        qualityItemDefineInfoMapper.save(itemDefineInfo);
    }

    public int deleteQualityItemDefine(Long id) {
        return qualityItemDefineInfoMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据编码获取质检项详情
     * @param qualityItemCode
     * @return
     */
    public QualityItemDefineInfo getQualityItemDefineByCode(String qualityItemCode) {
        Condition<QualityItemDefineInfo> condition = new Condition<>(QualityItemDefineInfo.class);
        condition.and().andEqual(QualityItemDefineInfo::getQualityItemCode,qualityItemCode);
        return qualityItemDefineInfoMapper.findOne(condition);
    }

    public QualityItemDefineInfoVo queryQualityItemDefineData(String qualityItemCode) {
        //查询质检项基本信息
        QualityItemDefineInfo itemDefineInfo = getQualityItemDefineByCode(qualityItemCode);
        if(itemDefineInfo == null) {
            return null;
        }
        // 绑定的违规项和自定义参数的数据
        QualityItemDefineInfoVo defineInfoVo = getBindDataVoByQualityItemCode(qualityItemCode);
        // 组装
        BeanUtils.copyProperties(itemDefineInfo,defineInfoVo);
        // 获取业务场景名称路径
//        ResourceDto resourceDtoMap = authppDelegator.getResourceByCode(itemDefineInfo.getBizSceneCode());
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        TenantInfoConfig tenantInfoConfig = tenantInfoConfigMap.get(itemDefineInfo.getTenant());
        if (tenantInfoConfig != null) {
            defineInfoVo.setBizSceneNamePath(tenantInfoConfig.getTenantName());
        }
        //关联主键详情
        Map<String, QualityUnionPageVo> qualityUnionPageConfig = configs.getQualityUnionPageConfig();
        if(!qualityUnionPageConfig.isEmpty()){
            for (Map.Entry<String, QualityUnionPageVo> stringQualityUnionPageVoEntry : qualityUnionPageConfig.entrySet()) {
                if(stringQualityUnionPageVoEntry.getKey().equals(itemDefineInfo.getUnionPageCode())){
                    QualityUnionPageVo pageVo = stringQualityUnionPageVoEntry.getValue();
                    defineInfoVo.setUnionName(pageVo.getUnionName());
                }
            }
        }
        return defineInfoVo;
    }

    public QualityItemDefineInfoVo getBindDataVoByQualityItemCode(String qualityItemCode) {
        QualityItemDefineInfoVo defineInfoVo = new QualityItemDefineInfoVo();
        defineInfoVo.setQualityItemCode(qualityItemCode);
        //查询自定义参数信息
        List<QualityBindSelfParamVo> bindSelfParamVos = qualityItemBindSelfParamMapper.selectByQualityItemCode(qualityItemCode);
        if(CollectionUtils.isNotEmpty(bindSelfParamVos)){
            List<QualityItemDefineInfoVo.SelfParam> selfParams = bindSelfParamVos.stream().map(selfParamVo -> new QualityItemDefineInfoVo.SelfParam(selfParamVo.getSelfParamCode(), selfParamVo.getSelfParamName())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(selfParams)){
                defineInfoVo.setSelfParams(selfParams);
            }
        }else {
            defineInfoVo.setSelfParams(new ArrayList<>());
        }

        return defineInfoVo;
    }



    public PageBean<QualityParamDefineResp> queryParamList(QualitySelfParamDefineQueryReq req, Integer pageNum, Integer pageSize){
        PageBean<QualityParamDefineResp> resultPage = new PageBean<>();
        if (CollectionUtils.isEmpty(req.getBizSceneCodes())) {
            resultPage.setList(new ArrayList<>());
            return resultPage;
        }
        QualitySelfParamDefine selfParamDefine = qualitySelfParamDefineStructMapper.mapSelfParamDefine(req);
        selfParamDefine.setEnabledStatus(1);
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        PageHelper.startPage(pageNum, pageSize);
        Page<QualitySelfParamDefine> selfParamDefines = (Page<QualitySelfParamDefine>) qualitySelfParamDefineMapper.selectListByConditions(req.getBizSceneCodes(), selfParamDefine);
        //转换并返回
        List<QualityParamDefineResp> respList=new ArrayList<>();
        if(CollectionUtils.isEmpty(selfParamDefines)){
            resultPage.setTotal(0);
        }else {
            selfParamDefines.stream().forEach(param->{
                QualityParamDefineResp defineResp = new QualityParamDefineResp();
                BeanUtils.copyProperties(param,defineResp);
                respList.add(defineResp);
            });
            resultPage.setTotal(selfParamDefines.getTotal());
        }
        resultPage.setList(respList);
        return resultPage;
    }

    public void updateQualityItemDefine(QualityItemDefineSaveReq req){
        QualityItemDefineInfo itemDefineInfo = new QualityItemDefineInfo();
        BeanUtils.copyProperties(req,itemDefineInfo);
        itemDefineInfo.setUpdatedBy(ParameterThreadLocal.getName());
        Condition<QualityItemDefineInfo> condition =new Condition<>(QualityItemDefineInfo.class);
        condition.and().andEqual(QualityItemDefineInfo::getQualityItemCode,req.getQualityItemCode());
        QualityItemDefineInfo defineInfo = qualityItemDefineInfoMapper.findOne(condition);
        if(defineInfo!=null){
            itemDefineInfo.setUpdatedAt(new Date());
            itemDefineInfo.setId(defineInfo.getId());
            qualityItemDefineInfoMapper.updateByPrimaryKey(itemDefineInfo);
        }
    }
}
