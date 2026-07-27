package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RiskCustomBehaviorScoreCardResp {

    private Integer etlId;
    private String uid;
    private Date adtTim;
    private Date fstBrwTim;
    private String ovdStt;
    private String cusFlg;
    private String flgDsc;
    private String bscVal;
    private Long bscGrp;
    private String day;
    private Date etlCrtTim;
    private Date etlUpdTim;
}
