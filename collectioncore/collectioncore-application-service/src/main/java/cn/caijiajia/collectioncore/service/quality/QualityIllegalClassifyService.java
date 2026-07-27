package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.QualityIllegalClassifyQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalClassifySaveReq;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualityIllegalClassifyStructMapper;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalClassifyDefine;
import cn.caijiajia.collectioncore.repository.QualityIllegalClassifyBoRepository;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class QualityIllegalClassifyService {

    @Resource
    private QualityIllegalClassifyStructMapper qualityIllegalClassifyStructMapper;

    @Resource
    private QualityIllegalClassifyBoRepository qualityIllegalClassifyBoRepository;

    @Autowired
    private Configs configs;

    /**
     * 获取违规树
     * @param req
     * @return
     */
    public List<QualityIllegalClassifyVo> queryIllegalClassifyTree(QualityIllegalClassifyQueryReq req) {
        List<QualityIllegalClassifyVo> classifyVoList = qualityIllegalClassifyBoRepository.listClassifyTreeBySceneCodes(req.getBizSceneCodes());
        Set<String> resourceCodeSet = classifyVoList.stream().map(QualityIllegalClassifyVo::getBizSceneCode).collect(Collectors.toSet());;
        // 获取业务场景名称路径
//        Map<String, ResourceDto> resourceDtoMap = authppDelegator.getResourcesByCodes(resourceCodeSet);
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        return classifyVoList.stream().map(classifyVo -> {
            if (tenantInfoConfigMap.get(classifyVo.getBizSceneCode()) != null) {
                classifyVo.setBizSceneNamePath(tenantInfoConfigMap.get(classifyVo.getBizSceneCode()).getTenantName());
            }
            return classifyVo;
        }).collect(Collectors.toList());
    }

    /**
     * 根据编码查询
     * @param classifyCode
     * @return
     */
    public QualityIllegalClassifyVo getIllegalClassifyByCode(String classifyCode) {
        List<QualityIllegalClassifyVo> classifyVoList = qualityIllegalClassifyBoRepository.getClassifyByClassifyCode(classifyCode);
        if (CollectionUtils.isEmpty(classifyVoList)) {
            return null;
        }
//        Set<String> resourceCodeSet = classifyVoList.stream().map(QualityIllegalClassifyVo::getBizSceneCode).collect(Collectors.toSet());;
        // 获取业务场景名称路径
//        Map<String, ResourceDto> resourceDtoMap = authppDelegator.getResourcesByCodes(resourceCodeSet);
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        QualityIllegalClassifyVo classifyVo = classifyVoList.get(0);
        if (tenantInfoConfigMap.get(classifyVo.getBizSceneCode()) != null) {
            classifyVo.setBizSceneNamePath(tenantInfoConfigMap.get(classifyVo.getBizSceneCode()).getTenantName());
        }
        return classifyVo;
    }

    public void addClassifyDefine(QualityIllegalClassifySaveReq saveReq) {
        /** 1、校验
         * 上级违规分类-有值则存在
         * 分类名称不能重复
         * 业务场景有效性（TODO）
         * 2、分类定义和场景授权保存
         */
        String parentCode = saveReq.getParentClassifyCode();
        String classifyName = saveReq.getClassifyName();
        if (StringUtils.isNotBlank(parentCode)) {
            if(qualityIllegalClassifyBoRepository.getClassifyDefineByCode(parentCode) == null){
                throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "上级违规分类不存在");
            }
        }
        if(qualityIllegalClassifyBoRepository.getClassifyDefineByName(classifyName) != null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_NAME_DUPLICATE_ERROR_CODE, "违规分类名称不能重复");
        }
        QualityIllegalClassifyDefine saveClassifyDefine = qualityIllegalClassifyStructMapper.mapIllegalClassifyDefine(saveReq);
        saveClassifyDefine.setUpdatedBy(ParameterThreadLocal.getName());
        saveClassifyDefine.setCreatedBy(ParameterThreadLocal.getName());
        saveClassifyDefine.setClassifyCode(qualityIllegalClassifyBoRepository.genNextClassifyCode());
        // 保存
        qualityIllegalClassifyBoRepository.saveClassifyDefine(saveReq.getBizSceneCode(), saveClassifyDefine);
    }

    public void updateClassifyDefine(QualityIllegalClassifySaveReq saveReq) {
        /** 1、校验
         * id存在
         * 分类名称不能重复-唯一约束
         * 2、分类定义保存
         */
        if (saveReq.getId() == null) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "违规分类ID不能为空");
        }
        if(qualityIllegalClassifyBoRepository.getClassifyDefineByName(saveReq.getClassifyName()) != null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_NAME_DUPLICATE_ERROR_CODE, "违规分类名称不能重复");
        }
        QualityIllegalClassifyDefine saveClassifyDefine = QualityIllegalClassifyDefine.builder()
                .id(saveReq.getId())
                .classifyName(saveReq.getClassifyName())
                .updatedBy(ParameterThreadLocal.getName())
                .updatedAt(new Date())
                .build();
        // 保存
        qualityIllegalClassifyBoRepository.updateClassifyDefineById(saveClassifyDefine);
    }

    public int deleteIllegalClassifyById(Long id) {
        return qualityIllegalClassifyBoRepository.deleteIllegalClassifyById(id);
    }
}
