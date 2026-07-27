package cn.caijiajia.collectionchannel.application.service.followup;

import lombok.Data;

import java.util.Date;

/**
 * The type Follow up job context.
 */
@Data
public class FollowUpJobContext  {

    private Integer shardingTotal;

    /**
     * 当前分片号
     */
    private Integer shardingItem;

    private String tenantCode;

    private Date executeDate;

}
