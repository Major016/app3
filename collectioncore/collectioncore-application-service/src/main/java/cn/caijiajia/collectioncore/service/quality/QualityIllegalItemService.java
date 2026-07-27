package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalItemSaveReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityClassifyCodesResp;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualityIllegalItemStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.repository.QualityIllegalClassifyBoRepository;
import cn.caijiajia.collectioncore.repository.QualityIllegalItemBoRepository;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 质检违规项服务
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-01-30 11:20
 **/
@Slf4j
@Service
public class QualityIllegalItemService {

    @Autowired
    private QualityIllegalItemBoRepository qualityIllegalItemBoRepository;
    @Resource
    private QualityIllegalItemStructMapper qualityIllegalItemStructMapper;
    @Autowired
    private QualityIllegalClassifyBoRepository qualityIllegalClassifyBoRepository;
    @Autowired
    private DictClient dictClient;
    @Autowired
    private Configs configs;

    /**
     * 分页查询违规项列表
     *
     * @param req
     * @return
     */
    public PageBean<QualityIllegalItemResp> queryIllegalItemPageBean(QualityIllegalItemQueryReq req) {
        // 获取业务场景条件的所有分类
        List<QualityIllegalClassifyVo> classifyAllList = qualityIllegalClassifyBoRepository.getQualityIllegalClassifyDefineList(req.getBizSceneCodes());
        if (CollectionUtils.isEmpty(classifyAllList)) {
            return new PageBean<>();
        }
        List<String> classifyCodes = getSelfAndChildClassifyCodes(req.getBizSceneCodes(), req.getClassifyCodes());
        // 若为空则使用业务场景条件的所有分类
        if (CollectionUtils.isEmpty(classifyCodes)) {
            return new PageBean<>();
        }
        req.setClassifyCodes(classifyCodes);
        return qualityIllegalItemBoRepository.queryIllegalItemPageBean(req);
    }

    /**
     * 获取授权的分类及所有孩子的编码集合
     *
     * @param sceneCodes
     * @param classifyCodes
     * @return
     */
    public List<String> getSelfAndChildClassifyCodes(List<String> sceneCodes, List<String> classifyCodes) {
        // 获取业务场景条件的所有分类
        List<QualityIllegalClassifyVo> classifyAllList = qualityIllegalClassifyBoRepository.getQualityIllegalClassifyDefineList(sceneCodes);
        if (CollectionUtils.isEmpty(classifyAllList)) {
            return null;
        }
        // 若为空则使用业务场景条件的所有分类
        if (CollectionUtils.isEmpty(classifyCodes)) {
            return classifyAllList.stream().map(QualityIllegalClassifyVo::getClassifyCode).collect(Collectors.toList());
        } else {
            Set<String> classifyCodeSets = new HashSet<>();
            classifyCodes.stream().forEach(parentCode -> classifyCodeSets.addAll(qualityIllegalClassifyBoRepository.findChildrenClassifyCode(parentCode, classifyAllList)));
            if (CollectionUtils.isEmpty(classifyCodeSets)) {
                return null;
            }
            return classifyCodeSets.stream().collect(Collectors.toList());
        }
    }

    /**
     * 获取授权的分类及所有孩子的编码集合
     *
     * @param queryReq
     * @return
     */
    public QualityClassifyCodesResp getClassifyCodes(QualityOrderInfoQueryReq queryReq) {
        QualityClassifyCodesResp resp = new QualityClassifyCodesResp();
        // 获取业务场景条件的所有分类
        List<QualityIllegalClassifyVo> classifyAllList = qualityIllegalClassifyBoRepository.getQualityIllegalClassifyDefineList(queryReq.getBizSceneCode());
        if (CollectionUtils.isEmpty(classifyAllList)) {
            return null;
        }
        // 若为空则使用业务场景条件的所有分类
        if (CollectionUtils.isEmpty(queryReq.getClassifyCodes())) {
            List<String> classifyCodes = classifyAllList.stream().map(QualityIllegalClassifyVo::getClassifyCode).collect(Collectors.toList());
            resp.setClassifyCodes(classifyCodes);
            resp.setIsQuery(1);
            return resp;
        } else {
            Set<String> classifyCodeSets = new HashSet<>();
            queryReq.getClassifyCodes().stream().forEach(parentCode -> classifyCodeSets.addAll(qualityIllegalClassifyBoRepository.findChildrenClassifyCode(parentCode, classifyAllList)));
            if (CollectionUtils.isEmpty(classifyCodeSets)) {
                return null;
            }
            List<String> classifyCodesResp = classifyCodeSets.stream().collect(Collectors.toList());
            resp.setClassifyCodes(classifyCodesResp);
            return resp;
        }
    }

