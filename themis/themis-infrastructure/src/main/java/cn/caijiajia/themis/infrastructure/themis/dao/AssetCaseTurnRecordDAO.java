package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.enums.AssetCaseTurnAction;
import cn.caijiajia.themis.infrastructure.themis.mapper.AssetCaseTurnRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseTurnRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AssetCaseTurnRecordDAO
 *
 * @author shijianpeng
 */
public interface AssetCaseTurnRecordDAO extends AssetCaseTurnRecordMapper {

    /**
     * 批量插入
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<AssetCaseTurnRecord> list);

    /**
     * 批量插入带null字段
     *
     * @param list the list
     */
    void batchInsertSelective(@Param("list") List<AssetCaseTurnRecord> list);

    /**
     * 根据订单号和操作类型获取最后操作记录
     *
     * @param orderNo            the order no
     * @param assetCaseTurnAction the asset case turn action
     * @return the asset case turn record
     */
    AssetCaseTurnRecord getLastAssetCaseTurnRecord(@Param("orderNo")String orderNo, @Param("assetCaseTurnAction") String assetCaseTurnAction);
}
