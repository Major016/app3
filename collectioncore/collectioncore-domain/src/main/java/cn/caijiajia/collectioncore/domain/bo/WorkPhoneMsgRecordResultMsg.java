package cn.caijiajia.collectioncore.domain.bo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkPhoneMsgRecordResultMsg {

    private String msgId;

    private String externalMsgId;

    private Integer isSend;

    private String errorMsg;
}
