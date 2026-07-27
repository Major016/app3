package cn.caijiajia.aresplus.dto.resp.person;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 新增联系人上传返回
 * @author qiumingli
 */
@Data
public class AddPersonUploadResp implements Serializable {
    private static final long serialVersionUID = 2049291027448511240L;
    @ApiModelProperty(value = "文件")
    private Long fileId;
}
