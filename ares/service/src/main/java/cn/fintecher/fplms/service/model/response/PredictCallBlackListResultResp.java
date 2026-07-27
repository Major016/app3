package cn.fintecher.fplms.service.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan.
 * @date 2022/2/21.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallBlackListResultResp {

    private boolean stopPhone;

    private boolean stopCase;

    private boolean redPhone;
}
