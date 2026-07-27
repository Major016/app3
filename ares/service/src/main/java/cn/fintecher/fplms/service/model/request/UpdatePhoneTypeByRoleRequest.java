package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class UpdatePhoneTypeByRoleRequest {

    @NotNull
    private Long roleId;

    private List<String> paramCodeList;
}
