package cn.caijiajia.collectionchannel.dto.req.file;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 文件校验请求
 *
 * @author shijianpeng
 */
@ApiModel("文件校验请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileCheckReq extends BaseReq {
    private static final long serialVersionUID = 5710056820666973459L;
    @ApiModelProperty("文件类型")
    @NotEmpty
    private List<String> fileType;
    @ApiModelProperty(value = "上传的文件名称")
    @NotBlank
    private String fileName;
    @ApiModelProperty(value = "上传的文件内容")
    @NotEmpty
    private byte[] fileContent;
}
