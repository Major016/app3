package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;


/**
 * AI音色训练音频分片上传结束Req
 * @author wangtianqi
 * @date 2025/2/17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTimbreTrainAudioUploadFinishReq {

    @ApiModelProperty("上传id，第一次调用返回")
    private String uploadId;

    @ApiModelProperty("保存的文件名，第一次调用返回")
    private String key;

    @ApiModelProperty("文件分片列表")
    private List<AiTimbreUploadPartDetail> partList;


}
