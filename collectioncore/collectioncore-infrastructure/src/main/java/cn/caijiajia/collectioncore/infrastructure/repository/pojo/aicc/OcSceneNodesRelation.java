package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * oc_knowledge_infos
 * @author  liuxiang
 * @date: 2024-06-18 17:56:37
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="oc_scene_nodes_relation")
public class OcSceneNodesRelation {

     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
     private String nodeUid;
     private String relationUid;
     private String relationType;



}
