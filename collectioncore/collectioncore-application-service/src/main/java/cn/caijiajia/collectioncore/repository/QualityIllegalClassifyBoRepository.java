package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyDto;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.domain.enums.BizSceneAuthType;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityBizSceneAuthRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityIllegalClassifyDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityIllegalItemDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityBizSceneAuthRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalClassifyDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 违规分类仓储
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-01-29 10:45
 **/
@Slf4j
@Repository
public class QualityIllegalClassifyBoRepository {

    @Resource
    private QualityIllegalClassifyDefineMapper qualityIllegalClassifyDefineMapper;
    @Resource
    private QualityBizSceneAuthRecordMapper qualityBizSceneAuthRecordMapper;
    @Resource
    private QualityIllegalItemDefineMapper qualityIllegalItemDefineMapper;


    public List<QualityIllegalClassifyDto> getAllClassifyDtoTree() {
        List<QualityIllegalClassifyVo> retList = new ArrayList<>();
        List<QualityIllegalClassifyVo> classifyItemList = qualityIllegalClassifyDefineMapper.getAllIllegalClassifyVo();
        for (QualityIllegalClassifyVo child : classifyItemList) {
            if (StringUtils.isEmpty(child.getParentClassifyCode())) {
                retList.add(child);
            }else {
                retList.add(findParent(child, classifyItemList));
            }
        }
        // 处理名称路径
        List<QualityIllegalClassifyDto> retDtoList = retList.stream().map(item -> QualityIllegalClassifyDto.builder()
                 .classifyCode(item.getClassifyCode())
                 .classifyName(item.getClassifyName())
                 .classifyNamePath(StringUtils.removeFirst(buildClassifyNamePath(item), "/"))
                 .build()).collect(Collectors.toList());
        return retDtoList;
    }

    private String buildClassifyNamePath(QualityIllegalClassifyVo child){
        if (child == null) {
            return "";
        }
        return buildClassifyNamePath(child.getParent()) + "/" + child.getClassifyName();
    }

    /**
     * 获取父级违规分类
     * @param child
     * @param classifyItems
     * @return
     */
    private QualityIllegalClassifyVo findParent(QualityIllegalClassifyVo child, List<QualityIllegalClassifyVo> classifyItems) {
        for (QualityIllegalClassifyVo parent : classifyItems) {
            if (child.getParentClassifyCode().equals(parent.getClassifyCode())) {
                child.setParent(findParent(parent, classifyItems));
            }
        }
        return child;
    }

    public QualityIllegalClassifyDefine getClassifyDefineByCode(String classifyCode) {
        if (classifyCode == null) {
            classifyCode = "";
        }
        Condition<QualityIllegalClassifyDefine> graphCond = new Condition<>(QualityIllegalClassifyDefine.class);
        graphCond.and().andEqual(QualityIllegalClassifyDefine::getClassifyCode, classifyCode)
                .andEqual(QualityIllegalClassifyDefine::getDelFlag, 0);
        return qualityIllegalClassifyDefineMapper.findOne(graphCond);
    }

    public QualityIllegalClassifyDefine getClassifyDefineByName(String classifyName) {
        Condition<QualityIllegalClassifyDefine> graphCond = new Condition<>(QualityIllegalClassifyDefine.class);
        graphCond.and().andEqual(QualityIllegalClassifyDefine::getClassifyName, classifyName)
                .andEqual(QualityIllegalClassifyDefine::getDelFlag, 0);;
        return qualityIllegalClassifyDefineMapper.findOne(graphCond);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int saveClassifyDefine(String bizSceneCode, QualityIllegalClassifyDefine saveClassifyDefine) {
        int saveCount = qualityIllegalClassifyDefineMapper.save(saveClassifyDefine);
        // 保存授权关系
        QualityBizSceneAuthRecord sceneAuthRecord = QualityBizSceneAuthRecord.builder()
                .authType(BizSceneAuthType.CLASSIFY.name())
                .authUnionCode(saveClassifyDefine.getClassifyCode())
                .tenant(bizSceneCode)
                .createdBy(saveClassifyDefine.getCreatedBy())
                .build();
        qualityBizSceneAuthRecordMapper.save(sceneAuthRecord);
        return saveCount;
    }

    /**
     * 生成违规编码，格式：WGFL+yyyyMMDD+当前最大ID+1，如WGFL2022012991
     */
    public String genNextClassifyCode() {
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMD);
        QualityIllegalClassifyDefine classifyDefine = qualityIllegalClassifyDefineMapper.selectMaxClassifyDefineId();
        if (classifyDefine == null || classifyDefine.getId() == null) {
            return "WGFL" + today + "01";
        }
        long finalClassifyDefineId = classifyDefine.getId() + 1;
        return "WGFL" + today + finalClassifyDefineId;
    }

    /**
     * 更新
     * @param saveClassifyDefine
     */
    public void updateClassifyDefineById(QualityIllegalClassifyDefine saveClassifyDefine) {
        qualityIllegalClassifyDefineMapper.updateByPrimaryKey(saveClassifyDefine);
    }

    /**
     * 获取违规分类详情
     * @param classifyCode
     * @return
     */
    public List<QualityIllegalClassifyVo> getClassifyByClassifyCode(String classifyCode) {
        return qualityIllegalClassifyDefineMapper.selectClassifyByClassifyCode(classifyCode);
    }

