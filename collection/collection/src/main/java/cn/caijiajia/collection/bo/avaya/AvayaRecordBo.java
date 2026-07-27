package cn.caijiajia.collection.bo.avaya;

import cn.caijiajia.awsservice.common.S3Store;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@S3Store(keys = {"callId"})
public class AvayaRecordBo {

    private Long id;


    private String callId;


    private String called;


    private String device;


    private String recordUrl;


    private String s3Url;


    private String status;


    private Date recordTime;


    private Date createdAt;


    private Date updatedAt;


    private String agentId;


    private String antime;


    private String callFlag;


    private String cause;


    private String dir;


    private String duration;


    private String mediaNo;


    private String etime;


    private String stime;


    private String sourceId;


}