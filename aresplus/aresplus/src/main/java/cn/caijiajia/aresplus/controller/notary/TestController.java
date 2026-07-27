package cn.caijiajia.aresplus.controller.notary;

import cn.caijiajia.aresplus.application.repository.stopcollection.StopCollectionRepository;
import cn.caijiajia.aresplus.application.service.notary.NotaryApiService;
import cn.caijiajia.aresplus.application.service.notary.NotaryGwService;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.dto.req.notary.NotaryCreateReq;
import cn.caijiajia.aresplus.dto.req.notary.NotaryExecuteReq;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryFileUrlResponse;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNotaryStopCall;
import cn.hutool.core.date.DateUtil;
import io.swagger.annotations.Api;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Date;

/**
 * @author admin
 */
@RestController
@RequestMapping("/api")
@Api(value = "公证-申请")
public class TestController {

    @Autowired
    private NotaryGwService notaryService;
    @Autowired
    private StopCollectionRepository stopCollectionRepository;
    @PostMapping("/test")
    public void testFile(@RequestParam("file") MultipartFile file) throws IOException {
        File tempFile = new File(file.getOriginalFilename());
        FileUtils.copyInputStreamToFile(file.getInputStream(), tempFile);

        NotaryFileUrlResponse notaryFileUrlResponse = notaryService.queryFileUrl(tempFile);
        byte[] bytes = NotaryApiService.encryptMD5(FileUtils.readFileToByteArray(new File(notaryFileUrlResponse.getZipPath())));
        String contentMd5 = Base64.getEncoder().encodeToString(bytes);
        NotaryModel notaryModel = notaryService.uploadFile(notaryFileUrlResponse.getUploadUrl(), contentMd5, notaryFileUrlResponse.getZipPath());
    }

    @PostMapping("/test1")
    public void testFile(@RequestBody NotaryCreateReq req){
       notaryService.notaryCreate(req);
    }

    @PostMapping("/test2")
    public void testFile(@RequestParam String busId){
        notaryService.notarySms(busId);
    }

    @PostMapping("/test3")
    public void testFile(@RequestBody NotaryExecuteReq req){
        notaryService.notaryExecute(req);
    }

    @PostMapping("/stop")
    public void testStop(){

        stopCollectionRepository.stopCollection("赋强公证","01120221129192", DateUtil.offsetDay(new Date(),5).toJdkDate(),1156L);
    }
}
