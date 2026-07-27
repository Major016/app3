package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xiongzixuan.
 * @date 2021/3/10.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ELawyerLetterResp {

    private long total;

    private List<ELawyerLetterVo> data;
}
