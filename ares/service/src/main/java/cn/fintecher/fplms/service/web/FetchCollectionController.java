package cn.fintecher.fplms.service.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.fintecher.fplms.service.service.FetchCollectBpmDownloadInfoService;
import javax.servlet.http.HttpServletResponse;

/**
 * 拉取催收数据
 */
@RestController
public class FetchCollectionController {

    @Autowired
    private FetchCollectBpmDownloadInfoService fetchCollectBpmDownloadInfoService;
    /**
     * 下载催收数据
     * @param token token
     * @param response response
     */
    @GetMapping("/fetchCollectionInfo/download")
    public void  collectionInfoDownload(@RequestParam("token")String token,HttpServletResponse response){
        fetchCollectBpmDownloadInfoService.downLoadInfoByToekn(token,response);
    }
}
