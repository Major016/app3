package cn.caijiajia.aibotengine.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


/**
 * CustomerSystem Reponse BO
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomersystemReponseBO {
    private String returnCode;

    private String returnMessage;

    private Map<String, Object> returnContent;

}
