package cn.caijiajia.collectionengine.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 推荐案件心跳
 *
 * @author shijianpeng
 */
@Data
public class RecommendCaseHeartbeatReq implements Serializable {
    private static final long serialVersionUID = -2153725518615902559L;
    @NotNull(message = "collectorId is null")
    private Long collectorId;
    @NotBlank(message = "caseNumber is null")
    private String caseNumber;
}
