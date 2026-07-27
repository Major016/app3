package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyDto;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualityIllegalItemStructMapper;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityIllegalItemDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderIllegalItemRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderIllegalItemRecord;
import cn.caijiajia.collectioncore.util.StringConvertUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 质检违规项仓储
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-01-30 11:21
 **/
@Slf4j
@Repository
public class QualityIllegalItemBoRepository {

    @Resource
    private QualityIllegalItemDefineMapper qualityIllegalItemDefineMapper;
    @Resource
    private QualityIllegalItemStructMapper qualityIllegalItemStructMapper;
    @Resource
    private QualityIllegalClassifyBoRepository qualityIllegalClassifyBoRepository;

    @Autowired
    private QualityOrderIllegalItemRecordMapper recordMapper;

    @Autowired
    private Configs configs;

    /**
     * 分页查询违规项列表
     * @param req
     * @return
     */
    public PageBean<QualityIllegalItemResp> queryIllegalItemPageBean(QualityIllegalItemQueryReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<QualityIllegalItemDefine> graphCondition = new Condition<>(QualityIllegalItemDefine.class);
        graphCondition.and()
                .andEqual(QualityIllegalItemDefine::getDelFlag, 0);
        if(StringUtils.isNotBlank(req.getIllegalItemCode())){
            String likeStr = StringConvertUtil.escapeLike_(req.getIllegalItemCode());
            graphCondition.and().andLike(QualityIllegalItemDefine::getIllegalItemCode,"%"+likeStr+"%");
        }
        if(StringUtils.isNotBlank(req.getIllegalItemName())){
            String likeStr = StringConvertUtil.escapeLike_(req.getIllegalItemName());
            graphCondition.and().andLike(QualityIllegalItemDefine::getIllegalItemName,"%"+likeStr+"%");
        }
        if(req.getEnabledStatus()!=null){
            graphCondition.and().andEqual(QualityIllegalItemDefine::getEnabledStatus,req.getEnabledStatus());
        }
        // 请求字段已校验
        graphCondition.and().andIn(QualityIllegalItemDefine::getTenant,req.getBizSceneCodes());
        graphCondition.and().andIn(QualityIllegalItemDefine::getClassifyCode,req.getClassifyCodes());
        Page<QualityIllegalItemDefine> illegalItemDefinePage = (Page<QualityIllegalItemDefine>) qualityIllegalItemDefineMapper.findAllByConditionHints(graphCondition,
                new Hints<>().addSort("updated_at", Direction.DESC));
        //转换并返回
        PageBean<QualityIllegalItemResp> resultPage = new PageBean<>();
        if (illegalItemDefinePage == null || illegalItemDefinePage.isEmpty()){
            return resultPage;
        }
        resultPage.setList(getIllegalItemRespListByItemCode(illegalItemDefinePage));
        resultPage.setTotal(illegalItemDefinePage.getTotal());
        return resultPage;
    }

    public List<QualityIllegalItemResp> getIllegalItemRespListByItemCode(List<QualityIllegalItemDefine> illegalItemDefineList){
        Set<String> resourceCodeSet = new HashSet<>();
        List<QualityIllegalItemResp> itemRespList = illegalItemDefineList.stream().map(itemDefine -> {
            QualityIllegalItemResp illegalItemResp = qualityIllegalItemStructMapper.mapIllegalItemResp(itemDefine);
            resourceCodeSet.add(illegalItemResp.getBizSceneCode());
            return illegalItemResp;
        }).collect(Collectors.toList());
        // 获取业务场景名称路径
//        Map<String, ResourceDto> resourceDtoMap = authppDelegator.getResourcesByCodes(resourceCodeSet);
//        if (resourceDtoMap == null) {
//            return null;
//        }
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        // 获取违规分类名称
        Map<String, String> classifyMap = new HashMap<>();
        List<QualityIllegalClassifyDto> classifyDefineList = qualityIllegalClassifyBoRepository.getAllClassifyDtoTree();
        classifyDefineList.stream().forEach(classifyDef -> {
            classifyMap.put(classifyDef.getClassifyCode(), classifyDef.getClassifyNamePath());
        });
        return itemRespList.stream().map(illegalItemResp -> {
            illegalItemResp.setClassifyName(classifyMap.get(illegalItemResp.getClassifyCode()));
            String namePath = illegalItemResp.getTenant();
            if (tenantInfoConfigMap.get(illegalItemResp.getTenant()) != null) {
                namePath = tenantInfoConfigMap.get(illegalItemResp.getTenant()).getTenantName();
            }
            illegalItemResp.setBizSceneCode(illegalItemResp.getTenant());
            illegalItemResp.setBizSceneNamePath(namePath);
            return illegalItemResp;
        }).collect(Collectors.toList());
    }

