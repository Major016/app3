package cn.caijiajia.themis.dto.resp.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 批次材料密码获取响应
 *
 * @author shijianpeng
 */
@ApiModel("批次材料密码获取响应")
@Data
public class SftpPushRecordPasswordResp implements Serializable {
    private static final long serialVersionUID = -3441048637768516506L;
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("文件密码")
    private String filePassword;
}
