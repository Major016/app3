package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ChannelCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.QueueStatus;
import cn.fintecher.fplms.entity.domain.QLightChannel;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Description 渠道查询Request
 * @Date 2020/11/18 16:11
 **/
@Data
public class LightChannelSearchRequest {

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty(notes = "渠道类型")
    private ChannelCategory channelCategory;

    @ApiModelProperty("复核人")
    private  String reviewer;

    @ApiModelProperty("修改人姓名")
    private String updateName;

    @ApiModelProperty(notes = "启用状态")
    private CommonState status;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QLightChannel qLightChannel =  QLightChannel.lightChannel;
        if(StringUtils.isNotBlank(queueCode)){
            booleanBuilder.and(qLightChannel.queueCode.like(queueCode.concat("%")));
        }
        if(StringUtils.isNotBlank(queueName)){
            booleanBuilder.and(qLightChannel.queueName.like(queueName.concat("%")));
        }
        if(Objects.nonNull(channelCategory)){
            booleanBuilder.and(qLightChannel.channelCategory.eq(channelCategory));
        }
        if(StringUtils.isNotBlank(updateName)){
            booleanBuilder.and(qLightChannel.updateName.like(updateName.concat("%")));
        }
        if (StringUtils.isNotBlank(reviewer)){
            booleanBuilder.and(qLightChannel.reviewer.like(reviewer.concat("%")));
        }
        if(Objects.nonNull(status)){
            booleanBuilder.and(qLightChannel.status.eq(status));
        }
        return booleanBuilder;
    }
}
