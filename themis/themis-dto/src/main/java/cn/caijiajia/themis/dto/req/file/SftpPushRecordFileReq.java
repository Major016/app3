package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 批次材料文件获取请求
 *
 * @author shijianpeng
 */
@ApiModel("批次材料文件获取请求")
@Data
public class SftpPushRecordFileReq {
    @ApiModelProperty("id")
    @NotNull(message = "id必传")
    private Long id;
}
