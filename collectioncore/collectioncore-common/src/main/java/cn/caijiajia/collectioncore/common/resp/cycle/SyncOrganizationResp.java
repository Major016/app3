package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncOrganizationResp {

    /**
     * 错误信息，如果无措，其值为ok
     */
    private String message;

    /**
     * 表示对应的那一条录音是否已经成功上传
     */
    private boolean success;

    /**
     * 部门对象的id
     */
    private String id;
}
