package cn.caijiajia.collectioncore.infrastructure.repository.pojo.predict;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "collection_predict_call_record")
public class CollectionPredictCallRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String batchNo;

    private String uuid;

    private Long contId;

    private String uid;

    private String custNo;

    private String name;

    private String phone;

    private String relationship;

    private String ruleCode;

    private String status;

    private Date createdAt;

    private Date updatedAt;

}
