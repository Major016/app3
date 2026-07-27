package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MgmResp {
    private long totalNum; // 总数量
    private List<M2MgmInfoVo> list;
}


