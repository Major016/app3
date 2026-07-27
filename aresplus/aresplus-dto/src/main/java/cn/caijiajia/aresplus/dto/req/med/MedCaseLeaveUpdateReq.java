package cn.caijiajia.aresplus.dto.req.med;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 调解案件留案更新请求
 *
 * @author shijianpeng
 */
@Data
public class MedCaseLeaveUpdateReq {
    @ApiModelProperty("调解编号")
    @NotEmpty(message = "调解编号不能为空")
    private List<String> medNoList;
    @ApiModelProperty("留案日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "留案日期不能为空")
    private Date medLeaveDate;
}