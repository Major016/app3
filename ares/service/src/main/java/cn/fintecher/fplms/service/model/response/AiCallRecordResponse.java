package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * AI催记响应
 *
 * @author shijianpeng
 */
@Data
public class AiCallRecordResponse implements Serializable {
    private static final long serialVersionUID = 5028531372424919570L;
    @ApiModelProperty("总记录数")
    private Long recordTotalCount;
    @ApiModelProperty("每页条数")
    private Long pageSize;
    @ApiModelProperty("催记数据")
    private List<Info> infoList;

    /**
     * 催记数据
     */
    @Data
    public static class Info implements Serializable {
        private static final long serialVersionUID = 5073800082208714396L;
        @ApiModelProperty("催收类型")
        private String collectionType;
        @ApiModelProperty("催收状态")
        private String collectionStatus;
        @ApiModelProperty("催收时间")
        private Date collectionAt;
        @ApiModelProperty("联系人名称")
        private String contactsName;
        @ApiModelProperty("联系人手机号")
        private String contactsTelphone;
        @ApiModelProperty("标签")
        private String tag;
        @ApiModelProperty("催收外包公司")
        private String sourceName;
        @ApiModelProperty("流水号")
        private String bizSerial;
        @ApiModelProperty("是否可以播放录音")
        private Boolean isPlay;
        @ApiModelProperty("供应商侧话务结果唯一流水号")
        private String callSerial;
    }

}
