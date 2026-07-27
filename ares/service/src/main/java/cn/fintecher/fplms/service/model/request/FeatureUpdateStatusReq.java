package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wdy
 * @date 2022-09-22
 */
@Data
public class FeatureUpdateStatusReq {

    @NotNull(message = "id not null")
    private Long id;

    @NotNull(message = "status not null")
    private String status;
}
