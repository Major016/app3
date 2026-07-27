package cn.caijiajia.themis.dto.resp.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * FilePartChunkFinishResp
 *
 * @author qiumingli
 */
@ApiModel(value = "FilePartChunkFinishResp", description = "分片上传文件完成")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilePartChunkFinishResp implements Serializable {
    private static final long serialVersionUID = -3418241076145257574L;
    @ApiModelProperty("可选返回 url 用来决定文件的下载地址")
    private String value;

}
