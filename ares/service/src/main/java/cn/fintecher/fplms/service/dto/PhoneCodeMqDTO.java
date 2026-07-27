package cn.fintecher.fplms.service.dto;

import lombok.*;

import java.util.Date;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PhoneCodeMqDTO {
    private String uid;

    private String callCode;

    private Date callTime;

}
