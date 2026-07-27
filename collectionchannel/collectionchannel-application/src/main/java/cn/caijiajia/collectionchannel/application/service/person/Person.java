package cn.caijiajia.collectionchannel.application.service.person;

import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;

/**
 * 客户信息
 *
 * @author shijianpeng
 */
public interface Person {

    /**
     * 获取个人信息
     *
     * @param personReq 请求
     * @return PersonResp 响应
     */
    PersonResp getPerson(PersonReq personReq);

}
