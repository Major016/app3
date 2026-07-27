package cn.caijiajia.collection.common.req.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 马上AI更新名单请求体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BatchUpdateMetadataReq {
    private String taskCode;

    private List<UpdateMetadataCallListDTO> list;


    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class UpdateMetadataCallListDTO {
        private String audioRecordCode;  // 外呼名单编码, 本次使用客户号注值

        private Object extendInfos;
    }

}
