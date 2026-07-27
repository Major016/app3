package cn.fintecher.fplms.service.model.request;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 客服小结查询
 *
 * @author shijianpeng
 */
@Data
public class KfInboundRequest implements Serializable {
    private static final long serialVersionUID = 8546702278397281123L;
    @NotBlank(message = "客户Uid不能为空")
    private String uid;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
    @NotNull(message = "分页页码不为空")
    private Integer page;
    @NotNull(message = "分页大小不为空")
    private Integer size;
}
