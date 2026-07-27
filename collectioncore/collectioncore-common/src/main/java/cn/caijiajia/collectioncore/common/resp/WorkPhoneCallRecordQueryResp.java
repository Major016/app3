package cn.caijiajia.collectioncore.common.resp;


import cn.caijiajia.collectioncore.common.vo.WorkPhoneCallRecordVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xiongzixuan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneCallRecordQueryResp {

    private List<WorkPhoneCallRecordVo> result;
}
