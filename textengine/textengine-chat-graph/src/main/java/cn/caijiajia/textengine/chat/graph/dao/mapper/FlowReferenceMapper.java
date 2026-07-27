package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowReference;
import cn.caijiajia.textengine.common.resp.api.csflow.RelatedFlowResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程引用关系 Mapper。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@Mapper
public interface FlowReferenceMapper extends BaseMapper<FlowReference> {

    /**
     * 根据被引用对象编码查询引用关系列表。
     * <p>
     * 用于API服务页查询关联流程，或子流程查询被哪些主流程引用。
     * </p>
     *
     * @param tenantCode 租户编码
     * @param refType    引用类型
     * @param targetCode 被引用对象编码
     * @return 引用关系列表
     */
    List<FlowReference> selectByTargetCode(@Param("tenantCode") String tenantCode,
                                           @Param("refType") String refType,
                                           @Param("targetCode") String targetCode);

    /**
     * 根据引用方流程编码和版本查询引用关系列表。
     * <p>
     * 用于查询某流程版本引用了哪些API/子流程。
     * </p>
     *
     * @param tenantCode   租户编码
     * @param sourceCode   引用方流程编码
     * @param sourceVersion 引用方版本号
     * @return 引用关系列表
     */
    List<FlowReference> selectBySourceCodeAndVersion(@Param("tenantCode") String tenantCode,
                                                      @Param("sourceCode") String sourceCode,
                                                      @Param("sourceVersion") Integer sourceVersion);

    /**
     * 统计被引用对象被引用的次数。
     *
     * @param tenantCode 租户编码（可为 null，为 null 时不作为查询条件）
     * @param refType    引用类型
     * @param targetCode 被引用对象编码
     * @return 引用数量
     */
    int countByTargetCode(@Param("tenantCode") String tenantCode,
                          @Param("refType") String refType,
                          @Param("targetCode") String targetCode);

    /**
     * 查询引用了指定子流程的主流程列表。
     * <p>
     * 关联 flow_reference 和 flow 表，直接返回 RelatedFlowResp。
     * 用于子流程版本详情页展示关联流程列表。
     *
     * @param tenantCode  租户编码
     * @param subFlowCode 子流程编码
     * @return 引用了该子流程的主流程列表
     */
    List<RelatedFlowResp> selectRelatedFlowsBySubFlowCode(@Param("tenantCode") String tenantCode,
                                                          @Param("subFlowCode") String subFlowCode);

}
