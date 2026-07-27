package cn.caijiajia.collection.bo.reminder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealTimeOutsourcedCollectionRecordsBo {

    private String cusNo;

    private String contactName;

    private String collectionType;

    private String collectionResultDesc;

    private String contactMobile;

    private String contactsRelationShip;

    private String sourceName;

    private String label;

    private Date collectionAt;

    private String bizSerial;

    private String memo;

}
