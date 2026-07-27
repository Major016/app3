package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author admin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActionTemplateResp {

    /**
     * code
     */
    private String code="200";
    /**
     * msg
     */
    private String msg="ok";


    private List<Data> data;

    @Builder
    @lombok.Data
    public static class Data {
        private String key;
        private String name;
    }
}
