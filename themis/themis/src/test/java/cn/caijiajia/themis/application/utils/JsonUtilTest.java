package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.law.LawCaseInfoBO;
import cn.caijiajia.themis.domain.law.LawEvidenceInfoBO;
import cn.caijiajia.themis.domain.law.LawRepayInfoBO;
import org.junit.jupiter.api.Test;

class JsonUtilTest {

    @Test
    void writeValueAsString() {
        String json = "{\"companyCode\":\"wbcs_zgs_qdhanzi\",\"repDte\":\"2022-08-16 09:16:00\",\"dat\":\"2022-08-16 09:16:00.123\"}";
        LawRepayInfoBO lawRepayInfoBO = JsonUtil.readValue(json, LawRepayInfoBO.class);
        System.out.println(JsonUtil.writeValueAsString(lawRepayInfoBO));
        LawEvidenceInfoBO lawEvidenceInfoBO = JsonUtil.readValue(json, LawEvidenceInfoBO.class);
        System.out.println(JsonUtil.writeValueAsString(lawEvidenceInfoBO));
    }

    @Test
    void readValue() {
        String json = "{\"bnkNam\":\"华通银行\",\"sexTyp\":\"男\",\"lftRepPrc\":\"7115.47\",\"regMob\":\"13138670543\",\"cusNam\":\"张宏涛\",\"stgNum\":\"12\",\"uid\":\"0ccd5183-f215-4365-bda2-e054eb71e9c5\",\"fstItsDte\":\"2022-04-14 00:00:00\",\"idtAdr\":\"哈尔滨市通里区榆树乡三茹村三姓屯169号\",\"lftRepLatFee\":\"0\",\"dpBatchNo\":\"20230911001\",\"fndOrdNo\":\"P5452022041419402201828766998264\",\"companyCode\":\"wbcs_zgs_saikun\",\"lstRepTim\":\"2022-07-14 18:23:44\",\"yerFeeRat\":\"0.3599\",\"orderNo\":\"AS202204141126507\",\"ovdDay\":\"352\",\"idtNo\":\"230102197609185635\",\"subMai\":\"ZHONGHEXIN\",\"payOffCnt\":\"3\",\"prcAmt\":\"9400\",\"actAmt\":\"7339.66\",\"lftRepIts\":\"630.9\"}";
        LawCaseInfoBO lawCaseInfoBO = JsonUtil.readValue(json, LawCaseInfoBO.class);
        System.out.println(JsonUtil.writeValueAsString(lawCaseInfoBO));
    }

    @Test
    void convertValue() {
    }

}