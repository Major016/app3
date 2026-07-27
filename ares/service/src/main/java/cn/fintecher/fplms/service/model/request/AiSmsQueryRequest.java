package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * ai短信查询
 */
@Data
public class AiSmsQueryRequest {

    /**
     * 客户号
     */
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    /**
     * 联系人ID
     */
    @NotNull(message = "联系人ID不能为空")
    private Long contId;
    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private Date startDate;
    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private Date endDate;

    /**
     * 短信码
     */
    private String templateCode;
    /**
     * 页号
     */
    @NotNull(message = "页号不能为空")
    private Integer pageNo;
    /**
     * 页大小
     */
    @NotNull(message = "页大小不能为空")
    private Integer pageSize;


}
