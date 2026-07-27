package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liuxiang2640
 * @date 2022/4/6
 * description: QualityCallbackBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityCallbackBo {

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 是否识别成功
     */
    private Boolean status;

    /**
     * 状态码对应描述
     */
    private String message;

    /**
     * 质检流水号
     */
    private String source_id;

    /**
     * 更新时间
     */
    private String update_time;


    /**
     * 质检确认时间
     */
    private Date verify_time;

    /**
     * 质检人id
     */
    private String staff_id;

    /**
     * 质检人姓名
     */
    private String staff_name;
}
