<!-- 驾驶舱预测外呼数据 -->
<template>
  <section>
    <div class="veBoxs">
      <h4
        v-auth-or="[
          '25156001026',
          '25156001027',
          '25156001028',
          '25156001029',
          '31',
        ]"
      >
        预测外呼数据
      </h4>
      <div class="veBox">
        <template v-for="(item, index) in pieList">
          <div
            class="veRings"
            :key="index"
            v-if="adpoint === parseInt(index / 3)"
          >
            <ve-ring
              v-if="item.caseRecordChart.chartExtend.graphic[2]"
              :data="item.caseRecordChart.chartData"
              :extend="item.caseRecordChart.chartExtend"
              :settings="item.caseRecordChart.chartSettings"
            >
            </ve-ring>
            <ve-ring
              v-else
              :data="item.caseRecordChart.chartData"
              :extend="item.caseRecordChart.chartExtend"
              :settings="item.caseRecordChart.chartSettings"
            >
            </ve-ring>
          </div>
        </template>
      </div>
      <div class="adpoint" :style="getStyle">
        <p
          v-for="index in Math.ceil(pieList.length / 3)"
          :key="index"
          :class="adpoint === index - 1 ? 'ad-active' : ''"
          @click="adpoint = index - 1"
        ></p>
      </div>
    </div>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { DashboardService } from "~/services/home/dashboard.service";
import { VeRing } from "v-charts";
import axios from "axios";
import app from "~/config/app.config";
import { StorageService } from "~/utils/storage.service";
import { State } from "vuex-class";

@Layout("workspace")
@Component({
  components: {
    VeRing,
  },
})
export default class DivineCall extends Vue {
  @Dependencies(DashboardService) private dashboardService: DashboardService;
  @State private userData;
  @State private controlResource;

  private pieList: any[] = [];
  private adpoint = 0;

