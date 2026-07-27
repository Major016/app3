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
@Table(name="quality_illegal_item_define")
public class QualityIllegalItemDefine {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String illegalItemCode;

    private String illegalItemName;

    private String bizSceneCode;

    private String classifyCode;

    private Integer illegalLevel;

    private Boolean delFlag;

    private Integer enabledStatus;

    private Date createdAt;

    private Date updatedAt;

    private String createdBy;

    private String updatedBy;

    private String tenant;

}