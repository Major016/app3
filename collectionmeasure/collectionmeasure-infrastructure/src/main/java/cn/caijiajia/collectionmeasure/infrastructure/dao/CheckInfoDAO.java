package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.CheckInfoCursorReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoPageReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.CheckInfoPageResp;
import cn.caijiajia.collectionmeasure.dto.vo.CheckInfoSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeCheckInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

import java.util.Date;
import java.util.List;


public interface CheckInfoDAO extends FeeCheckInfoMapper {

    List<CheckInfoPageResp> page(CheckInfoPageReq req);

    /**
     * @description 批量更新
     * @author wangdayong
     * @param[1] feeCheckInfos
     * @time 2023/10/12 3:44 PM
     */
    void batchUpdateSelective(@Param("feeCheckInfos") List<FeeCheckInfo> feeCheckInfos);

    void batchUpdateByBizId(@Param("feeCheckInfos") List<FeeCheckInfo> feeCheckInfos);

    /**
     * 批量新增
     *
     * @param insertList 插入数据
     * @return int row
     */
    int batchInsertSelective(@Param("feeCheckInfos") List<FeeCheckInfo> insertList);

    /**
     * @description 游标查询账单
     * @author wangdayong
     * @param[1] req
     * @return Cursor<FeeCheckInfo>
     * @time 2023/11/9 10:37 AM
     */
    Cursor<FeeCheckInfo> selectCheckInfoCursor(CheckInfoCursorReq req);

    /**
     * 根据feeCode、业务开始时间、业务结束时间查询
     *
     * @param feeCode           费用类型Code
     * @param businessTimeStart 业务开始时间
     * @param businessTimeEnd   业务结束时间
     * @param status            状态
     * @return List<FeeCheckInfo>
     */
    List<FeeCheckInfo> selectSimpleFeeCheckInfo(@Param("feeCode") String feeCode,
                                                @Param("businessTimeStart") Date businessTimeStart,
                                                @Param("businessTimeEnd") Date businessTimeEnd,
                                                @Param("status") Integer status
    );

    /**
     * 根据bizId、bizScene查询
     *
     * @param bizId    业务唯一Id
     * @param bizScene 业务场景
     * @return FeeCheckInfo
     */
    FeeCheckInfo selectByBizIdAndBizScene(@Param("bizId") String bizId, @Param("bizScene") String bizScene);

    /**
     * 根据bizId查询
     *
     * @param bizIdList 业务唯一Id
     * @return List<FeeCheckInfo>
     */
    List<FeeCheckInfo> selectSimpleByBizId(@Param("bizIdList") List<String> bizIdList);

    /**
     * 根据bizId、bizScene查询
     *
     * @param bizId    业务唯一Id
     * @param bizScene 业务场景
     * @return FeeCheckInfo
     */
    int countByBizIdAndBizScene(@Param("bizId") String bizId, @Param("bizScene") String bizScene);

    /**
     * 根据bizScene查询feeCode
     * @param bizScene 业务场景
     * @return List<String>
     */
    List<String> selectFeeCodeByBizScene(@Param("bizScene") String bizScene);

    /**
     * 根据参数查询账单金额和计数汇总
     * @param req checkInfoSumByParam
     * @return CheckInfoSumResp
     */
    CheckInfoSumVo checkInfoSumByParam(CheckInfoSumReq req);

    /**
     * 根据feeCode、业务开始时间、业务结束时间查询
     *
     * @param feeCode           费用类型Code
     * @param startTime 业务开始时间
     * @param endTime   业务结束时间
     * @param id                主键id
     * @param size              查询条数
     * @return List<FeeCheckInfo>
     */
    List<FeeCheckInfo> selectInfoByCodeAndTime(@Param("feeCode") String feeCode, @Param("id") Long id, @Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("size") int size);

    /**
     * 查询最后一条batchNo
     * @return String
     */
    String selectBatchNoByLast();
}
