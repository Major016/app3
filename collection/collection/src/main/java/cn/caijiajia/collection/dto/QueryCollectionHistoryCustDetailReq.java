package cn.caijiajia.collection.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryCollectionHistoryCustDetailReq {

    @ApiModelProperty("客户id")
    private String custId;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("分页条数")
    private Integer pageSize;

    @ApiModelProperty("分页页码")
    private Integer pageNum;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

}
