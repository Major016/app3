package cn.caijiajia.collection.domain;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OutsourcingCollectionRecords {

    private Integer id;

    private String sender;

    private String collectionType;

    private String collectionStatus;

    private String collectionContent;

    private String collectionRecordingUrl;

    private Date collectionAt;

    private String tag;

    private String sessionId;

    private Date promisePayTime;

    private String contactsStatus;

    private String batchNo;

    private String caseId;

    private String custNo;

    private String selfName;

    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String selfTelphone;

    private String contactsRelationShip;

    private String sourceId;

    private String sourceName;

    private Date createdAt;

    private Date updatedAt;

    private String contactsName;

    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String contactsTelphone;

    private String operName;

    private String callTime;

    private String uid;

    private String recordAdr;

    private String memo;

}