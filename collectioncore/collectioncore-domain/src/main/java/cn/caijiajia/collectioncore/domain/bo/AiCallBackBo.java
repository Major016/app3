package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/10/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallBackBo {

    private String uid;

    private String callCode;

    private Date callTime;

}
