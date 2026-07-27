package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcLostContactDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcLostContactDetailMapper {

    /**
     * 根据主键查询
     */
    PlcLostContactDetail selectByPrimaryKey(Long id);

    /**
     * 根据批次号查询明细列表
     */
    List<PlcLostContactDetail> selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 批量更新明细状态及修复信息
     */
    int batchUpdateRepairInfo(@Param("list") List<PlcLostContactDetail> list);

    /**
     * 根据主键选择性更新
     */
    int updateByPrimaryKeySelective(PlcLostContactDetail record);

    /**
     * 插入记录
     */
    int insert(PlcLostContactDetail record);

    /**
     * 选择性插入记录
     */
    int insertSelective(PlcLostContactDetail record);
}