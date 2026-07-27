package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecordDistribute;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PlcCaseApplyRecordDistributeMapper
 *
 * @author shijianpeng
 */
public interface PlcCaseApplyRecordDistributeMapper extends BaseMapper<PlcCaseApplyRecordDistribute> {

    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<PlcCaseApplyRecordDistribute> list);

    /**
     * 根据申请号查询
     *
     * @param applyNo 申请号
     * @return List<PlcCaseApplyRecordDistribute>
     */
    List<PlcCaseApplyRecordDistribute> selectByApplyNo(@Param("applyNo") String applyNo);

    /**
     * 根据申请号、是否当前步骤、审批对象查询
     *
     * @param applyNo   申请号
     * @param isCurrent 是否当前步骤
     * @param type      审批对象
     * @return List<PlcCaseApplyRecordDistribute>
     */
    List<PlcCaseApplyRecordDistribute> queryByCurrentAndType(@Param("applyNo") String applyNo,
                                                             @Param("isCurrent") String isCurrent,
                                                             @Param("type") String type);

    /**
     * 根据申请号、是否当前步骤、审批对象统计
     *
     * @param applyNo   申请号
     * @param isCurrent 是否当前步骤
     * @param type      审批对象
     * @return long
     */
    long countByCurrentAndType(@Param("applyNo") String applyNo,
                               @Param("isCurrent") String isCurrent,
                               @Param("type") String type);

    /**
     * 根据申请号、步骤查询
     *
     * @param applyNo 申请号
     * @param step    步骤
     * @return List<PlcCaseApplyRecordDistribute>
     */
    List<PlcCaseApplyRecordDistribute> queryByApplyNoAndStep(@Param("applyNo") String applyNo,
                                                             @Param("step") int step);

    /**
     * 根据申请号、角色Id、审批对象查询
     *
     * @param applyNo 申请号
     * @param roleIds 角色Id
     * @param type    审批对象
     * @return List<Integer>
     */
    List<Integer> queryByRoleIdAndType(@Param("applyNo") String applyNo,
                                       @Param("roleIds") List<Long> roleIds,
                                       @Param("type") String type);

    /**
     * 根据申请号，查询最大步骤
     *
     * @param applyNo 申请号
     * @return int
     */
    int queryMaxStepByApplyNo(@Param("applyNo") String applyNo);

    /**
     * 禁用指定步骤
     *
     * @param applyNo 申请号
     * @return int
     */
    int disableCurrentApprovalDistribute(@Param("applyNo") String applyNo);

    /**
     * 启用指定步骤
     *
     * @param idList id
     * @return int
     */
    int enableNextApprovalDistribute(@Param("idList") List<Long> idList);
}