package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 绩效详单下载
 * @author qiumignli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasureReportDownloadResp {
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("表头")
    private List<List<String>> head;
    @ApiModelProperty("表体")
    private List<List<String>> data;
}
