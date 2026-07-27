package cn.caijiajia.collection.common.resp.amque;

import cn.caijiajia.collection.common.bo.amque.AmqueHistoryCustBo;
import cn.caijiajia.collection.common.bo.amque.QueryOutHistoryCustDetailBo;
import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AmqueHistoryCustResp {
    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Long recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("催记数据")
    private List<AmqueHistoryCustBo> infoList;


}
