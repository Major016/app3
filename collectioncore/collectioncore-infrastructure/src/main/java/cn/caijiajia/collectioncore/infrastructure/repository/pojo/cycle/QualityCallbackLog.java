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
@Table(name="quality_callback_log")
public class QualityCallbackLog {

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
     * @Description 循环回调code状态码
     */
     private Integer aiCallbackCode;
 

    /**
     * @Description 语音或文本解析状态 1：成功 0：失败
     */
     private Integer aiCallbackStatus;
 

    /**
     * @Description 语音或文本解析失败原因
     */
     private String aiCallbackMessage;
 

    /**
     * @Description 质检语音更新时间
     */
     private String aiCallbackUpdateAt;
 

    /**
     * @Description 人工复检确认时间
     */
     private String manualCallbackVerifyAt;
 

    /**
     * @Description 质检人id
     */
     private String manualCallbackStaffId;
 

    /**
     * @Description 质检人姓名
     */
     private String manualCallBackStaffName;
 

    /**
     * @Description AI:ai回调 MANUAL:人工回调
     */
     private String callbackType;
 

    /**
     * @Description AUDIO:录音 or TEXT:文本
     */
     private String metaDataType;
 

    /**
     * @Description 查询ASR结果 SUCCESS,FAILED,INIT
     */
     private String queryAsrResult;
 

    /**
     * @Description 查询ASR结果失败原因
     */
     private String queryAsrResultMsg;
 

    /**
     * @Description 查询质检结果 SUCCESS,FAILED,INIT
     */
     private String queryQualityResult;
 

    /**
     * @Description 查询ASR结果失败原因
     */
     private String queryQualityResultMsg;
 

    /**
     * @Description null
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
