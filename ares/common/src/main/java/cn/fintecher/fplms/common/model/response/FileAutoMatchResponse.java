package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @author chengyuanbo
 * @Description 案件附件上传自动匹配结果
 * @Date 2018/10/10 15:53
 */
@Data
public class FileAutoMatchResponse {

    @ApiModelProperty(value = "文件id")
    private Long fileId;

    @ApiModelProperty(value = "caseInfo表ID")
    private Long caseId;

    @ApiModelProperty("文件名称")
    private String fileName;

    @ApiModelProperty("原始文件名")
    @ExcelAnno(cellName = "文件名称")
    private String originalName;

    @ApiModelProperty("扩展名")
    private String extensionName;

    @ApiModelProperty("访问地址 相对地址")
    private String url;

    @ApiModelProperty("自动匹配结果(1 成功  0 失败)")
    private Integer result;

    @ApiModelProperty("自动匹配结果(成功,失败)")
    @ExcelAnno(cellName = "匹配结果")
    private String resultString;

    @ApiModelProperty("失败原因")
    @ExcelAnno(cellName = "备注")
    private String remark;

}
