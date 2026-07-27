package cn.caijiajia.collection.datahub.mapper;

import cn.caijiajia.collection.datahub.domain.CollectionFCollectionAiTask;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * (CollectionFCollectionAiTask)表数据库访问层
 *
 * @author makejava
 * @since 2021-01-26 14:52:20
 */
public interface CollectionFCollectionAiTaskMapper {

    /**
     * 通过ID查询单条数据
     *
     * @param etlId 主键
     * @return 实例对象
     */
    CollectionFCollectionAiTask queryById(Integer etlId);

    /**
     * 查询指定行数据
     *
     * @param offset 查询起始位置
     * @param limit  查询条数
     * @return 对象列表
     */
    List<CollectionFCollectionAiTask> queryAllByLimit(@Param("offset") int offset, @Param("limit") int limit);


    /**
     * 通过实体作为筛选条件查询
     *
     * @param collectionFCollectionAiTask 实例对象
     * @return 对象列表
     */
    List<CollectionFCollectionAiTask> queryAll(CollectionFCollectionAiTask collectionFCollectionAiTask);

    /**
     * 新增数据
     *
     * @param collectionFCollectionAiTask 实例对象
     * @return 影响行数
     */
    int insert(CollectionFCollectionAiTask collectionFCollectionAiTask);

    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<CollectionFCollectionAiTask> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<CollectionFCollectionAiTask> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<CollectionFCollectionAiTask> 实例对象列表
     * @return 影响行数
     */
    int insertOrUpdateBatch(@Param("entities") List<CollectionFCollectionAiTask> entities);

    /**
     * 修改数据
     *
     * @param collectionFCollectionAiTask 实例对象
     * @return 影响行数
     */
    int update(CollectionFCollectionAiTask collectionFCollectionAiTask);

    /**
     * 通过主键删除数据
     *
     * @param etlId 主键
     * @return 影响行数
     */
    int deleteById(Integer etlId);

    // 统计当日划分的催收客户总数
    @Select({
            "select ",
            "count(distinct `cus_no`) ",
            "from `collection_f_collection_ai_task` ",
            "where `rcd_tim` between #{startDay,jdbcType=TIMESTAMP} ",
            "and #{endDay,jdbcType=TIMESTAMP} and src_cod = #{sourceCode} and srv_typ = '1'"
    })
    int countCusNo(@Param("startDay") Date startDay, @Param("endDay")Date endDay, @Param("sourceCode")String sourceCode);

    List<CollectionFCollectionAiTask> selectByDatePageLimit(
            @Param("sourceCode") String sourceCode,
            @Param("startDay") Date startDay,
            @Param("endDay") Date endDay,
            @Param("etlId") Integer etlId,
            @Param("pageLimit") Integer pageLimit);
}