package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactVirtualId;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 失联修复虚拟号查询 Mapper。
 *
 * <p>一条修复明细可能返回多个虚拟号，联系人展示链路会按明细批量查询并展开成多条特殊联系人。</p>
 */
public interface PlcLostContactVirtualIdMapper {

    /**
     * 按失联修复明细主键批量查询虚拟号结果。
     *
     * @param detailIds 失联修复明细 ID 列表
     * @return 虚拟号结果列表
     */
    List<PlcLostContactVirtualId> selectByDetailIds(@Param("detailIds") List<Long> detailIds);
}
