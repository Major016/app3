package cn.caijiajia.collectionchannel.dto.resp.log;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.log.LoginLogVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登陆日志
 *
 * @author shijianpeng
 */
@ApiModel("登陆日志响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginLogPageResp extends PageBaseResp<LoginLogVO> {
    private static final long serialVersionUID = -6524586813820169783L;
}
