package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadRecordingDetailResp {

    private String customer_id;

    private String id;

    private String source_id;

    private String staff_id;
}
