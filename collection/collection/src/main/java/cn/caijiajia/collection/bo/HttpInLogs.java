package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.util.Date;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HttpInLogs {

    @Id
    private Long id;

    private String api;

    private String clazz;

    private String method;

    private String argsContent;

    private String resContent;

    private Date createdAt;

    private Date updatedAt;

}