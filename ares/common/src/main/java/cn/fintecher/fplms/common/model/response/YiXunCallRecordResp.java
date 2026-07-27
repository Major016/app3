package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.vo.YiXunCallRecordVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YiXunCallRecordResp {

    /**
     * 响应状态
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 结果
     */
    private List<YiXunCallRecordVo> result;
}
