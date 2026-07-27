package cn.caijiajia.collection.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "api_log")
public class ApiLog {

    private Long id;

    private String api;

    private String httpParam;

    private String requester;

    private String uid;

    private String clazz;

    private String method;

    private String argsContent;

    private String resContent;

    private String featurehubResContent;

    private String contrastRes;

    private Date createdAt;

    private Date updatedAt;

}