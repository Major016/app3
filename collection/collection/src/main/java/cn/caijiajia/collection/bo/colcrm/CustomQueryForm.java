package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomQueryForm {

    private String customerNo;

    private String identificationNo;

    private String mobile;

    private String uid;
}
