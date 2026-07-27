package cn.caijiajia.collection.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserContactBO {

    private String uid;


    private String name;


    private String mobile;


    private Date updatedAt;


    private Date createdAt;


    private Integer type;


    private String code;
}
