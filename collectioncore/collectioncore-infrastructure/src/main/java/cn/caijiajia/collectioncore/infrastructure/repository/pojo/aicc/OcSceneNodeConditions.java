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
import java.util.Date;

/**
 * oc_scene_node_conditions
 * @author  wangtianqi
 * @date: 2025-07-10 17:56:37
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="oc_scene_node_conditions")
public class OcSceneNodeConditions {

     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
     private String broadText;
     private Date updatedAt;


}
