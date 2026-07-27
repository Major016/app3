package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author andone1024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallMobileInfoBo {

    private String mobile;

    private String userRelation;

    private String serviceId;

}
