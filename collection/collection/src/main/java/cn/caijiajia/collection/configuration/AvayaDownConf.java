package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @author changyong
 * @date 2018/10/12 | 上午11:19
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AvayaDownConf {

    private Integer threadNum = 20;
    private Integer pageSize = 500;

    private String avayaApi;

    private List<Source> sources;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Source {
        private String id;
        private String api; // egressgateway的网关id
    }

    public String getApi(String sourceId) {
        for (Source s : this.sources) {
            if (s.id.equals(sourceId)) {
                return s.getApi();
            }
        }
        return null;
    }

}
