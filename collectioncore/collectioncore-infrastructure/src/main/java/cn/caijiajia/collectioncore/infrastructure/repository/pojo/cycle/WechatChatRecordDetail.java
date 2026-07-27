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
@Table(name="wechat_chat_record_detail")
public class WechatChatRecordDetail {

    /**
     * @Description 主键
     */
     @Id
     @GeneratedValue(strategy = GenerationType.AUTO)
     private Long id;
 

    /**
     * @Description 微信会话id
     */
     private Long wechatSessionId;
 

    /**
     * @Description 说话角色 S代表坐席，C代表客户
     */
     private String role;
 

    /**
     * @Description 发送时间
     */
     private Date sendTime;
 

    /**
     * @Description 内容类型:TEXT or IMAGE
     */
     private String contentType;
 

    /**
     * @Description 子内容类型:1:文字；3:图片；34:语音
     */
     private String subContentType;
 

    /**
     * @Description 内容
     */
     private String content;
 

    /**
     * @Description 是否撤回 1:撤回 0：未撤回
     */
     private Integer isRecalled;

    /**
     * @Description 外部资源id
     */
    private String externalId;
 

    /**
     * @Description 创建时间
     */
     private Date createdAt;
 

    /**
     * @Description 更新时间
     */
     private Date updatedAt;
     /**
     * @Description AOCHUANG:工作手机|AOCHUANG_CLOUD:云手机
     */
     private String workMode;

 

}
