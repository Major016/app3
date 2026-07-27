package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.QualityBizSceneAuthUnionReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineSaveReq;
import cn.caijiajia.collectioncore.common.resp.QualityAuthBizSceneResp;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamDefineResp;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualitySelfParamDefineStructMapper;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.domain.enums.BizSceneAuthType;
import cn.caijiajia.collectioncore.domain.enums.QualitySelfParamType;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityBizSceneAuthRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.collectioncore.repository.QualitySelfParamDefineBoRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 自定义参数服务类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-07 11:36
 **/
@Slf4j
@Service
public class QualitySelfParamService {

    @Autowired
    private QualitySelfParamDefineBoRepository qualitySelfParamDefineBoRepository;
    @Resource
    private QualitySelfParamDefineStructMapper qualitySelfParamDefineStructMapper;


    @Autowired
    private Configs configs;

    /**
     * 分页查询自定义参数列表
     * @param req
     * @return
     */
    public PageBean<QualitySelfParamDefineResp> querySelfParamDefinePageBean(QualitySelfParamDefineQueryReq req) {
        return qualitySelfParamDefineBoRepository.querySelfParamDefinePageBean(req, req.getPageNum(), req.getPageSize());
    }

    /**
     * 根据参数代码查询
     * @param paramCode
     * @return
     */
    public QualitySelfParamDefineResp getSelfParamDefineByCode(String paramCode) {
        if (StringUtils.isBlank(paramCode)) {
            return null;
        }
        QualitySelfParamDefine paramDefine = qualitySelfParamDefineBoRepository.getSelfParamDefineByCode(paramCode);
        if (paramDefine != null) {
            return qualitySelfParamDefineStructMapper.mapSelfParamDefineResp(paramDefine);
        }
        return null;
    }

