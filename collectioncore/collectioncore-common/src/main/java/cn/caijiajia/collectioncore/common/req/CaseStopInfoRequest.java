package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * CaseStopInfoRequest
 *
 * @author yaosongbing
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaseStopInfoRequest {

    /**
     * 客户号
     */
    @NotBlank(message = "caseNumber不能为空")
    private String caseNumber;

}
