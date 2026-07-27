package cn.fintecher.fplms.service.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author wdy
 * @date 2022-09-14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PortraitConfResponse {

    private String featureType;

    private List<Lab> Labs;

    @Data
    @NoArgsConstructor
    public static class Lab{
        /**
         * featureName
         */
        private String featureName;
        /**
         * featureValue
         */
        private String featureValue;
    }

}
