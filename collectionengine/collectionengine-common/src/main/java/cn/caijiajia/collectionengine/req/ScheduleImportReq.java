package cn.caijiajia.collectionengine.req;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Data
public class ScheduleImportReq {

    /**
     * 文件
     */
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

    /**
     * 排班月份
     */
    @NotNull(message = "排班月份不能为空")
    String scheduleMonth;

    /**
     * 排班年份
     */
    @NotNull(message = "排班年份不能为空")
    String scheduleYear;

}
