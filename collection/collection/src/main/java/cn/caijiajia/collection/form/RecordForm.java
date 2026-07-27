package cn.caijiajia.collection.form;

import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 录音文件回调表单
 * Created by xuhualong on 2017/2/11.
 */
@ApiModel(value = "录音回调表单")
@Data
public class RecordForm {
    @ApiModelProperty(value = "录音列表", required = true)
    private List<Record> recordList;

    @ApiModelProperty(value = "录音数量", required = false)
    private int count;

    private Date stime;

    private Date etime;

    @ApiModelProperty(value = "租户id", required = false)
    private String sourceId;

    public String validate() {
        if (CollectionUtils.isEmpty(recordList)) {
            return ErrorResponseConstants.EMPTY_RECORD_MSG;
        }
        for (Record record : recordList) {
            if (StringUtils.isEmpty(record.getCallId()) ||
                    StringUtils.isEmpty(record.getCalled()) ||
                    StringUtils.isEmpty(record.getDevice())) {
                return ErrorResponseConstants.ERROR_RECORD_MSG;
            }


        }
        return null;

    }
}
