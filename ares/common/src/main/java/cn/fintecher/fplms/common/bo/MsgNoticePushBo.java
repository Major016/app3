package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * MsgNoticePushBo
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MsgNoticePushBo {

    private Long userId;

    private String caseNumber;

    private String msgName;

    private Long mid;


}
