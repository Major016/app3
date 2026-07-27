package cn.caijiajia.themis.dto.req.mediate;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MedCaseLeaveCountReq extends MediateCaseInfoQueryReq {
    private static final long serialVersionUID = -5695586496231028429L;
}