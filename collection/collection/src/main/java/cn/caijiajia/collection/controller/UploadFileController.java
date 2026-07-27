package cn.caijiajia.collection.controller;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.redis.client.RedisClient;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Objects;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/28 19:24
 */
@RestController
@RequestMapping("/api/uploadFileController")
public class UploadFileController {

    @Value("${workphone.callrecords.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssService ossService;

    @Resource(name = "amqueHistory")
    private RedisClient redisClient;
    @ApiOperation(value = "工作手机导入模板文件上传", notes = "工作手机导入模板文件上传")
    @PostMapping("/uploadFileOss")
    public ResponseEntity uploadFileOss(@RequestParam("file") MultipartFile file) {
        File ossFile = new File(file.getOriginalFilename());
        try {
            FileUtils.copyInputStreamToFile(file.getInputStream(), ossFile);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(null);
        }
        Boolean isSuccess = ossService.uploadFile(bucketName, "/workphone/",ossFile);//文件上传
        if(isSuccess){
            return ResponseEntity.ok().body(null);
        }else {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @ApiOperation(value = "工作手机导入模板文件下载", notes = "工作手机导入模板文件下载")
    @GetMapping("/downloadFileOss/{fileName}")
    public ResponseEntity downloadFileOss(@PathVariable String fileName, HttpServletResponse response) {
        InputStream inputStream = ossService.downloadFile(bucketName, "/workphone/" +fileName);//文件下载
        OutputStream out = null;
        try {
            out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(fileName, "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(null);
        }finally {
            if(Objects.nonNull(inputStream)){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * 根据token获取下载文件id
     * @param token
     * @return
     */
    @GetMapping("/getDownloadIdByToken")
    public String getDownloadIdByToken(@RequestParam("token") String token){
        String key = redisClient.getRedisOps().opsForValue().get(token);
        if(StringUtils.isNotBlank(key)){
            redisClient.getRedisOps().delete(token);
        }
        return key;
    }


}
