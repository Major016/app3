package cn.fintecher.fplms.service.resource;


import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.service.service.UploadFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 跨服务调用
 * @Date 2019/1/17
 */

@Service("fileResource")
public class FileResource {
    @Autowired
    private UploadFileService uploadFileService;
    @Value("${file.dir}")
    private String fileDir;
    @Value("${file.base.url}")
    private String baseUrl;

    public UploadFile getFileById(@RequestParam Long id) {
        UploadFile uploadFile = new UploadFile();
        uploadFile = uploadFileService.findOne(id);
        if (!Objects.isNull(uploadFile)) {
            uploadFile.setUrl(baseUrl + "/" + uploadFile.getId());
        }
        return uploadFile;
    }
}
