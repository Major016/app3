package cn.caijiajia.collection.datahub.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_user_land_information")
public class CollectionFUserLandInformation {

    private String uid;

    @Column(name = "lbs_adr_1m")
    private String lbsAdr1m;

    @Column(name = "cnt_lad_1m")
    private Integer cntLad1m;

    private String dat;

    private String botAppLbs;

    private Date fstTim;

    private Date endTim;

    private Integer cntLbs;

    private String isLndPge;

    private String isRepPge;

    private Date rcdTim;

}