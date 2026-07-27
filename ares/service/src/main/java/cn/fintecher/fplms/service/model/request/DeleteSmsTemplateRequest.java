package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeleteSmsTemplateRequest {
    @NotNull
    private Long templateId;
}
