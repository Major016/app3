package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.*;

import java.util.Date;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeWechatDetailBo {


    private String role;

    private Date sendTime;

    private Integer msgType;

    private String subContentType;

    private Integer isRecalled;

    private String externalId;

    private String content;

}
