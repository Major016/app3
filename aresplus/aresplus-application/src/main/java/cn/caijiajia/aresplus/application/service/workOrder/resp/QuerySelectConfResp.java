package cn.caijiajia.aresplus.application.service.workOrder.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The type Customer attachment resp.
 *
 * @author shijianpeng
 */
@Data
public class QuerySelectConfResp {
    @ApiModelProperty("疑似黑产标记")
    private List<String> suspiciousBlackMarkList;

    @ApiModelProperty("处理方式")
    private List<String> handleWayList;

    @ApiModelProperty("结案类型")
    private List<String> closeTypeList;
}
