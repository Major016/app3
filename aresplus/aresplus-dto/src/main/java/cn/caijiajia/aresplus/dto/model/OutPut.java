package cn.caijiajia.aresplus.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutPut {

    private String refuse_code;

    private String refuse_msg;

    private Boolean is_allow;

    private List<SmsTemplateModel> sms_template;

}