  // 租户切换
  @Watch("userData.selectTenant.tenantName") private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.requestAllChartData();
  }

  private created() {
    this.requestAllChartData();
  }

  private requestAllChartData() {
    Promise.all([
      this.cityAuth("init") ? this.getChartsData({}) : undefined,
      this.cityAuth("wh")
        ? this.getChartsData({ cityIdentity: "武汉市" })
        : undefined,
      this.cityAuth("zz")
        ? this.getChartsData({ cityIdentity: "郑州市" })
        : undefined,
      this.cityAuth("sh")
        ? this.getChartsData({ cityIdentity: "上海市" })
        : undefined,
      this.cityAuth("cq")
        ? this.getChartsData({ cityIdentity: "重庆市" })
        : undefined,
    ]).then((results) => {
      let chartrsData: any[] = [];

      results.forEach((item) => {
        if (Array.isArray(item?.data?.result) && item?.data?.result[0]?.city) {
          const chartsData = this.handleCityChartsData(item?.data?.result);
          chartsData.map((item) => {
            chartrsData.push(item);
          });
        } else if (
          Array.isArray(item?.data?.result) &&
          !item?.data.result[0]?.city
        ) {
          const data = this.handleChartsData(item?.data.result);
          chartrsData = data;
        }
      });
      this.pieList = chartrsData;
    });
  }

  private getChartsData(params) {
    return axios({
      url: `${app.url.server}api/guanData/getPredictCount`,
      method: "GET",
      headers: {
        "X-UserToken": StorageService.getItem(
          "userToken",
          StorageService.session
        ),
      },
      params,
    });
  }

  private cityAuth(city) {
    const code = this.handleAuth(city);
    const hasAuth = this.controlResource.findIndex((x) => x.id === code) > -1;
    return hasAuth;
  }

  private handleAuth(city) {
    switch (city) {
      case "sh":
        return 25156001026;
      case "cq":
        return 25156001027;
      case "zz":
        return 25156001028;
      case "wh":
        return 25156001029;
      case "init":
        return 31;
      default:
        return 0;
    }
  }

  private cityMap(city) {
    switch (city) {
      default:
      case "sh":
        return "上海市";
      case "zz":
        return "郑州市";
      case "cq":
        return "重庆市";
      case "wh":
        return "武汉市";
    }
  }

  private handleChartsData(data) {
    const chartsData = data.map((item) => {
      return {
        caseRecordChart: {
          chartExtend: {
            legend: { show: true, left: "center", bottom: "10" },
            graphic: [
              {
                type: "text",
                left: "center",
                top: "45%",
                style: {
                  text: this.toThousands(item?.total),
                  textAlign: "center",
                  fill: "orange",
                  fontSize: 20,
                },
              },
              {
                type: "text",
                left: "center",
                top: "52%",
                style: {
                  text: item?.ruleName ? item?.ruleName : item?.campaignName,
                  textAlign: "center",
                  fill: "#999999",
                  fontSize: 16,
                },
              },
            ],
            color: ["#5f7bf5", "#cbcdd0"],
          },
          chartData: {
            columns: ["type", "count"],
            rows: [
              {
                type: "已呼名单量",
                count: parseInt(item?.total) - parseInt(item?.surplus),
              },
              { type: "剩余名单量", count: parseInt(item?.surplus) },
            ],
          },
          chartSettings: {
            label: {
              formatter: (params) => {
                return `${this.toThousands(params?.data?.value)}`;
              },
            },
            radius: [60, 100],
          },
        },
      };
    });

    return chartsData;
  }

  private handleCityChartsData(data) {
    const cityChartsData = data[0]?.detail.map((item) => {
      return {
        caseRecordChart: {
          chartExtend: {
            legend: { show: true, left: "center", bottom: "10" },
            graphic: [
              {
                type: "text",
                left: "center",
                top: "45%",
                style: {
                  text: this.toThousands(item.total),
                  textAlign: "center",
                  fill: "orange",
                  fontSize: 20,
                },
              },
              {
                type: "text",
                left: "center",
                top: "52%",
                style: {
                  text: item.campaignName,
                  textAlign: "center",
                  fill: "#999999",
                  fontSize: 16,
                },
              },
              {
                type: "text",
                left: "center",
                top: "58%",
                style: {
                  text: this.cityMap(data[0].city),
                  textAlign: "center",
                  fill: "#999999",
                  fontSize: 12,
                },
              },
            ],
            color: ["#5f7bf5", "#cbcdd0"],
          },
          chartData: {
            columns: ["type", "count"],
            rows: [
              {
                type: "已呼名单量",
                count: parseInt(item.total) - parseInt(item.surplus),
              },
              { type: "剩余名单量", count: parseInt(item.surplus) },
            ],
          },
          chartSettings: {
            label: {
              formatter: (params) => {
                return `${this.toThousands(params.data.value)}`;
              },
            },
            radius: [60, 100],
          },
        },
      };
    });
    return cityChartsData;
  }

  private get getStyle() {
    return {
      width: Math.ceil(this.pieList.length / 3) * 30 + "px",
    };
  }

  private toThousands(num) {
    const result: any = [];
    let counter = 0;
    num = (num || 0).toString().split("");
    for (let i = num.length - 1; i >= 0; i--) {
      counter++;
      result.unshift(num[i]);
      if (!(counter % 3) && i !== 0) {
        result.unshift(",");
      }
    }
    return result.join("");
  }
}
</script>

<style lang="less" scoped>
.adpoint {
  margin: 0 auto;
  text-align: center;
  display: flex;
  p {
    cursor: pointer;
    width: 10px;
    height: 10px;
    background: #9aa8ad;
    display: inline-block;
    margin: 0 10px;
    border-radius: 100px;
    transition: 0.2s all;
  }
  p:hover {
    background: #af8383;
  }
  .ad-active {
    background: #5ba4ba !important;
  }
}
.veBoxs {
  box-shadow: #bbbbbb 1px 1px 1px;
  padding: 5px;

  h4 {
    color: #868080;
    margin: 5px 0 0 10px;
  }

  .veBox {
    .veRings {
      width: 32%;
      display: inline-block;
    }
  }
}
</style>
