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
 * oc_knowledge_infos
 * @author  liuxiang
 * @date: 2024-06-18 17:56:37
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="oc_knowledge_infos")
public class KnowledgeInfos {

     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
     private String tUid;
     private String orgCode;
     private String question;
     private Integer status;
     private String classifyUid;
     private String taskUid;
     private String detailUid;
     private Integer version;
     private Date createdAt;
     private String creatorUid;
     private Date updatedAt;
     private String updatorUid;
     private Integer deleted;
     private Integer approveStatus;


}
