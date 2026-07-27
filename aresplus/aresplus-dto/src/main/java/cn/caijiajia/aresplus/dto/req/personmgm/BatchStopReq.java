package cn.caijiajia.aresplus.dto.req.personmgm;

import lombok.Data;

import java.util.List;

@Data
public class BatchStopReq {
    List<Long> ruleConfiglist;
}
