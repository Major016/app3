package cn.caijiajia.aresplus.dto.resp.caseinfo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseInfoRecordInfoResp {

    private String result = "201";
    private String description = "查询成功！";
    private String caseNumber;
    private String uid;
    private String index;
    private String page;
    private String size;
}
