package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: jian.li
 * @Description: 批量ID
 * @Date 2019/1/18
 */
@Data
public class BatchIdModel {

    @ApiModelProperty(value = "批量ID")
    private List<Long> ids;

}
