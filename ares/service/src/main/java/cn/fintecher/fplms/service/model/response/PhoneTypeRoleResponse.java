package cn.fintecher.fplms.service.model.response;

import lombok.Data;

@Data
public class PhoneTypeRoleResponse {
    private long id;
    private String paramCode;
    private String paramName;
    private String paramValue;
    private boolean authFlag;
}
