package cn.caijiajia.collectioncore.common.req;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 工作电话通话记录 req
 *
 * @author wangdayong
 * @date 2025/01/16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkPhoneCallRecordReq {
    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("开始时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @ApiModelProperty("结束时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;
}
