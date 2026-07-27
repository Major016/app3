package cn.caijiajia.collectionchannel.dto.req.file;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 文件上传及跑批确认请求
 *
 * @author shijianpeng
 */
@ApiModel("文件上传及跑批确认请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileUploadReq extends BaseReq {
    private static final long serialVersionUID = 908785127757633952L;
    @ApiModelProperty("出催日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull
    private Date outDate;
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
