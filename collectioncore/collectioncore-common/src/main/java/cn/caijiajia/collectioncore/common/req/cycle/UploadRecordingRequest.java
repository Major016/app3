package cn.caijiajia.collectioncore.common.req.cycle;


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
public class UploadRecordingRequest {

    private String ossUrl;

    private long callTime;

    private String uid;

    private String clientName;

    private String staffId;

    private String staffName;
}
