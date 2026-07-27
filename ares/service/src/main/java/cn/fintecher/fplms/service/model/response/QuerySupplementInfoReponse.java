package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.vo.SupplementInfoVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuerySupplementInfoReponse {

    private String supplementInfo;

    private List<SupplementInfoVo> images;


}
