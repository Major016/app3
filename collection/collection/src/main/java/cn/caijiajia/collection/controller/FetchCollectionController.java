package cn.caijiajia.collection.controller;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.service.FetchCollectionPushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 拉取催收数据bpm工单
 */
@RestController
public class FetchCollectionController {

    @Autowired
    FetchCollectionPushService fetchCollectionPushService;

    /**
     * 生成催收工单数据下载URL
     * @param downloadId 文件下载ID
     * @param userName 用户名字
     */
    @GetMapping("/fetch/collection/generateUrl")
    public String  generateUrl(@RequestParam("downloadId")String downloadId,@RequestParam("userName")String userName){
        return fetchCollectionPushService.generateUrl(downloadId,userName);
    }
}
