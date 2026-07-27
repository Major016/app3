package cn.caijiajia.collection.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 录音文件回调表单
 * Created by xuhualong on 2017/2/11.
 */
@ApiModel(value = "录音回调表单")
@Data
public class RecordFormV2 {
    @ApiModelProperty(value = "录音列表", required = true)
    private List<RecordV2> recordList;

    @ApiModelProperty(value = "录音数量", required = false)
    private int count;

    private Date stime;

    private Date etime;

    @ApiModelProperty(value = "租户id", required = false)
    private String sourceId;


}
