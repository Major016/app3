package cn.caijiajia.collection.bo.outsourcing;


import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "云电猫-查询委外催记数据请求")
public class YdmColRecordResReq extends OutsourcingPojo {

    private boolean success;

    /**
     * 返回说明
     */
    private String msg;
    private String code;

    private YdmColRecordResReq.DataResp data;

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
        private List<YdmColRecordResReq.DataResp.CollectionCasesResp> collectionCases;

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class CollectionCasesResp {
            private String batchNo;
            private String caseId;
            private String caseStatus;
            private List<YdmColRecordResReq.DataResp.CollectionCasesResp.CollectionContactsResp> collectionContacts;

            @AllArgsConstructor
            @NoArgsConstructor
            @Data
            @Builder
            public static class CollectionContactsResp {
                private String collectionName;
                private String contactId;
                private String contatcStatus;
                private String lastLabel;
                private String msgSendCount;
                private String relationship;
                private String telphone;
                private String telphoneStatus;
                private String voiceSendCount;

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
            OutsourcingCollectionRecords outsourcingCollectionRecords = new OutsourcingCollectionRecords();

            outsourcingCollectionRecords.setCollectionStatus(this.getData().getCollectionCases().get(0).getCollectionContacts().get(0).getTelphoneStatus());

            outsourcingCollectionRecordsList.add(outsourcingCollectionRecords);

        } catch (Exception e) {
        }

        return outsourcingCollectionRecordsList;
    }

}
