package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.WorkPhoneMsgRecordVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneMsgRecordQueryResp {

    private List<WorkPhoneMsgRecordVo> result;
}
