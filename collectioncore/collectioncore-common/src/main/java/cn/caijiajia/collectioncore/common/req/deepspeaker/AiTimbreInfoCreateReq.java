package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 音色新增接口
 * @author pf
 * @create 2026-04-10 16:05
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "AiTimbreInfoCreateReq", description = "音色新增请求参数")
public class AiTimbreInfoCreateReq {
    /**
     * 音色key
     */
    @NotNull(message = "音色key不能为空")
    private String timbreKey;

    /**
     * 音色名称
     */
    @NotNull(message = "音色名称不能为空")
    private String timbreName;

    /**
     * 音色说明
     */
    private String timbreInfo;

    /**
     * TTS服务 音色类型：shuhe、jietong、zijie
     */
    @NotNull(message = "TTS服务不能为空")
    private String type;

    /**
     * 创建人名称
     */
    private String creatorName;

    /**
     * 音色模型
     */
    @NotNull(message = "音色模型不能为空")
    private String timbreMode;

    /**
     * 音色使用平台
     */
    @NotNull(message = "音色使用平台不能为空")
    private String platform;
}