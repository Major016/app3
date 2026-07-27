package cn.caijiajia.collectionengine.form.schedule;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class BatchSaveStaffReq {
    private MultipartFile file;
    //private Long queueId;
    private Integer type;
}
