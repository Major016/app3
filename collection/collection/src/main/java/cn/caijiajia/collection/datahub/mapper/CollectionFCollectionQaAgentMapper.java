package cn.caijiajia.collection.datahub.mapper;

import cn.caijiajia.collection.datahub.domain.CollectionFCollectionQaAgent;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * (CollectionQaAgent)表Mapper接口
 *
 * @author makejava
 * @since 2020-09-27 16:28:53
 */
public interface CollectionFCollectionQaAgentMapper extends BaseMapper<CollectionFCollectionQaAgent> {

    List<String> queryAgentIdsBySysName(@Param("sysName") String sysName);
}