package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecordHistory;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PlcCaseApplyRecordHistoryMapper
 *
 * @author shijianpeng
 */
public interface PlcCaseApplyRecordHistoryMapper extends BaseMapper<PlcCaseApplyRecordHistory> {

    /**
     * 根据申请号查询
     *
     * @param applyNo 申请号
     * @return List<PlcCaseApplyRecordHistory>
     */
    List<PlcCaseApplyRecordHistory> selectByApplyNo(@Param("applyNo") String applyNo);

}