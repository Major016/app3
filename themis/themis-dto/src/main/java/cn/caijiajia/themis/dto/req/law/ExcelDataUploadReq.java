package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * The type Excel data upload req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "ExcelDataUploadReq",description = "excel数据上传请求体")
public class ExcelDataUploadReq {

    /**
     * see cn.caijiajia.themis.application.excel.listener.ExcelFileTemplateEnum
     */
    @ApiModelProperty("模板号")
    @NotBlank(message = "模板号不能为空")
    private String templateCode;

    @ApiModelProperty("文件Id；~/file/part/upload接口返回的")
    @NotBlank(message = "fileIdEn不能为空")
    private String fileIdEn;


}
