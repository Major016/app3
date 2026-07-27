package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author admin
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentReq {

    @ApiModelProperty("文件名字")
    private String fileName;

    @ApiModelProperty("oss地址")
    private String ossUrl;

}