    /**
     * 新增自定义参数信息
     * @param req
     */
    public void addSelfParamDefine(QualitySelfParamDefineSaveReq req){
        if (qualitySelfParamDefineBoRepository.getSelfParamDefineByCode(req.getSelfParamCode()) != null) {
            // 重复话术
            throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_EXIST_ERROR_CODE, "该自定义参数代码重复！");
        }
        if (qualitySelfParamDefineBoRepository.getSelfParamDefineByName(req.getSelfParamName()) != null) {
            // 重复话术
            throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_EXIST_ERROR_CODE, "该自定义参数名称重复！");
        }
        QualitySelfParamDefine selfParamDefine = qualitySelfParamDefineStructMapper.mapSelfParamDefine(req);
        selfParamDefine.setUpdatedBy(ParameterThreadLocal.getName());
        selfParamDefine.setCreatedBy(ParameterThreadLocal.getName());
        // 枚举时Values重复校验前端处理
        if (QualitySelfParamType.ENUMERATION.name().equals(req.getSelfParamType())) {
            selfParamDefine.setSelfParamValues(JSONObject.toJSONString(validateEnumParamValues(req.getParamValues())));
        }
        qualitySelfParamDefineBoRepository.saveSelfParamDefine(selfParamDefine);
    }

    /**
     * 更新违规项信息
     * @param req
     */
    public void updateSelfParamDefine(QualitySelfParamDefineSaveReq req){
        QualitySelfParamDefine selfParamDefineDb = qualitySelfParamDefineBoRepository.getSelfParamDefineByCode(req.getSelfParamCode());
        if (selfParamDefineDb == null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_EXIST_ERROR_CODE, "该自定义参数不存在");
        }
        String paramName = req.getSelfParamName();
        if (!paramName.equals(selfParamDefineDb.getSelfParamName())){
            if (qualitySelfParamDefineBoRepository.getSelfParamDefineByName(paramName) != null) {
                throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_EXIST_ERROR_CODE, "该自定义参数名称重复！");
            }
        }
        QualitySelfParamDefine paramDefine = qualitySelfParamDefineStructMapper.mapSelfParamDefine(req);
        paramDefine.setId(selfParamDefineDb.getId());
        paramDefine.setUpdatedBy(ParameterThreadLocal.getName());
        paramDefine.setUpdatedAt(new Date());
        // 枚举时Values重复校验前端处理
        if (QualitySelfParamType.ENUMERATION.name().equals(req.getSelfParamType())) {
            paramDefine.setSelfParamValues(JSONObject.toJSONString(validateEnumParamValues(req.getParamValues())));
        }
        qualitySelfParamDefineBoRepository.updateSelfParamDefineById(paramDefine);
    }

    private List<JSONObject> validateEnumParamValues(List<JSONObject> paramValues) {
        if (paramValues == null) {
            // 空校验
            throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_ENUM_VALUES_ERROR_CODE, "该枚举类型的自定义参数的不能为空！");
        }
        if (paramValues.size() < 1) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_SELF_PARAM_ENUM_VALUES_ERROR_CODE, "该自定义参数的枚举值不能为空！");
        }
        return paramValues;
    }

    /**
     * 自定义参数授权
     * @param req
     * @return
     */
    public int selfParamAuthBizScene(QualityBizSceneAuthUnionReq req){
        List<String> bizSceneCodes = req.getBizSceneCodes();
        String authUnionCode = req.getAuthUnionCode();
        if (CollectionUtils.isEmpty(bizSceneCodes)) {
            // 删空该自定义参数的授权
            return qualitySelfParamDefineBoRepository.batchDeleteSelfParamAuthBizScene(BizSceneAuthType.PARAM, authUnionCode);
        }
        List<QualityBizSceneAuthRecord> authRecordList = bizSceneCodes.stream()
                .distinct().map(bizSceneCode -> QualityBizSceneAuthRecord.builder()
                        .authType(BizSceneAuthType.PARAM.name())
                .authUnionCode(authUnionCode)
                .tenant(bizSceneCode)
                .createdBy(ParameterThreadLocal.getName())
                .updatedBy(ParameterThreadLocal.getName())
                .build()).collect(Collectors.toList());
        // 先删除后保存
        int delRows = qualitySelfParamDefineBoRepository.batchDeleteSelfParamAuthBizScene(BizSceneAuthType.PARAM, authUnionCode);
        log.info("自定义参数授权操作删除代码[{}]的关联记录数为[{}]", authUnionCode, delRows);
        return qualitySelfParamDefineBoRepository.batchSaveSelfParamAuthBizScene(authRecordList);
    }

    public List<QualityAuthBizSceneResp> getSelfParamAuthList(String selfParamCode) {
        if (StringUtils.isBlank(selfParamCode)) {
            return new ArrayList<>();
        }
        List<QualityBizSceneAuthRecord> authRecordList = qualitySelfParamDefineBoRepository.getAuthRecordsBySelfParamCode(selfParamCode);
        if (CollectionUtils.isEmpty(authRecordList)){
            return new ArrayList<>();
        }
        // 获取业务场景编码
        Set<String> bizSceneCodes = authRecordList.stream()
                .map(QualityBizSceneAuthRecord::getTenant).collect(Collectors.toSet());

//        Map<String, ResourceDto> resourceDtoMap = authppDelegator.getResourcesByCodes(bizSceneCodes);
//        if (resourceDtoMap == null || resourceDtoMap.size() == 0){
//            return new ArrayList<>();
//        }
        List<QualityAuthBizSceneResp> result = new ArrayList<>();
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        for(String bizCode: bizSceneCodes) {
            TenantInfoConfig tenantInfoConfig = tenantInfoConfigMap.get(bizCode);
            result.add(QualityAuthBizSceneResp.builder()
                    .bizSceneCode(tenantInfoConfig.getTenantCode())
                    .bizSceneNamePath(tenantInfoConfig.getTenantName())
                    .build());
        }
        // 转换返回
        return result;
    }

    public QualitySelfParamResp querySelfParamList(){
        return qualitySelfParamDefineBoRepository.querySelfParamList();
    }
}
