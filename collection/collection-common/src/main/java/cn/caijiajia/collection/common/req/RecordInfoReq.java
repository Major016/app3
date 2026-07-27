package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

/**
 * @author changyong
 * @date 2018/11/12 | 下午5:57
 * @Description
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询音频文件列表条件")
public class RecordInfoReq {

    @ApiModelProperty("当前页")
    @NotEmpty(message = "当前页不能为空")
    private Integer currentPage;

    @ApiModelProperty("当前页大小")
    @NotEmpty(message = "当前页大小不能为空")
    private Integer currentPageSize;

    @ApiModelProperty("开始时间-必填")
    private Date startDate;

    @ApiModelProperty("结束时间-必填")
    private Date endDate;

    @ApiModelProperty("被叫号码-选填")
    private String called;

    @ApiModelProperty("坐席编号-选填")
    private String agentId;

    @ApiModelProperty("avaya_record的id-选填")
    private Long avayaRecordId;

    @ApiModelProperty("设备号-选填")
    private String device;
}
