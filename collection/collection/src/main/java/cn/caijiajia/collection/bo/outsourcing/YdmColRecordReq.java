package cn.caijiajia.collection.bo.outsourcing;


import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "云电猫-查询委外催记数据请求")
public class YdmColRecordReq extends OutsourcingPojo {

    private boolean success;

    /**
     * 返回说明
     */
    private String msg;
    private String code;

    private YdmColRecordReq.DataResp data;

    private String uid;
    private String custNo;

    private String batchNo;
    private Long caseId;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class DataResp {
        private String batchNo;
        private String aCaseId;
        private List<YdmColRecordReq.DataResp.CollectionCasesResp> collectionCases;

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class CollectionCasesResp {
            private String batchNo;
            private String caseId;
            private String customerName;
            private List<YdmColRecordReq.DataResp.CollectionCasesResp.CollectionContactsResp> collectionContacts;

            @AllArgsConstructor
            @NoArgsConstructor
            @Data
            @Builder
            public static class CollectionContactsResp {
                private String collectionName;
                private String contactId;
                private String relationship;
                private String telphone;
                private List<YdmColRecordReq.DataResp.CollectionCasesResp.CollectionContactsResp.RobotCollectionRecordsByContactVoResp> robotCollectionRecordsByContactVo;

                @AllArgsConstructor
                @NoArgsConstructor
                @Data
                @Builder
                public static class RobotCollectionRecordsByContactVoResp {
                    private String content;
                    private Date sendTime;
                    private String sendType;
                }
            }

        }

    }

    @Override
    public String getSourceId() {
        return SourceCodeEnum.YDM.name();
    }

    @Override
    public List<OutsourcingCollectionRecords> getOutsourcingCol() {
        List<OutsourcingCollectionRecords> outsourcingCollectionRecordsList = Lists.newArrayList();

        try {

            List<DataResp.CollectionCasesResp.CollectionContactsResp.RobotCollectionRecordsByContactVoResp> robotCollectionRecordsByContactVo = this.getData().getCollectionCases().get(0).getCollectionContacts().get(0).getRobotCollectionRecordsByContactVo();

            for (DataResp.CollectionCasesResp.CollectionContactsResp.RobotCollectionRecordsByContactVoResp robotCollectionRecordsByContactVoResp : robotCollectionRecordsByContactVo) {
                OutsourcingCollectionRecords outsourcingCollectionRecords = new OutsourcingCollectionRecords();

                outsourcingCollectionRecords.setCollectionContent(robotCollectionRecordsByContactVoResp.getContent());
                outsourcingCollectionRecords.setCollectionType(robotCollectionRecordsByContactVoResp.getSendType());
                outsourcingCollectionRecords.setCollectionAt(robotCollectionRecordsByContactVoResp.getSendTime());

                outsourcingCollectionRecords.setBatchNo(this.getData().getBatchNo());
                outsourcingCollectionRecords.setCaseId(this.getData().getACaseId());
                outsourcingCollectionRecords.setSourceId(SourceCodeEnum.YDM.name());
                outsourcingCollectionRecords.setContactsName(this.getData().getCollectionCases().get(0).getCustomerName());
                outsourcingCollectionRecords.setContactsRelationShip(this.getData().getCollectionCases().get(0).getCollectionContacts().get(0).getRelationship());
                outsourcingCollectionRecords.setContactsTelphone(this.getData().getCollectionCases().get(0).getCollectionContacts().get(0).getTelphone());

                outsourcingCollectionRecords.setUid(this.uid);
                outsourcingCollectionRecords.setCustNo(this.custNo);
                outsourcingCollectionRecords.setSelfName(this.getData().getCollectionCases().get(0).getCustomerName());
                outsourcingCollectionRecords.setSelfTelphone(this.getData().getCollectionCases().get(0).getCollectionContacts().get(0).getTelphone());

                outsourcingCollectionRecordsList.add(outsourcingCollectionRecords);
            }

        } catch (Exception e) {
        }

        return outsourcingCollectionRecordsList;
    }

}
