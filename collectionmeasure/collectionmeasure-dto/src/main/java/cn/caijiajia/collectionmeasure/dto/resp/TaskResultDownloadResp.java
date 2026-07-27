package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 任务结果下载响应
 *
 * @author shijianpeng
 */
@Data
public class TaskResultDownloadResp {
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("表头")
    private List<List<String>> head;
    @ApiModelProperty("表体")
    private List<List<String>> data;
}
