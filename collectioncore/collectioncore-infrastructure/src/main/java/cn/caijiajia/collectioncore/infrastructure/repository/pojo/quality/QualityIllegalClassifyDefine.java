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
@Table(name="quality_illegal_classify_define")
public class QualityIllegalClassifyDefine {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String classifyCode;

    private String classifyName;

    private String parentClassifyCode;

    private Boolean delFlag;

    private Date createdAt;

    private Date updatedAt;

    private String createdBy;

    private String updatedBy;

}