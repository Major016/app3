package cn.caijiajia.textengine.repository.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * AI对话消息表
 *
 * @author admin
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "text_engine_message")
public class TextEngineMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 生成开场白的uuid
     * 默认值：''
     */
    @Column(name = "greeting_uuid")
    @ApiModelProperty("生成开场白的uuid")
    private String greetingUuid;

    /**
     * 文本机器人uuid
     * 默认值：''
     */
    @Column(name = "robot_uuid")
    @ApiModelProperty("文本机器人uuid")
    private String robotUuid;

    /**
     * 机器人与模型配置的关系uud
     * 默认值：''
     */
    @Column(name = "relation_uuid")
    @ApiModelProperty("机器人与模型配置的关系uud")
    private String relationUuid;

    /**
     * 会话ID
     * 默认值：''
     */
    @Column(name = "session_id")
    @ApiModelProperty("会话ID")
    private String sessionId;

    /**
     * 消息ID
     * 默认值：''
     */
    @Column(name = "message_id")
    @ApiModelProperty("消息ID")
    private String messageId;

    /**
     * 用户id
     * 默认值：''
     */
    @Column(name = "uid")
    @ApiModelProperty("用户id")
    private String uid;

    /**
     * 机器人对话uuid,openAi返回使用
     * 默认值：''
     */
    @Column(name = "robot_chat_uuid")
    @ApiModelProperty("机器人对话uuid,openAi返回使用")
    private String robotChatUuid;

    @Column(name = "robot_content")
    @ApiModelProperty("机器人内容")
    private String robotContent;

    @Column(name = "user_content")
    @ApiModelProperty("用户内容")
    private String userContent;

    @Column(name = "model_content")
    @ApiModelProperty("模型输出内容")
    private String modelContent;

    /**
     * 情绪
     * 默认值：''
     */
    @Column(name = "emotion")
    @ApiModelProperty("情绪")
    private String emotion;

    /**
     * 意图
     * 默认值：''
     */
    @Column(name = "intention")
    @ApiModelProperty("意图")
    private String intention;

    /**
     * 接入方编码
     * 默认值：''
     */
    @Column(name = "accessor_code")
    @ApiModelProperty("接入方编码")
    private String accessorCode;

    @Column(name = "extended_data")
    @ApiModelProperty("扩展数据(JSON)")
    private String extendedData;

    /**
     * 是否删除: 0-否, 1-是
     * 默认值：0
     */
    @Column(name = "is_deleted")
    @ApiModelProperty("是否删除: 0-否, 1-是")
    private Byte isDeleted;

    @Column(name = "created_at")
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @Column(name = "updated_at")
    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
