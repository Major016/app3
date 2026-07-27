package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcLostContactVirtualId;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcLostContactVirtualIdMapper {

    /**
     * 根据主键查询
     */
    PlcLostContactVirtualId selectByPrimaryKey(Long id);

    /**
     * 根据明细ID查询虚拟号列表
     */
    List<PlcLostContactVirtualId> selectByDetailId(@Param("detailId") Long detailId);

    /**
     * 批量插入虚拟号
     */
    int batchInsert(@Param("list") List<PlcLostContactVirtualId> list);

    /**
     * 插入记录
     */
    int insert(PlcLostContactVirtualId record);

    /**
     * 选择性插入记录
     */
    int insertSelective(PlcLostContactVirtualId record);

    /**
     * 根据主键选择性更新
     */
    int updateByPrimaryKeySelective(PlcLostContactVirtualId record);
}