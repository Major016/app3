package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;


/**
 * AI音色训练音频上传Req
 * @author wangtianqi
 * @date 2025/2/17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTimbreTrainAudioUploadReq {

    @ApiModelProperty("上传id，第一次调用返回")
    private String uploadId;

    @ApiModelProperty("文件名称filename")
    private String filename;

    @ApiModelProperty("保存的文件名，第一次调用返回")
    private String key;

    @ApiModelProperty("附件")
    private MultipartFile file;

    @NotNull(message = "状态不能为空")
    @ApiModelProperty("状态属性：start, load")
    private String status;

    @ApiModelProperty("当前是第几个分片数，从1开始递增")
    private Integer partNumber;

    @ApiModelProperty("当前分片文件大小")
    private Long partSize;

}
