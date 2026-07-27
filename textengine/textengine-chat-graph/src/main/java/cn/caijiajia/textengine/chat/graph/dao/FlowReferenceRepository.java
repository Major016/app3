package cn.caijiajia.textengine.chat.graph.dao;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowReferenceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 流程引用关系数据访问仓库。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@Repository
public class FlowReferenceRepository {

    @Autowired
    private FlowReferenceMapper flowReferenceMapper;

    /**
     * 根据被引用对象查询引用关系列表。
     * <p>
     * 用于API服务页查询关联流程，或子流程查询被哪些主流程引用。
     * </p>
     *
     * @param tenantCode 租户编码
     * @param refType    引用类型
     * @param targetCode 被引用对象编码（API服务编码或子流程编码）
     * @return 引用关系列表
     */
    public List<FlowReference> findByTenantCodeAndTargetCode(String tenantCode, FlowReferenceType refType, String targetCode) {
        Condition<FlowReference> condition = new Condition<>(FlowReference.class);
        condition.and()
                .andEqual(FlowReference::getTenantCode, tenantCode)
                .andEqual(FlowReference::getRefType, refType.getCode())
                .andEqual(FlowReference::getTargetCode, targetCode);
        return flowReferenceMapper.findAllByCondition(condition);

    }

    /**
     * 根据引用方流程编码和版本查询引用关系列表。
     * <p>
     * 用于查询某流程版本引用了哪些API/子流程。
     * </p>
     *
     * @param sourceCode    引用方流程编码
     * @param sourceVersion 引用方版本号
     * @return 引用关系列表
     */
    public List<FlowReference> findBySourceCodeAndVersion(String sourceCode, Integer sourceVersion) {
        Condition<FlowReference> condition = new Condition<>(FlowReference.class);

        condition.and()
                .andEqual(FlowReference::getSourceCode, sourceCode)
                .andEqual(FlowReference::getSourceVersion, sourceVersion);
        return flowReferenceMapper.findAllByCondition(condition);

    }

    /**
     * 根据引用方流程编码和版本删除引用关系。
     * <p>
     * 版本删除时调用此方法清理关联数据。
     * </p>
     *
     * @param sourceCode    引用方流程编码
     * @param sourceVersion 引用方版本号
     */
    public void deleteBySourceCodeAndVersion(String sourceCode, Integer sourceVersion) {
        Condition<FlowReference> condition = new Condition<>(FlowReference.class);
        condition.and()
                .andEqual(FlowReference::getSourceCode, sourceCode)
                .andEqual(FlowReference::getSourceVersion, sourceVersion);
        flowReferenceMapper.delete(condition);
    }

    /**
     * 保存引用关系。
     *
     * @param flowReference 引用关系
     */
    public void save(FlowReference flowReference) {
        flowReferenceMapper.save(flowReference);
    }

    /**
     * 批量保存引用关系。
     *
     * @param flowReferences 引用关系列表
     */
    public void saveAll(List<FlowReference> flowReferences) {
        for (FlowReference ref : flowReferences) {
            flowReferenceMapper.save(ref);
        }
    }

    /**
     * 查询子流程被引用的主流程数量。
     *
     * @param tenantCode  租户编码
     * @param subFlowCode 子流程编码
     * @return 引用数量
     */
    public int countSubFlowReferences(String tenantCode, String subFlowCode) {
        Condition<FlowReference> condition = new Condition<>(FlowReference.class);
        condition.and()
                .andEqual(FlowReference::getTenantCode, tenantCode)
                .andEqual(FlowReference::getRefType, FlowReferenceType.SUB_FLOW.getCode())
                .andEqual(FlowReference::getTargetCode, subFlowCode);
        return (int) flowReferenceMapper.countByCondition(condition);
    }
}
