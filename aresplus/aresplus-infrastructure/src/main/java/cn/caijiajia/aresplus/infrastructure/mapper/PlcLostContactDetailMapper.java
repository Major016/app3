package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 失聯修復明細表 Mapper
 *
 * @author shijianpeng
 */
@Mapper
public interface PlcLostContactDetailMapper {

    /**
     * 插入明細記錄
     *
     * @param record 明細記錄
     * @return 影響行數
     */
    int insert(PlcLostContactDetail record);

    /**
     * 查詢客戶的報送中或修復成功且未過期的記錄
     *
     * @param caseNumber 客戶號
     * @return 明細記錄列表
     */
    List<PlcLostContactDetail> selectProcessingOrValidRecords(@Param("caseNumber") String caseNumber);

    /**
     * 更新明細狀態
     *
     * @param record 明細記錄
     * @return 影響行數
     */
    int updateByPrimaryKey(PlcLostContactDetail record);

    /**
     * 查詢成功且未過期的失聯修復明細，供工作台联系人追加展示。
     *
     * @param caseNumber 客戶號
     * @param uid 客戶 UID
     * @param now 當前時間
     * @return 失聯修復明細列表
     */
    List<PlcLostContactDetail> selectSuccessAndNotExpiredByCaseNumberOrUid(@Param("caseNumber") String caseNumber,
                                                                           @Param("uid") String uid,
                                                                           @Param("now") Date now);
}
