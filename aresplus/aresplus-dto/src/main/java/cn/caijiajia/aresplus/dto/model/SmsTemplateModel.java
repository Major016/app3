package cn.caijiajia.aresplus.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsTemplateModel {

    private String sms_template_name;

    private String sms_template_code;

}
