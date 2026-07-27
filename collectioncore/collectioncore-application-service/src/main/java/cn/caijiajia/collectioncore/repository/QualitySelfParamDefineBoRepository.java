package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamDefineResp;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.QualitySelfParamDefineStructMapper;
import cn.caijiajia.collectioncore.domain.enums.BizSceneAuthType;
import cn.caijiajia.collectioncore.domain.enums.EnableStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityBizSceneAuthRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindSelfParamMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualitySelfParamDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityBizSceneAuthRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemBindSelfParam;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.collectioncore.util.StringConvertUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 自定义参数仓储
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-07 10:07
 **/
@Slf4j
@Repository
public class QualitySelfParamDefineBoRepository {

    @Autowired
    private QualitySelfParamDefineStructMapper qualitySelfParamDefineStructMapper;
    @Resource
    private QualitySelfParamDefineMapper qualitySelfParamDefineMapper;
    @Resource
    private QualityBizSceneAuthRecordMapper qualityBizSceneAuthRecordMapper;
    @Resource
    private QualityItemBindSelfParamMapper qualityItemBindSelfParamMapper;


    /**
     * 分页查询列表
     * @param queryReq
     * @param pageNo
     * @param pageSize
     * @return
     */
    public PageBean<QualitySelfParamDefineResp> querySelfParamDefinePageBean(QualitySelfParamDefineQueryReq queryReq, Integer pageNo, Integer pageSize) {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
        PageHelper.startPage(pageNo, pageSize);
        Condition<QualitySelfParamDefine> graphCond = new Condition<>(QualitySelfParamDefine.class);
        if (StringUtils.isNotBlank(queryReq.getSelfParamCode())) {
            String likeStr = StringConvertUtil.escapeLike_(queryReq.getSelfParamCode());
            graphCond.and().andLike(QualitySelfParamDefine::getSelfParamCode, "%"+likeStr+"%");
        }
        if (StringUtils.isNotBlank(queryReq.getSelfParamName())) {
            String likeStr = StringConvertUtil.escapeLike_(queryReq.getSelfParamName());
            graphCond.and().andLike(QualitySelfParamDefine::getSelfParamName, "%"+likeStr+"%");
        }
        if (StringUtils.isNotBlank(queryReq.getSelfParamType())) {
            graphCond.and().andEqual(QualitySelfParamDefine::getSelfParamType, queryReq.getSelfParamType());
        }
        if (queryReq.getEnabledStatus() != null) {
            graphCond.and().andEqual(QualitySelfParamDefine::getEnabledStatus, queryReq.getEnabledStatus());
        }
        Page<QualitySelfParamDefine> selfParamDefinesPage = (Page<QualitySelfParamDefine>) qualitySelfParamDefineMapper.findAllByConditionHints(graphCond,
                new Hints<>().addSort("updated_at", Direction.DESC));
        PageBean<QualitySelfParamDefineResp> resultPage = new PageBean<>();
        if (CollectionUtils.isEmpty(selfParamDefinesPage)){
            return resultPage;
        }
        //转换并返回
        resultPage.setList(selfParamDefinesPage.stream().map(qualitySelfParamDefineStructMapper::mapSelfParamDefineResp).collect(Collectors.toList()));
        resultPage.setTotal(selfParamDefinesPage.getTotal());
        return resultPage;
    }

    public QualitySelfParamDefine getSelfParamDefineByCode(String paramCode){
        Condition<QualitySelfParamDefine> graphCond = new Condition<>(QualitySelfParamDefine.class);
        graphCond.and().andEqual(QualitySelfParamDefine::getSelfParamCode, paramCode);
        return qualitySelfParamDefineMapper.findOne(graphCond);
    }

    public QualitySelfParamDefine getSelfParamDefineByName(String paramName){
        Condition<QualitySelfParamDefine> graphCond = new Condition<>(QualitySelfParamDefine.class);
        graphCond.and().andEqual(QualitySelfParamDefine::getSelfParamName, paramName);
        return qualitySelfParamDefineMapper.findOne(graphCond);
    }

    public int saveSelfParamDefine(QualitySelfParamDefine paramDefine) {
        int saveCount = qualitySelfParamDefineMapper.save(paramDefine);
        return saveCount;
    }

