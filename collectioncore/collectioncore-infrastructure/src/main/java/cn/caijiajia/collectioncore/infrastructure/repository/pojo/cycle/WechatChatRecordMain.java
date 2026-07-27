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
 * @date: 2022-04-01 22:56:19
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="wechat_chat_record_main")
public class WechatChatRecordMain {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 客户uid
     */
     private String uid;
 

    /**
     * @Description 客户手机号
     */
     private String mobile;
 

    /**
     * @Description 坐席id
     */
     private String staffId;
 

    /**
     * @Description 会话开始时间
     */
     private Date beginTime;
 

    /**
     * @Description 会话结束时间
     */
     private Date endTime;

    /**
     * @Description 归并来源
     */
     private String mergeSource;
 

    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
 

    /**
     * @Description 创建者
     */
     private String createdBy;
 

    /**
     * @Description 更新者
     */
     private String updatedBy;
     /**
     * @Description AOCHUANG:工作手机|AOCHUANG_CLOUD:云手机
     */
     private String workMode;

 

}
