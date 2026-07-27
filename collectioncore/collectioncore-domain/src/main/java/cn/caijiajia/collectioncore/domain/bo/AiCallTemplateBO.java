package cn.caijiajia.collectioncore.domain.bo;


import lombok.Data;

import java.util.Date;

@Data
public class AiCallTemplateBO {
    private Long id;
    private String code;
    private String name;
    private String createdBy;
    private String updatedBy;
    private String delFlag;
    private Date createdAt;
    private Date updatedAt;


}
