package cn.caijiajia.collection.common.resp;

import cn.caijiajia.collection.common.resp.record.RecordInfoResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *
 * @author changyong
 * @date 2018/11/12 | 下午7:33
 *
 * @Description
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "音频记录查询接口返回")
public class RecordInfoDateResp {

    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Integer recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer recordCount;

    @ApiModelProperty("当前页")
    private Integer currentPage;

    @ApiModelProperty("音频信息")
    private List<RecordInfoResp> recordInfoResps;
}
