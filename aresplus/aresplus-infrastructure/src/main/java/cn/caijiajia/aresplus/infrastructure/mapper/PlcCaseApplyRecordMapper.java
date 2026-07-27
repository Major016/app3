package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.approval.ApprovalMyRecordBo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * PlcCaseApplyRecordMapper
 *
 * @author shijianpeng
 */
public interface PlcCaseApplyRecordMapper extends BaseMapper<PlcCaseApplyRecord> {

    PlcCaseApplyRecord selectByApplyNo(@Param("applyNo") String applyNo);

    PlcCaseApplyRecord selectByApplyNoAndApplyStatus(@Param("applyNo") String applyNo, @Param("applyStatus") String applyStatus);

    List<ApprovalMyRecordBo> selectMyApplyRecord(@Param("applyNo") String applyNo,
                                                 @Param("userId") Long userId,
                                                 @Param("applyCategories") List<String> applyCategories,
                                                 @Param("caseNumber") String caseNumber,
                                                 @Param("batchNumber") String batchNumber,
                                                 @Param("applyStatus") String applyStatus,
                                                 @Param("applyRealName") String applyRealName,
                                                 @Param("applyTimeStart") Date applyTimeStart,
                                                 @Param("applyTimeEnd") Date applyTimeEnd);

    /**
     * 根据客户号、审批类型、审批状态统计案件数量
     *
     * @param caseNumber    案件号
     * @param applyCategory 审批类型
     * @param applyStatus   审批状态
     * @return int
     */
    int countByParam(@Param("caseNumber") String caseNumber,
                     @Param("applyCategory") String applyCategory,
                     @Param("applyStatus") String applyStatus);
}