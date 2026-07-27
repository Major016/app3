package cn.caijiajia.collection.common.resp.amque;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourcingRecordsResp {

    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Integer recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("催记数据")
    private List<Info> infoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Info {

        @ApiModelProperty("催收类型（短信，电话）")
        private String collectionType;

        @ApiModelProperty("催收状态")
        private String collectionStatus;

        @ApiModelProperty("催收内容")
        private String collectionContent;

        @ApiModelProperty("催收时间")
        private Date collectionAt;

        @ApiModelProperty("客户号")
        private String custNo;

        @ApiModelProperty("客户名称")
        private String selfName;

        @ApiModelProperty("客户手机号")
        @JSONField(serializeUsing = MobileLastSerializer.class)
        private String selfTelphone;

        @ApiModelProperty("联系人名称")
        private String contactsName;

        @ApiModelProperty("联系人手机号")
        @JSONField(serializeUsing = MobileLastSerializer.class)
        private String contactsTelphone;

        @ApiModelProperty("联系人关系")
        private String contactsRelationShip;

        @ApiModelProperty("催收外包公司")
        private String sourceId;

        @ApiModelProperty("标签")
        private String tag;

        @ApiModelProperty("催收外包公司")
        private String sourceName;

        @ApiModelProperty("流水号")
        private String bizSerial;

        @ApiModelProperty("是否可以播放录音")
        private Boolean isPlay;

    }

}
