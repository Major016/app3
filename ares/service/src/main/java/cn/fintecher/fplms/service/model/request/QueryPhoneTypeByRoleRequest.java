package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class QueryPhoneTypeByRoleRequest {
    @NotNull
    private Long roleId;
}
