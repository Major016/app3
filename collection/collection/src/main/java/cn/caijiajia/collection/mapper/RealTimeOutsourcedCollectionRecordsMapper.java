package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.bo.reminder.RealTimeOutsourcedCollectionRecordsBo;
import cn.caijiajia.collection.common.req.amque.QueryOutsourcingReq;
import cn.caijiajia.collection.domain.RealTimeOutsourcedCollectionRecords;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * (RealTimeOutsourcedCollectionRecords)表Mapper接口
 *
 * @author makejava
 * @since 2020-07-17 14:09:22
 */
public interface RealTimeOutsourcedCollectionRecordsMapper extends BaseMapper<RealTimeOutsourcedCollectionRecords> {
    /**
     * 根据提供的渠道码和记录id集合找出库里已存在的记录id
     */
    List<String> findExistedOperationIds(@Param("operationIds") List<String> operationIds, @Param("sourceCode") String sourceCode);

    int batchInsert(@Param("recordList") List<RealTimeOutsourcedCollectionRecords> recordList);

    /**
     * 通过客户号和联系时间更新聊天内容
     */
    int updateContentByContactInfo(@Param("cusNo") String cusNo, @Param("collectionAt") String collectionAt, @Param("content") String content,
                                   @Param("memo") String memo, @Param("recordAdr") String recordAdr, @Param("ossPath") String ossPath);

    @Select({
            "select min(id) ",
            "from `realtime_outsourced_collection_records` ",
            "where batch_no = #{batchNo}"
    })
    int getMinIdByBatchNo(@Param("batchNo") String batchNo);

    @Select({
            "select",
            "`id`, ",
            "`collection_at` as collectionAt, `batch_no` as batchNo, `cus_no` as cusNo, `record_sftp_url` as recordSftpUrl",
            "from `realtime_outsourced_collection_records`",
            "where `id` > #{id,jdbcType=INTEGER} and batch_no = #{batchNo,jdbcType=VARCHAR} and `source_code` = 'TENCENT_AI' group by `cus_no` order by id asc limit 20 "
    })
    List<RealTimeOutsourcedCollectionRecords> selectByGroupCus(@Param("id") Long id, @Param("batchNo") String batchNo);

    int batchUpdate(@Param("recordList") List<RealTimeOutsourcedCollectionRecords> recordList);


    int updateUidById(@Param("uid") String uid,@Param("id") Long id);

    @Select({
            "select `id`, `service_type` as  serviceType , `cus_no` as cusNo, `uid` ",
            "from `realtime_outsourced_collection_records`",
            "where `id` > #{id,jdbcType=INTEGER} and uid is null  order by id asc limit 2000 "
    })
    List<RealTimeOutsourcedCollectionRecords> selectNullUidById(@Param("id") Long id);

    List<RealTimeOutsourcedCollectionRecords> findAllByStartId(@Param("startId") Long startId, @Param("endId") Long endId, @Param("limit") Long limit);

    List<RealTimeOutsourcedCollectionRecordsBo> getRecordList(QueryOutsourcingReq req);

    int countByUidAndTime(@Param("uid") String uid, @Param("start") Date start, @Param("end") Date end);

    int countByContactMobileAndTime(@Param("contactMobile") String contactMobile, @Param("start") Date start, @Param("end") Date end);

    Long countManCallByCaseNumber(@Param("cusNo") String cusNo,
                                  @Param("durationGreaterThan") Boolean durationGreaterThan,
                                  @Param("start") Date start,
                                  @Param("end") Date end);
}