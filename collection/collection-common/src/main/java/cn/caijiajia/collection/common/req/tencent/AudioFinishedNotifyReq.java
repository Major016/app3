package cn.caijiajia.collection.common.req.tencent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AudioFinishedNotifyReq {
    /** 
     * 录音批次 
     */ 
    private String batchName;

    /** 
     * 文件类型 (0:单通道，1：左声道是客服，2：左声道是客户) 
     */ 
    private Integer trackType;

    /** 
     * 质检场景(1: 金融-内呼,2: 金融-外呼,3: 房产,4: 物流,5: 其他) 
     */ 
    private Integer industryId;

    /** 
     * 数据完成标识 
     */ 
    private Integer isComplete;
    
    /** 
     * 录音总数
     */ 
    private Integer totalCount;

}