    public int updateSelfParamDefineById(QualitySelfParamDefine paramDefine){
        // 禁用时，校验质检项是否有引用
        if (EnableStatus.DISABLE.getCode() == paramDefine.getEnabledStatus()) {
            Condition<QualityItemBindSelfParam> bindSelfParamCondition = new Condition<>(QualityItemBindSelfParam.class);
            bindSelfParamCondition.and()
                    .andEqual(QualityItemBindSelfParam::getSelfParamCode, paramDefine.getSelfParamCode());
            List<QualityItemBindSelfParam> bindSelfParams = qualityItemBindSelfParamMapper.findAllByCondition(bindSelfParamCondition);
            if (!CollectionUtils.isEmpty(bindSelfParams)) {
                List<String> qualityItemCodes = bindSelfParams.stream()
                        .map(QualityItemBindSelfParam::getQualityItemCode).distinct().collect(Collectors.toList());
                String errMsg = String.format("该参数字段已被【%s】质检项引用，不可禁用！", Joiner.on(",").join(qualityItemCodes));
                throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_EXIST_ERROR_CODE, errMsg);
            }
        }
        return qualitySelfParamDefineMapper.updateByPrimaryKey(paramDefine);
    }

    public int batchSaveSelfParamAuthBizScene(List<QualityBizSceneAuthRecord> authBizSceneRecords){
        return qualityBizSceneAuthRecordMapper.saveAll(authBizSceneRecords);
    }

    public int batchDeleteSelfParamAuthBizScene(BizSceneAuthType authType, String authUnionCode){
        Condition<QualityBizSceneAuthRecord> authRecordDelCondition = new Condition<>(QualityBizSceneAuthRecord.class);
        authRecordDelCondition.and().andEqual(QualityBizSceneAuthRecord::getAuthUnionCode, authUnionCode)
                .andEqual(QualityBizSceneAuthRecord::getAuthType, authType.name());
        return qualityBizSceneAuthRecordMapper.delete(authRecordDelCondition);
    }

    public List<QualityItemBindSelfParam> queryByQualityItemCode(String qualityItemCode) {
        Condition<QualityItemBindSelfParam> condition = new Condition<>(QualityItemBindSelfParam.class);
        condition.and().andEqual(QualityItemBindSelfParam::getQualityItemCode,qualityItemCode);
        List<QualityItemBindSelfParam> selfParamList = qualityItemBindSelfParamMapper.findAllByCondition(condition);
        return selfParamList;
    }

    public void deleteByIds(List<Long> ids) {
        qualityItemBindSelfParamMapper.deleteByPrimaryKeys(ids);
    }

    public void addQualityItemBindSelfParams(QualityItemDefineSaveReq req){
        if(CollectionUtils.isEmpty(req.getSelfParams())){
            return;
        }
        List<QualityItemBindSelfParam> selfParamList = new ArrayList<>();
        req.getSelfParams().forEach(code->{
            QualityItemBindSelfParam selfParam =new QualityItemBindSelfParam();
            selfParam.setQualityItemCode(req.getQualityItemCode());
            selfParam.setCreatedBy(ParameterThreadLocal.getName());
            selfParam.setUpdatedBy(ParameterThreadLocal.getName());
            selfParam.setSelfParamCode(code);
            selfParamList.add(selfParam);
        });
        if(CollectionUtils.isNotEmpty(selfParamList)){
            qualityItemBindSelfParamMapper.saveAll(selfParamList);
        }
    }

    public void updateSelfParamDefine(String qualityItemCode,List<String> selfParamCodes){
        if(CollectionUtils.isEmpty(selfParamCodes)){
            return;
        }
        List<QualityItemBindSelfParam> paramList = new ArrayList<>();
        for (String selfParamCode : selfParamCodes) {
            if (!isSelfParam(selfParamCode)) {
                continue;
            }
            QualityItemBindSelfParam qualityItemBindSelfParam = new QualityItemBindSelfParam();
            qualityItemBindSelfParam.setSelfParamCode(selfParamCode);
            qualityItemBindSelfParam.setQualityItemCode(qualityItemCode);
            qualityItemBindSelfParam.setUpdatedBy(ParameterThreadLocal.getName());
            qualityItemBindSelfParam.setCreatedBy(ParameterThreadLocal.getName());
            qualityItemBindSelfParam.setUpdatedAt(new Date());
            paramList.add(qualityItemBindSelfParam);
        }
        if(CollectionUtils.isNotEmpty(paramList)){
            qualityItemBindSelfParamMapper.saveAll(paramList);
        }
    }

    /**
     * 根据自定义参数编码获取授权列表
     * @param selfParamCode
     * @return
     */
    public List<QualityBizSceneAuthRecord> getAuthRecordsBySelfParamCode(String selfParamCode) {
        Condition<QualityBizSceneAuthRecord> condition = new Condition<>(QualityBizSceneAuthRecord.class);
        condition.and().andEqual(QualityBizSceneAuthRecord::getAuthUnionCode, selfParamCode)
                .andEqual(QualityBizSceneAuthRecord::getAuthType, BizSceneAuthType.PARAM.name());
        return qualityBizSceneAuthRecordMapper.findAllByCondition(condition);
    }

    public Boolean isSelfParam(String selfParamCode){
        Condition<QualitySelfParamDefine> condition =new Condition<>(QualitySelfParamDefine.class);
        condition.and().andEqual(QualitySelfParamDefine::getSelfParamCode,selfParamCode)
                .andEqual(QualitySelfParamDefine::getEnabledStatus,1);
        QualitySelfParamDefine itemDefine = qualitySelfParamDefineMapper.findOne(condition);
        if(Objects.nonNull(itemDefine)){
            return true;
        }
        return false;
    }

    public QualitySelfParamResp querySelfParamList(){
       Condition<QualitySelfParamDefine> condition =new Condition<>(QualitySelfParamDefine.class);
       condition.and().andEqual(QualitySelfParamDefine::getEnabledStatus,1);
       List<QualitySelfParamDefine> selfParamDefineList = qualitySelfParamDefineMapper.findAllByCondition(condition);
       QualitySelfParamResp qualitySelfParamResp =new QualitySelfParamResp();
       if(CollectionUtils.isEmpty(selfParamDefineList)){
           qualitySelfParamResp.setData(new ArrayList<>());
           return qualitySelfParamResp;
       }
       List<QualitySelfParamResp.QualitySelfParam> qualitySelfParamList = selfParamDefineList.stream().map(selfCode -> {
            QualitySelfParamResp.QualitySelfParam qualitySelfParam = new QualitySelfParamResp.QualitySelfParam();
            qualitySelfParam.setKey(selfCode.getSelfParamCode());
            qualitySelfParam.setName(selfCode.getSelfParamName());
            qualitySelfParam.setType("string");
            qualitySelfParam.setRequired(Boolean.FALSE);
            return qualitySelfParam;
        }).collect(Collectors.toList());
        qualitySelfParamResp.setData(qualitySelfParamList);
        return qualitySelfParamResp;
    }
}
