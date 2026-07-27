package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.AssetCaseExtraInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseExtraInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产案件补充信息
 */
public interface AssetCaseExtraInfoDAO extends AssetCaseExtraInfoMapper {

    /**
     * 根据订单号查询补充信息id
     * @param orderNo orderNo
     * @return Long
     */
    Long selectIdByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 批量插入
     * @param list list
     */
    void batchInsertSelective(@Param("list")List<AssetCaseExtraInfo> list);

    /**
     * 批量更新
     * @param list list
     */
    void batchUpdateSelective(@Param("list")List<AssetCaseExtraInfo> list);
}