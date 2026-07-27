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
@Table(name="quality_asr_info")
public class QualityAsrInfo {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 推送质检流水号(推送录音流水号)
     */
     private String sourceId;
 

    /**
     * @Description quality_xunhuan_callback_log表主键
     */
     private Long qualityCallbackLogId;
 

    /**
     * @Description 客户uid
     */
     private String uid;
 

    /**
     * @Description 回话id
     */
     private String conversationId;
 

    /**
     * @Description 转义句子id
     */
     private String transcriptId;
 

    /**
     * @Description 单条录音语句id（循环返回）
     */
     private String statementId;
 

    /**
     * @Description 单位毫秒 注意：不是时间戳，这里是相对时间，是这句话在这个录音中的位置的开始位置
     */
     private Long statementBegin;
 

    /**
     * @Description 单位毫秒 注意：不是时间戳，这里是相对时间，是这句话在这个录音中的位置的结束位置
     */
     private Long statementEnd;
 

    /**
     * @Description 说话人角色:S代表坐席，C代表客户
     */
     private String speakerType;
 

    /**
     * @Description 录音翻译文本信息(无json)
     */
     private String audioTranslation;
 

    /**
     * @Description 音量
     */
     private String loudness;
 

    /**
     * @Description 置信度
     */
     private String prob;
 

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
