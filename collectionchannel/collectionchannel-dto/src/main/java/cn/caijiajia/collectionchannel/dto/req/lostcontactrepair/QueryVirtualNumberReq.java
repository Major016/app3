package cn.caijiajia.collectionchannel.dto.req.lostcontactrepair;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 获取中间号请求 - 调用平安金服API
 *
 * @Author generated
 * @Date 2026/03/09
 * @Desc API 3. 获取中间号接口
 *       请求地址: http://IP:PORT/[projectName]/acquire/VirtualNo
 *       请求方式: POST
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryVirtualNumberReq extends BaseReq {
    private static final long serialVersionUID = 1L;

    /**
     * 用户名 - 来自配置 collection_channel_lost_contact_reparit_config.userName
     */
    private String userName;

    /**
     * 虚拟ID - 来自失联修复虚拟Id表
     */
    @NotBlank(message = "虚拟Id不能为空")
    private String virtualId;

    /**
     * 外显号码 - 来自话务辅助策略返回的showNumber (可选)
     * 如果为空则使用配置的showNumber
     */
    private String showNumber;

    /**
     * 数据签名 - MD5(userName + virtualId + showNumber + paKey)
     * paKey来自配置 collection_channel_lost_contact_reparit_config.paKey
     */
    private String sig;

}

