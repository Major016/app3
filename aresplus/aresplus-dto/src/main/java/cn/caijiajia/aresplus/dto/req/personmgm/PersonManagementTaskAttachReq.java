package cn.caijiajia.aresplus.dto.req.personmgm;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonManagementTaskAttachReq {
    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("桶名")
    private String bucketName;

    @ApiModelProperty("文件类型")
    private String fileType;

    @ApiModelProperty("文件路径")
    private String folder;
}
