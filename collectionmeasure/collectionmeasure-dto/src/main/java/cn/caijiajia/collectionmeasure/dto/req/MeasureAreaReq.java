package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
public class MeasureAreaReq {

    @ApiModelProperty("用户姓名集合")
    private List<String> userNames;

    @NotNull
    @ApiModelProperty("测算日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date measureDate;

}
