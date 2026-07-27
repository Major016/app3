package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.DeductRecordListModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.io.Serializable;

/**
 * 扣款查询列表响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "扣款查询列表响应")
@Data
public class DeductRecordListResponse implements Serializable {
    private static final long serialVersionUID = 5897643847917837787L;
    @ApiModelProperty(value = "数据")
    private Page<DeductRecordListModel> data;
}
