package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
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
 * @date: 2022-04-16 09:56:37
 */

@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="quality_result_info")
public class QualityResultInfo {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 流水类型（AI:智能 ，MANUAL：人工）
     */
     private String serialType;
 

    /**
     * @Description 推送质检流水号(推送录音流水号)
     */
     private String sourceId;
 

    /**
     * @Description quality_xunhuan_callback_log表主键
     */
     private Long qualityCallbackLogId;
 

    /**
     * @Description 质检类型 text or audio or unknown）
     */
     private String qualityType;
 

    /**
     * @Description 质检结果:1：通过，0：不通过
     */
     private Integer qualified;
 

    /**
     * @Description 质检分数
     */
     private Integer score;
 

    /**
     * @Description 通话开始
     */
     private String qualityStart;
 

    /**
     * @Description 通话时间
     */
     private Integer callLength;
 

    /**
     * @Description 坐席id
     */
     private String staffId;
 

    /**
     * @Description 坐席姓名
     */
     private String staffName;
 

    /**
     * @Description 客户uid
     */
     private String uid;
 

    /**
     * @Description 人工质检状态:1：已复检，0：未复检
     */
     private Integer verified;
 

    /**
     * @Description 最近人工质检id
     */
     private String verifiedStaffId;
 

    /**
     * @Description 最近人工质检姓名
     */
     private String verifiedStaff;
 

    /**
     * @Description 最近人工质检时间
     */
     private String verifiedTime;
 

    /**
     * @Description 备注
     */
     private String remark;
 

    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
 

}
