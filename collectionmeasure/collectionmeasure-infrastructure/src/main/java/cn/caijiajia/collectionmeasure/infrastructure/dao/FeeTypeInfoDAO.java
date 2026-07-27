package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.FeeTypePageReq;
import cn.caijiajia.collectionmeasure.dto.resp.FeeTypePageResp;
import cn.caijiajia.collectionmeasure.dto.vo.FeeTypeInfoVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeTypeInfoMapper;
import org.apache.ibatis.annotations.MapKey;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeTypeInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
public interface FeeTypeInfoDAO extends FeeTypeInfoMapper {

    List<FeeTypePageResp> page(FeeTypePageReq req);

    /**
     * 根据频率、分片查询
     *
     * @param frequency     frequency
     * @param shardingTotal shardingTotal
     * @param shardingItem  shardingItem
     * @param feeCodes      feeCodes
     * @return List<String>
     */
    List<String> selectFeeCodeByFrequency(@Param("frequency") String frequency,
                                          @Param("shardingTotal") Integer shardingTotal,
                                          @Param("shardingItem") Integer shardingItem,
                                          @Param("feeCodes") List<String> feeCodes);

    /**
     * 根据名称和供应商Code查询
     * @param feeName           费用名称
     * @param supplierCode      供应商编码
     * @param supplierShortName 供应商简称
     * @return List<String>
     */
    List<String> selectFeedCodesByParam(@Param("feeName") String feeName,
                                      @Param("supplierCode") String supplierCode,
                                      @Param("supplierShortName") String supplierShortName,
                                        @Param("supplierType") String supplierType);

    /**
     * 根据费用编码查询
     * @param feeCodes 费用编码
     * @return Map<String, FeeTypePageResp>
     */
    @MapKey("feeCode")
    Map<String, FeeTypePageResp> selectFeeTypeInfosByFeeCode(@Param("feeCodes") List<String> feeCodes);

    /**
     * 根据名称和供应商Code查询
     *
     * @param feeName      名称
     * @param supplierCode 供应商Code
     * @return FeeTypeInfo
     */
    FeeTypeInfo selectByFeeNameAndSupplierCode(@Param("feeName") String feeName,
                                               @Param("supplierCode") String supplierCode);

    /**
     * 根据供应商简称或者费用编码获取旗下的所有费用名称
     * @param supplierName 供应商简称
     * @return List<FeeTypeInfoVo>
     */
    List<FeeTypeInfoVo> selectFeeNamesBySupplierNameOrFeeCode(@Param("supplierShortName")String supplierName,
                                                              @Param("feeCode") String feeCode);
}
