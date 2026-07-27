package cn.caijiajia.aresplus.dto.resp.reduction;

import cn.caijiajia.aresplus.dto.model.NotaryContractInfo;
import lombok.Data;

import java.util.Map;

@Data
public class ReductionApplyInfoRes {

    private Map<String, String> idcardMap;

    private Map<String, NotaryContractInfo> esignMap;

    private Map<String, String> intentionMap;
}
