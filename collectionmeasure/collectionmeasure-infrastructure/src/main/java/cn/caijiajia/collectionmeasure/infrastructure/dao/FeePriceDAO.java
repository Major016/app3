package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.FeePricePageReq;
import cn.caijiajia.collectionmeasure.dto.resp.FeePricePageResp;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeePriceInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeePriceInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
public interface FeePriceDAO extends FeePriceInfoMapper {

    List<FeePricePageResp> page(FeePricePageReq req);

    void batchInsert(@Param("newFeePriceInfos") List<FeePriceInfo> newFeePriceInfos);
}
