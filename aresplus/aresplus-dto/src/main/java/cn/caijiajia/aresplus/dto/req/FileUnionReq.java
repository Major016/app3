package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author qiumingli
 */
@ApiModel("上传文件关联行为")
@Data
public class FileUnionReq implements Serializable {
    private static final long serialVersionUID = 1452391777929478361L;
    @ApiModelProperty(value = "上传文件表的id")
    private Long fileId;

    @ApiModelProperty(value = "上传文件表的id加密")
    private String fileIdEn;

    @ApiModelProperty(value = "关联表id")
    private Long unionId;

    @ApiModelProperty(value = "关联表的唯一件")
    private String unionUniqueKey;

    @ApiModelProperty(value = "关联表类型")
    private String unionType;
}
