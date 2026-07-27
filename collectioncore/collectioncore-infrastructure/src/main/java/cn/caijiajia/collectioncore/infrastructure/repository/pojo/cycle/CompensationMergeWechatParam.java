package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompensationMergeWechatParam {

    private WechatChatRecordMain wechatChatRecordMain;

    private MergeWechatBo mergeWechatBo;
}