    /**
     * 根据代码查询
     *
     * @param itemCode
     * @return
     */
    public QualityIllegalItemResp getIllegalItemDefineByCode(String itemCode) {
        QualityIllegalItemDefine itemDefine = qualityIllegalItemBoRepository.getIllegalItemDefineByCode(itemCode);
        if (itemDefine != null) {
            return qualityIllegalItemStructMapper.mapIllegalItemResp(itemDefine);
        }
        return null;
    }

    /**
     * 新增违规项信息
     *
     * @param req
     */
    public void addIllegalItemDefine(QualityIllegalItemSaveReq req) {
        /**
         * 1.校验
         * 2.保存
         */
        String itemCode = req.getIllegalItemCode();
        String itemName = req.getIllegalItemName();
        List<QualityIllegalItemDefine> itemDefineList = qualityIllegalItemBoRepository.getIllegalItemDefineByCodeOrName(itemCode, itemName);
        if (!CollectionUtils.isEmpty(itemDefineList)) {
            List<String> codes = itemDefineList.stream().filter(e -> itemCode.equals(e.getIllegalItemCode()))
                    .map(QualityIllegalItemDefine::getIllegalItemCode).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(codes)) {
                // 编码重复话术
                throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_CODE_DUPLICATE_ERROR_CODE, "该违规项编码重复");
            }
            List<String> names = itemDefineList.stream().filter(e -> itemName.equals(e.getIllegalItemName()))
                    .map(QualityIllegalItemDefine::getIllegalItemCode).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(names)) {
                // 名称重复话术
                throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_NAME_DUPLICATE_ERROR_CODE, "该违规项名称重复");
            }
        }
        if (qualityIllegalClassifyBoRepository.getClassifyDefineByCode(req.getClassifyCode()) == null) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "该违规分类不存在");
        }
        QualityIllegalItemDefine itemDefine = qualityIllegalItemStructMapper.mapIllegalItemDefine(req);
        itemDefine.setTenant(req.getBizSceneCode());
        itemDefine.setUpdatedBy(ParameterThreadLocal.getName());
        itemDefine.setCreatedBy(ParameterThreadLocal.getName());
        qualityIllegalItemBoRepository.saveIllegalItemDefine(itemDefine);
    }

    /**
     * 更新违规项信息
     *
     * @param req
     */
    public void updateIllegalItemDefine(QualityIllegalItemSaveReq req) {
        QualityIllegalItemDefine itemDefineDb = qualityIllegalItemBoRepository.getIllegalItemDefineByCode(req.getIllegalItemCode());
        String itemName = req.getIllegalItemName();
        if (itemDefineDb == null) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_CODE_DUPLICATE_ERROR_CODE, "该违规项不存在");
        }
        if (!itemDefineDb.getIllegalItemName().equals(itemName)) {
            QualityIllegalItemDefine itemDefine = qualityIllegalItemBoRepository.getIllegalItemDefineByName(itemName);
            if (itemDefine != null && itemDefine.getIllegalItemName() != null) {
                // 名称重复话术
                throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_NAME_DUPLICATE_ERROR_CODE, "该违规项名称重复");
            }
        }
        String classifyCode = req.getClassifyCode();
        if (!itemDefineDb.getClassifyCode().equals(classifyCode)) {
            if (qualityIllegalClassifyBoRepository.getClassifyDefineByCode(req.getClassifyCode()) == null) {
                throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "该违规分类不存在");
            }
        }
        String bizSceneCode = req.getBizSceneCode();
        if (!itemDefineDb.getTenant().equals(bizSceneCode)) {
            // 违规分类变更导致业务场景改变的话术
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "业务场景不可修改，请重新选择适合的违规分类");
        }
        QualityIllegalItemDefine itemDefine = qualityIllegalItemStructMapper.mapIllegalItemDefine(req);
        itemDefine.setTenant(req.getBizSceneCode());
        itemDefine.setId(itemDefineDb.getId());
        itemDefine.setUpdatedBy(ParameterThreadLocal.getName());
        itemDefine.setCreatedBy(ParameterThreadLocal.getName());
        qualityIllegalItemBoRepository.updateIllegalItemDefineById(itemDefine);
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    public int deleteIllegalItemById(Long id) {
        return qualityIllegalItemBoRepository.deleteIllegalItemById(id);
    }

    public Long checkIllegalItem(String bizSceneCode, List<String> illegalItemList) {
        return qualityIllegalItemBoRepository.checkIllegalItem(bizSceneCode, illegalItemList);
    }

    public List<Object> illegalLevel() {
        LinkedHashMap<String, DictItem> dictItemByCodeLevel = dictClient.getDictItemByCodeLevel(configs.getQualityIllegalLevel(), 0);
        if (MapUtils.isEmpty(dictItemByCodeLevel)) {
            return Collections.emptyList();
        }
        return Arrays.asList(dictItemByCodeLevel.values().toArray());
    }
}
