package cn.caijiajia.collection.common.req.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 马上AI删除名单请求体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BatchDeleteAudioRecordReq {
    private String taskCode;

    private List<String> list;
}
