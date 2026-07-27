package cn.caijiajia.themis.dto.resp.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 批次材料文件获取响应
 *
 * @author shijianpeng
 */
@ApiModel("批次材料文件获取响应")
@Data
public class SftpPushRecordFileResp {
    @ApiModelProperty("文件下载地址")
    private String fileUrl;
}
