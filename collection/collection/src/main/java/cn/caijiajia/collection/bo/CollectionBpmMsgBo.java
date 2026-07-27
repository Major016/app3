package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * CollectionBpmMsgBo
 * {
 *     "bpmNo":"CJLYDQ-202504000001",
 *     "taskInstId":"0ee19be8-fe4a-461c-bc51-99221741b98c",
 *     "processInstId":"860df2d2-4ebd-4e3d-af38-67706e3306d3",
 *     "queryType":"人工催收记录,人工催收录音",
 *     "applyDate":"2025-04-14"
 *     "applyContent":{
 *         "uid":["uid1","uid2"]
 *     }
 * }
 */
@Data
public class CollectionBpmMsgBo {
    /**
     * bpm单号
     */
    private String bpmNo;
    /**
     * 任务id
     */
    private String taskInstId;

    /**
     * 流程实例ID
     */
    private String processInstId;
    /**
     * 查询类型:人工催收记录|人工催收录音|AI催收录音|AI催收记录|短信
     */
    private String queryType;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date applyDate;

    /**
     * 申请内容
     */
    private UidsBo applyContent;


    /**
     * 用户id
     */
    @Data
    public static class UidsBo {
        /**
         * 用户id
         */
        private List<String> uid;
    }

}
