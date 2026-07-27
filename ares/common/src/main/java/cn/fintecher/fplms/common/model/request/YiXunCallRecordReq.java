package cn.fintecher.fplms.common.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YiXunCallRecordReq {

    /**
     * 校验类型
     */
    private String verifyType;

    /**
     * 校验list
     */
    private List<String> verifyList;
}
