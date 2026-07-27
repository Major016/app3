package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** 委外批次列表页面提交对象
 * @Author: gufeng
 * @Date: 2022/1/07 16:37
 * @Description:
 */
@Data
public class OutSourceBatchRecordFileRequest {

    private List<OutSourceBatchRecordRequest> data;


}
