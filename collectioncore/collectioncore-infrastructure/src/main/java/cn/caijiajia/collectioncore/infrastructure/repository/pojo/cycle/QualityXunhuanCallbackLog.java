package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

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
 * @description 
 * @author  liuxiang
 * @date: 2022-04-16 09:56:37
 */

@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(name="quality_xunhuan_callback_log")
public class QualityXunhuanCallbackLog {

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
     * @Description 循环质检单单号
     */
     private String checkListId;


    /**
     * @Description AUDIO:录音 or TEXT:文本
     */
    private String metaDataType;

    /**
     * @Description ASR:asr回调 AI:ai回调 MANUAL:人工回调
     */
     private String callBackType;


    /**
     * @Description 查询结果 SUCCESS,FAILED,INIT,NEEDLESS
     */
     private String queryStatus;
 

    /**
     * @Description 查询结果失败原因
     */
     private String queryStatusMsg;
 

    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
 

}
