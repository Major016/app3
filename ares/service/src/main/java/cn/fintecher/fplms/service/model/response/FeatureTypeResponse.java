package cn.fintecher.fplms.service.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-09-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeatureTypeResponse {

    private String featureType;

    private String featureTypeName;
}
