package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "xunhuan_appeal_log")
public class XunhuanAppealLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String tenant;

    private String checklistId;

    private String appealId;

    private String staffSourceId;

    private String typeApiKey;

    private String appealTopic;

    private String appealDetails;

    private String attachmentUrl;

    private String callbackResult;

    private Date createdAt;

    private Date updatedAt;
}
