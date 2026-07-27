package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.OutsourcedCollectionRecords;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * (OutsourcedCollectionRecords)表Mapper接口
 *
 * @author makejava
 * @since 2020-07-17 14:09:22
 */
public interface OutsourcedCollectionRecordsMapper extends BaseMapper<OutsourcedCollectionRecords> {
    /**
     * 根据提供的渠道码和记录id集合找出库里已存在的记录id
     */
    List<String> findExistedOperationIds(@Param("operationIds") List<String> operationIds, @Param("sourceCode") String sourceCode);

    int batchInsert(@Param("recordList") List<OutsourcedCollectionRecords> recordList);

    /**
     * 通过客户号和联系时间更新聊天内容
     */
    int updateContentByContactInfo(@Param("cusNo") String cusNo, @Param("collectionAt") String collectionAt, @Param("content") String content,
                                   @Param("memo") String memo, @Param("recordAdr") String recordAdr, @Param("ossPath") String ossPath);

    @Select({
            "select min(id) ",
            "from `outsourced_collection_records` ",
            "where batch_no = #{batchNo}"
    })
    int getMinIdByBatchNo(@Param("batchNo") String batchNo);

    @Select({
            "select",
            "`id`, ",
            "`collection_at` as collectionAt, `batch_no` as batchNo, `cus_no` as cusNo, `record_sftp_url` as recordSftpUrl",
            "from `outsourced_collection_records`",
            "where `id` > #{id,jdbcType=INTEGER} and batch_no = #{batchNo,jdbcType=VARCHAR} and `source_code` = 'TENCENT_AI' group by `cus_no` order by id asc limit 20 "
    })
    List<OutsourcedCollectionRecords> selectByGroupCus(@Param("id") Long id, @Param("batchNo") String batchNo);

    @Select({
            "select count(1) from outsourced_collection_records " +
                    "where date(collection_at) = current_date-1  and contact_relationship = 1  " +
                    "and collection_type in ('IVR','VOICE') and collection_result_code != 'WFJT' " +
                    "and uid =#{uid}"
    })
    int getCallsSelfCntAIYd(@Param("uid") String uid);

    @Select({
            "select count(1) from outsourced_collection_records " +
                    "where date(collection_at) = current_date  and contact_relationship = 1  " +
                    "and collection_type in ('IVR','VOICE') and collection_result_code != 'WFJT' " +
                    "and uid =#{uid}"
    })
    int getCallsSelfCntAITd(@Param("uid") String uid);

}