    /**
     * 获取子违规分类编码
     * @param parentClassifyCode
     * @param classifyItems
     * @return
     */
    public Set<String> findChildrenClassifyCode(String parentClassifyCode, List<QualityIllegalClassifyVo> classifyItems) {
        Set<String> classifyCodes = new HashSet<>();
        classifyCodes.add(parentClassifyCode);
        classifyItems.stream().forEach(classifyItem -> {
            if (parentClassifyCode.equals(classifyItem.getParentClassifyCode())) {
                classifyCodes.addAll(findChildrenClassifyCode(classifyItem.getClassifyCode(), classifyItems));
            }
        });
        return classifyCodes;
    }

    /**
     * 获取违规分类列表树
     * @param sceneCodes
     * @return
     */
    public List<QualityIllegalClassifyVo> listClassifyTreeBySceneCodes(List<String> sceneCodes) {
        return toIllegalClassifyTree(getQualityIllegalClassifyDefineList(sceneCodes));
    }

    /**
     * 获取违规分类列表
     * @param sceneCodes
     * @return
     */
    public List<QualityIllegalClassifyVo> getQualityIllegalClassifyDefineList(List<String> sceneCodes) {
        return qualityIllegalClassifyDefineMapper.selectClassifyBySceneCodes(sceneCodes);
    }

    /**
     * 获取子违规分类
     * @param parent
     * @param classifyItems
     * @return
     */
    private QualityIllegalClassifyVo findChildren(QualityIllegalClassifyVo parent, List<QualityIllegalClassifyVo> classifyItems) {
        for (QualityIllegalClassifyVo child : classifyItems) {
            if (parent.getClassifyCode().equals(child.getParentClassifyCode())) {
                parent.getChildren().add(findChildren(child, classifyItems));
            }
        }
        return parent;
    }

    /**
     * 构造违规分类树
     *
     * @param dictItems 字典条目列表
     * @return 字典树
     */
    private List<QualityIllegalClassifyVo> toIllegalClassifyTree(List<QualityIllegalClassifyVo> dictItems) {
        List<QualityIllegalClassifyVo> retList = new ArrayList<>();
        for (QualityIllegalClassifyVo parent : dictItems) {
            if (StringUtils.isEmpty(parent.getParentClassifyCode())) {
                retList.add(findChildren(parent, dictItems));
            }
        }
        return retList;
    }

    /**
     * 删除
     * @param id
     * @return
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int deleteIllegalClassifyById(Long id) {
        /**
         * 1、校验存在
         * 校验下是否有子分类
         * 校验违规项是否有引用
         * 删除分类
         * 2、删除分类的授权关系
         */
        QualityIllegalClassifyDefine classifyDefineDb = qualityIllegalClassifyDefineMapper.findByPrimaryKey(id);
        if (classifyDefineDb == null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "违规分类不存在！");
        }
        String classifyCode = classifyDefineDb.getClassifyCode();
        // 校验下是否有子分类
        Condition<QualityIllegalClassifyDefine> classifyChildCond = new Condition<>(QualityIllegalClassifyDefine.class);
        classifyChildCond.and()
                .andEqual(QualityIllegalClassifyDefine::getParentClassifyCode, classifyCode)
                .andEqual(QualityIllegalClassifyDefine::getDelFlag, 0);
        long childCount = qualityIllegalClassifyDefineMapper.countByCondition(classifyChildCond);
        if (childCount > 0) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "该违规分类下存在子分类，不可删除！");
        }
        // 校验违规项是否有引用
        Condition<QualityIllegalItemDefine> illegalItemCond = new Condition<>(QualityIllegalItemDefine.class);
        illegalItemCond.and()
                .andEqual(QualityIllegalItemDefine::getClassifyCode, classifyCode)
                .andEqual(QualityIllegalItemDefine::getDelFlag, 0);;
        if (qualityIllegalItemDefineMapper.countByCondition(illegalItemCond) > 0) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_EXIST_ERROR_CODE, "该违规分类内存在[违规项]，不可删除！");
        }
        // 逻辑删除
        QualityIllegalClassifyDefine classifyDefineUpd = QualityIllegalClassifyDefine.builder()
                .id(classifyDefineDb.getId()).delFlag(true).build();
        int rows = qualityIllegalClassifyDefineMapper.updateByPrimaryKey(classifyDefineUpd);
        Condition<QualityBizSceneAuthRecord> authRecordCond = new Condition<>(QualityBizSceneAuthRecord.class);
        authRecordCond.and()
                .andEqual(QualityBizSceneAuthRecord::getAuthUnionCode, classifyCode)
                .andEqual(QualityBizSceneAuthRecord::getAuthType, BizSceneAuthType.CLASSIFY.name());
        int delNums = qualityBizSceneAuthRecordMapper.delete(authRecordCond);
        log.info("删除违规分类[{}]时解除业务场景授权{}条", classifyCode, delNums);
        return rows;
    }

    public List<QualityIllegalClassifyVo> getClassifyDefineList() {
        return qualityIllegalClassifyDefineMapper.getClassifyDefineList();
    }
}
