package cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="quality_item_bind_illegal_item")
public class QualityItemBindIllegalItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String qualityItemCode;

    private String illegalItemCode;

    private Date createdAt;

    private Date updatedAt;

    private String createdBy;

    private String updatedBy;

}