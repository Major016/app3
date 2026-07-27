package cn.caijiajia.collection.mapper;

import java.util.List;

import cn.caijiajia.collection.dto.SupplierConnectRateDto;
import cn.caijiajia.collection.dto.SupplierConnectRateQuery;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.Update;

public interface VosCallHistoryMapper {

    /**
     * 根据供应商和号码前缀查询供应商的接入率
     * @param supplierConnectRateQuery supplierConnectRateQuery
     * @return SupplierConnectRateDto
     */
    SupplierConnectRateDto getSupplierConnectRate(SupplierConnectRateQuery supplierConnectRateQuery);
}