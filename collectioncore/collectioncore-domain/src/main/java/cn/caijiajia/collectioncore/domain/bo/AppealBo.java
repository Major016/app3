package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppealBo {

    private String tenant;

    private String checklist_id;

    private String staff_source_id;

    private String type_api_key;

    private String appeal_topic;

    private String appeal_details;

    private List<String> attachment_url;

}
