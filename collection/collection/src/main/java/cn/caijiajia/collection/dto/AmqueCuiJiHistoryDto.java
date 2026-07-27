package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmqueCuiJiHistoryDto {

    private String uid;

    private Date operationDate;

    private String type;

    private String handle;

    private String operationResultDesc;

    private String nickName;

    private String contactPersonName;

    private String contactPhoneNum;

    private String fakeNumber;

    private String remark;

    private String phoneRecordSid;

}
