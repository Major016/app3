package cn.fintecher.fplms.service.model.request;

import lombok.Data;

@Data
public class UserProfileFieldRequest {
    private String fieldCode;
    private String fieldValue;
}
