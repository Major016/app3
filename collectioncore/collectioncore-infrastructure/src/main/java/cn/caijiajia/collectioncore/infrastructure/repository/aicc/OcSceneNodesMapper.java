package cn.caijiajia.collectioncore.infrastructure.repository.aicc;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc.OcSceneNodes;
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
public interface OcSceneNodesMapper extends BaseMapper<OcSceneNodes> {


    @Select("<script>" +
            "select id,t_uid as tUid,deleted,node_code as nodeCode from  oc_scene_nodes " +
            "<where> " +
            "node_code in " +
            "<foreach collection='nodeCodes' item='item' open='(' separator=',' close=')'>" +
            "#{item}  " +
            "</foreach>" +
            "and deleted = 0" +
            "</where>" +
            "</script>")
    List<OcSceneNodes> listByNodeCodes(@Param("nodeCodes") List<String> nodeCodes);
}
