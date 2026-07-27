package cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp;

import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.vo.LoginLogInfoVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登陆日志
 *
 * @author shijianpeng
 */
@Data
public class LoginLogInfoResp implements Serializable {
    private static final long serialVersionUID = 2707870854164089368L;
    /**
     * 总数
     */
    private Long total;
    /**
     * 数据
     */
    private List<LoginLogInfoVO> data;
}
