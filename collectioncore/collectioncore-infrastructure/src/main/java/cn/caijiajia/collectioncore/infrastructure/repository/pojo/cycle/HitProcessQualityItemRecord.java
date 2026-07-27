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
@Table(name="hit_process_quality_item_record")
public class HitProcessQualityItemRecord {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 质检结果表主键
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
     * @Description 流程质检项名称
     */
     private String processName;
 

    /**
     * @Description 质检结果: 1：true，0：false
     */
     private Integer qualityResult;
 

    /**
     * @Description 加分/扣分分数
     */
     private Integer score;
 

    /**
     * @Description 前置条件
     */
     private String preCondition;
 

    /**
     * @Description 质检条件
     */
     private String qualityCondition;
 

    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
 

}
