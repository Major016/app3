package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * date: 2025年06月13日 19:31 <br/>
 *
 * @author sukailiang
 * @since JDK 1.8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantWorkPhoneCallRecordVo {

    /**
     * 租户
     */
    private String tenant;

    /**
     * 通话记录
     */
    private WorkPhoneCallRecordVo workPhoneCallRecordVo;
}
