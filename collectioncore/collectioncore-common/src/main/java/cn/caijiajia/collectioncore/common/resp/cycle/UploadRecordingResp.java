package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadRecordingResp {

    private int code;

    /**
     * 错误信息，如果无措，其值为ok
     */
    private String message;

    /**
     * 表示对应的那一条录音是否已经成功上传
     */
    private boolean success;

    /**
     * call 对象的 source_id
     */
    private String source_id;

    private UploadRecordingDetailResp data;
}
