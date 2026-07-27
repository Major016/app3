package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.SupplierPageReq;
import cn.caijiajia.collectionmeasure.dto.resp.SupplierListResp;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeSupplierBasicInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeSupplierBasicInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
public interface FeeSupplierBasicInfoDAO extends FeeSupplierBasicInfoMapper {
    List<SupplierListResp> page(SupplierPageReq req);

    /**
     * 根据供应商简称查询
     *
     * @param supplierShortName 供应商简称
     * @return FeeSupplierBasicInfo
     */
    FeeSupplierBasicInfo selectBySupplierShortName(@Param("supplierShortName") String supplierShortName);
}
