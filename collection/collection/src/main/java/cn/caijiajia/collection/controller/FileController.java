package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.req.FileMoveReq;
import cn.caijiajia.collection.common.resp.FileMoveResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.service.FileService;
import cn.caijiajia.collection.service.sftp.SftpService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;

/**
 * Created by cy
 */
@Api("文件处理接口")
@RestController
public class FileController {

    @Autowired
    SftpService sftpService;
    @Autowired
    private Configs configs;

    @Autowired
    private FileService fileService;

    @RequestMapping(value = "/sftp/str", method = RequestMethod.POST)
    @ApiOperation(value = "上传文件到sftp", notes = "上传文件到sftp", httpMethod = "POST")
    public void sftpFileStr(String sftpId, String fileStr, String filePath, String filename) throws UnsupportedEncodingException {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get(sftpId);
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceParamConf.getSftpIp())
                .port(outSourceParamConf.getSftpPort())
                .username(outSourceParamConf.getSftpUser())
                .password(outSourceParamConf.getSftpPwd())
                .build();
        sftpService.uploadForIsByMk(sftpServer, new ByteArrayInputStream(fileStr.getBytes("UTF-8")), filePath, filename);
    }

    @RequestMapping(value = "/sftp/byte", method = RequestMethod.POST)
    @ApiOperation(value = "上传文件到sftp", notes = "上传文件到sftp", httpMethod = "POST")
    public void sftpFileByte(String sftpId, byte[] fileByte, String filePath, String filename) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get(sftpId);
        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceParamConf.getSftpIp())
                .port(outSourceParamConf.getSftpPort())
                .username(outSourceParamConf.getSftpUser())
                .password(outSourceParamConf.getSftpPwd())
                .build();
        sftpService.uploadForIsByMk(sftpServer, new ByteArrayInputStream(fileByte), filePath, filename);
    }


    /**
     * 文件搬运接口
     * @param fileMoveReq
     */
    @PostMapping("/action/file/move")
    public FileMoveResp fileMove(@RequestBody FileMoveReq fileMoveReq){
       return fileService.move(fileMoveReq);
    }

}


