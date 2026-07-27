package cn.caijiajia.collectioncore.infrastructure.repository.aicc;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodes;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodesRelation;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * OcSceneNodes
 * @author liuxiang2640
 * @date 2024/6/18
 * description: OcSceneNodes
 */
public interface OcSceneNodesRelationMapper extends BaseMapper<OcSceneNodes> {


    @Select("<script>" +
            "select id,node_uid as nodeUid,relation_uid as relationUid,relation_type as relationType from oc_scene_nodes_relation " +
            "<where> " +
            "node_uid in " +
            "<foreach collection='nodeUidList' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            " and relation_type = 'know'" +
            "</where>" +
            "</script>"
    )
    List<OcSceneNodesRelation> listByNodeUids(@Param("nodeUidList") List<String> nodeUidList);
}
