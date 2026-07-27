package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.*;

import java.util.Date;
import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeWechatBo {


    private String phone;

    private Date beginTime;

    private Date endTime;

    private String mergeSource;

    private String accountId;

    private List<MergeWechatDetailBo> weChatDetailBoList;

}
