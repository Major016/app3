package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedLeaveRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedLeaveRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedLeaveRecordDAO
 *
 * @author shijianpeng
 */
public interface MedLeaveRecordDAO extends MedLeaveRecordMapper {

    /**
     * 批量写入
     *
     * @param medLeaveRecordList 调解案件留案记录
     */
    void batchInsertSelective(@Param("list") List<MedLeaveRecord> medLeaveRecordList);

    /**
     * 根据调解流水号、状态统计
     *
     * @param medSerialList 调解流水号
     * @param status        状态
     * @return long
     */
    long countByMedSerialAndStatus(@Param("medSerialList") List<String> medSerialList, @Param("status") String status);

    /**
     * 根据调解流水号、状态查询
     *
     * @param medSerialList 调解流水号
     * @param status        状态
     * @return List<MedLeaveRecord>
     */
    List<MedLeaveRecord> selectByMedSerialAndStatus(@Param("medSerialList") List<String> medSerialList, @Param("status") String status);

    /**
     * 根据审批流水号、状态查询
     *
     * @param approvalNo 审批号
     * @param status     状态
     * @return List<MedLeaveRecord>
     */
    List<MedLeaveRecord> selectByApprovalNoAndStatus(@Param("approvalNo") String approvalNo, @Param("status") String status);
}
