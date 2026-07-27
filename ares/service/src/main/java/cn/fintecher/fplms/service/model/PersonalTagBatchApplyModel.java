package cn.fintecher.fplms.service.model;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 客户标签批量调整上传模型
 * @Date: 9:54 上午 2020/11/26
 */

@Data
public class PersonalTagBatchApplyModel {
    @ApiModelProperty(value = "客户ID")
    @ExcelProperty(index = 0)
    private String personalId;

    @ApiModelProperty(value = "需要释放的标签")
    @ExcelProperty(index = 1)
    private String deleteTags;

    @ApiModelProperty(value = "需要新增的标签")
    @ExcelProperty(index = 2)
    private String addTags;

    @ApiModelProperty(value = "调整注记")
    @ExcelProperty(index = 3)
    private String note;

    @ApiModelProperty(value = "需要释放的标签模型集合")
    private List<TagModel> delTagModels;

    @ApiModelProperty(value = "需要新增的标签模型集合")
    private List<TagModel> addTagModels;
}
