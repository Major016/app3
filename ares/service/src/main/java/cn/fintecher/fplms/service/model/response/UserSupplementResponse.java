package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSupplementResponse {

    private String bizSerial;

    private String mobile;

    private String matter;

    private String contactRelation;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

}
