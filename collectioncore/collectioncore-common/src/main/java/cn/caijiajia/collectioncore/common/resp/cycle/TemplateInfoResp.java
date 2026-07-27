package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemplateInfoResp {
    private String templateCode;
    private String templateName	;
    private String outbondTargetCode;
    private String outbondTargetName;
}
