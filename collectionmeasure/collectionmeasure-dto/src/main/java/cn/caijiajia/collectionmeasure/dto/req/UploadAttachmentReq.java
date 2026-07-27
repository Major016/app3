package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author admin
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadAttachmentReq {

    @NotNull(message = "fileId不能为空")
    @ApiModelProperty("材料id")
    private String fileId;

    @NotNull(message = "fileName不能为空")
    @ApiModelProperty("fileName")
    private String fileName;

    @NotNull(message = "材料不能为空")
    @ApiModelProperty("材料")
    private MultipartFile multipartFile;

    @NotNull(message = "totalPart不能为空")
    @ApiModelProperty("总分片数")
    private Integer totalPart;

    @NotNull(message = "currentPartNum不能为空")
    @ApiModelProperty("当前是第几个分片数，从1开始递增")
    private Integer currentPartNum;

    @NotNull(message = "partSize不能为空")
    @ApiModelProperty("当前分片文件大小")
    private Long partSize;

    @NotNull(message = "上传类型不能为空")
    @ApiModelProperty("1:供应商材料，2:对账附件")
    private String type;
}
