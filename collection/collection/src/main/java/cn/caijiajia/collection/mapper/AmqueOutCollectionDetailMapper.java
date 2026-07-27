package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.AmqueOutCollectionDetail;
import cn.caijiajia.collection.domain.AmqueOutCollectionDetailExample;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * amque分案队列明细表Mapper接口
 *
 * @author luoxun
 * @since 2020-11-23
 */
public interface AmqueOutCollectionDetailMapper extends BaseMapper<AmqueOutCollectionDetail> {

    @Select({
            "select min(id) ",
            "from `amque_out_collection_detail` ",
            "where enter_date_num = #{enterDateNum} and generate_status  in ('INIT','EXCEPTION')"
    })
    Long getMinIdByBatchNo(@Param("enterDateNum") Long enterDateNum);

    @Select({
            "select distinct(queue_id) ",
            "from `amque_out_collection_detail` ",
            "where generate_status = 'INIT' and enter_date_num = #{enterDateNum}"
    })
    public List<Long> queryAllQueueId(@Param("enterDateNum") Long enterDateNum);

    List<AmqueOutCollectionDetail> selectByExample(AmqueOutCollectionDetailExample example);

    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("generateStatus") String generateStatus);

    void updateStatus(@Param("id") Long id, @Param("generateStatus") String generateStatus);

    /**
     * 批量插入
     *
     * @param recordList
     * @return
     */
    int batchInsert(@Param("list") List<AmqueOutCollectionDetail> recordList);
}