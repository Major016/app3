package cn.caijiajia.collection.service.foticUpload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.domain.FoticUploadOrder;
import cn.caijiajia.collection.domain.FoticUploadOrderExample;
import cn.caijiajia.collection.mapper.FoticUploadOrderMapper;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.csvreader.CsvWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

@Component
public class FoticUploadService {

    private static final String ORG = "数禾_";
    private static final int MAX_NUM = 500000000;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private FoticUploadOrderMapper foticUploadOrderMapper;

    @Value("${aws.s3.bucketName.creditdataInc}")
    private String bucketName;

    public void upload(List<String> contentList, String fileName) {
        FileOutputStream fileOutputStream=null;
        try {
            int batchNo = 1;
            String name = ORG + fileName + "_" + String.format("%03d", batchNo) + ".csv";
            File file = new File(name);
            fileOutputStream = new FileOutputStream(file);
            CsvWriter csvWriter = new CsvWriter(fileOutputStream, ',', Charset.forName("GBK"));
            for (String content : contentList) {
                if (file.length() > MAX_NUM) {
                    s3Service.uploadFile(bucketName, "fotic", file);
                    delFile(file);
                    batchNo++;
                    name = ORG + fileName + "_" + String.format("%03d", batchNo) + ".csv";
                    file = new File(name);
                    csvWriter = new CsvWriter(fileOutputStream, ',', Charset.forName("GBK"));
                }
                csvWriter.writeRecord(content.split(","));
                csvWriter.flush();
            }
            s3Service.uploadFile(bucketName, "fotic", file);
            delFile(file);
            csvWriter.close();
        } catch (Exception e) {
            throw new CjjServerException(e);
        }finally {
            try {
                fileOutputStream.close();
            } catch (IOException e) {
            }
        }
    }

    @SuppressWarnings("all")
    private void delFile(File file) {
        while (file.exists()) {
            file.delete();
        }
    }

    public List<FoticUploadOrder> getUploadOrderList(Integer batchNo) {
        FoticUploadOrderExample example = new FoticUploadOrderExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        return foticUploadOrderMapper.selectByExample(example);
    }

}