    public QualityIllegalItemDefine getIllegalItemDefineByCode(String itemCode) {
        if (itemCode == null) {
            itemCode = "";
        }
        Condition<QualityIllegalItemDefine> graphCond = new Condition<>(QualityIllegalItemDefine.class);
        graphCond.and().andEqual(QualityIllegalItemDefine::getIllegalItemCode, itemCode)
                .andEqual(QualityIllegalItemDefine::getDelFlag, 0);
        return qualityIllegalItemDefineMapper.findOne(graphCond);
    }

    public QualityIllegalItemDefine getIllegalItemDefineByName(String itemName) {
        Condition<QualityIllegalItemDefine> graphCond = new Condition<>(QualityIllegalItemDefine.class);
        graphCond.and().andEqual(QualityIllegalItemDefine::getIllegalItemName, itemName)
                .andEqual(QualityIllegalItemDefine::getDelFlag, 0);;
        return qualityIllegalItemDefineMapper.findOne(graphCond);
    }

    public List<QualityIllegalItemDefine> getIllegalItemDefineByCodeOrName(String itemCode, String itemName) {
        return qualityIllegalItemDefineMapper.selectByCodeOrName(itemCode, itemName);
    }

    public int saveIllegalItemDefine(QualityIllegalItemDefine itemDefine){
        return qualityIllegalItemDefineMapper.save(itemDefine);
    }

    /**
     * 更新
     * @param itemDefine
     */
    public void updateIllegalItemDefineById(QualityIllegalItemDefine itemDefine) {
        qualityIllegalItemDefineMapper.updateByPrimaryKey(itemDefine);
    }

    /**
     * 删除(逻辑)
     * @param id
     * @return
     */
    public int deleteIllegalItemById(Long id) {
        /**
         * 1、校验存在
         * 校验下是否有被质检项引用
         * 2、逻辑删除分类
         */
        QualityIllegalItemDefine itemDefineDb = qualityIllegalItemDefineMapper.findByPrimaryKey(id);
        if (itemDefineDb == null){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_CLASSIFY_EXIST_ERROR_CODE, "违规分类不存在！");
        }
        String itemCode = itemDefineDb.getIllegalItemCode();
        //是否有质检单的初始/最终违规项有该违规项
        Condition<QualityOrderIllegalItemRecord> recordCondition =new Condition<>(QualityOrderIllegalItemRecord.class);
        recordCondition.and().andEqual(QualityOrderIllegalItemRecord::getIllegalItemCode,itemCode);
        List<QualityOrderIllegalItemRecord> itemRecordList = recordMapper.findAllByCondition(recordCondition);
        if(CollectionUtils.isNotEmpty(itemRecordList)){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ILLEGAL_ITEM_EXIST_ERROR_CODE, "该违规项已被历史质检单使用，不可删除！");
        }
        // 逻辑删除
        QualityIllegalItemDefine illegalItemDefineUpd = QualityIllegalItemDefine.builder()
                .id(itemDefineDb.getId()).delFlag(true).build();
        return qualityIllegalItemDefineMapper.updateByPrimaryKey(illegalItemDefineUpd);
    }

    public Long checkIllegalItem(String bizSceneCode, List<String> illegalItemList){
        Condition<QualityIllegalItemDefine> condition =new Condition<>(QualityIllegalItemDefine.class);
        condition.and().andEqual(QualityIllegalItemDefine::getTenant,bizSceneCode)
                       .andEqual(QualityIllegalItemDefine::getEnabledStatus,1)
                       .andEqual(QualityIllegalItemDefine::getDelFlag,0)
                       .andIn(QualityIllegalItemDefine::getIllegalItemCode,illegalItemList);
        return qualityIllegalItemDefineMapper.countByCondition(condition);
    }
}
