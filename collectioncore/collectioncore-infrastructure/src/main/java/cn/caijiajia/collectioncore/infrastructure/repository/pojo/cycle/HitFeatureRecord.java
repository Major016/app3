package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @description 
 * @author  liuxiang
 * @date: 2022-04-01 22:56:19
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="hit_feature_record")
public class HitFeatureRecord {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 质检结果流水编号
     */
     private Long qualityResultInfoId;
 

    /**
     * @Description 推送质检流水号(经营计划流水号)
     */
     private String sourceId;
 

    /**
     * @Description quality_xunhuan_callback_log表主键
     */
     private Long qualityCallbackLogId;
 

    /**
     * @Description 标签名称
     */
     private String labelName;
 

    /**
     * @Description 画像类型:加分：good、扣分：bad、其他：normal
     */
     private String imageType;
 

    /**
     * @Description 加分/扣分分数
     */
     private Integer score;
 

    /**
     * @Description 标签证据
     */
     private String labelEvidence;
 

    /**
     * @Description 命中的句子时间
     */
     private String evidenceTime;

    /**
     * @Description 句子id
     */
     private String segmentId;

    /**
     * @Description 命中的关键词
     */
     private String hitwords;


    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
 

}
