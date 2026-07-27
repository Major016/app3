package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.FileMoveReq;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * Created by cy
 */
@Api(tags = "文件服务")
@RestController
public class FileController {

    @Autowired
    private Configs configs;
    @Autowired
    private CollectionCoreService collectionCoreService;



    /**
     * 文件搬运接口
     * @param fileMoveReq
     */
    @PostMapping("/action/file/move")
    public void fileMove(@RequestBody FileMoveReq fileMoveReq,HttpServletResponse response){
        collectionCoreService.downLoadSoundRecord(fileMoveReq,response);
    }

}


