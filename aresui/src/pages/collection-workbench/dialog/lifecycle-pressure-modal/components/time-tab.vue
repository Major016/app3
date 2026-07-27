<template>
  <div class="time-tab" v-loading="timeLoading">
    <el-empty v-show="timeList.length === 0" description="暂无数据" />
    <el-collapse v-model="timeActiveNames" @change="handleChange">
      <el-timeline class="warp-line">
        <el-timeline-item
          v-for="(item, index) in timeList"
          :key="index"
          placement="top"
          :timestamp="item.month"
        >
          <el-collapse-item
            :name="item.month"
            :class="`collapse-card-default tag-card`"
          >
            <template slot="title">
              <h3>汇总</h3>
              <el-tooltip placement="top" effect="dark">
                <div slot="content">
                  <template v-for="(v, i) in item.month_summary">
                    {{
                      v.pressing_key +
                      "-" +
                      v.pressing_count +
                      `${i === item.month_summary.length - 1 ? "次" : "次，"} `
                    }}
                  </template>
                </div>
                <div class="title-text" @mouseover="onMouseOver(index)">
                  <span ref="textRef">
                    <template v-for="(v, i) in item.month_summary">
                      {{
                        v.pressing_key +
                        "-" +
                        v.pressing_count +
                        `${i === item.month_summary.length - 1 ? "次" : "次，"}`
                      }}
                    </template>
                  </span>
                </div>
              </el-tooltip>
            </template>
            <el-timeline class="item-timeline">
              <el-empty
                v-show="!item.list || item.list.length === 0"
                description="暂无数据"
              />

              <el-timeline-item
                v-for="(val, idx) in item.list"
                :key="idx"
                :timestamp="val.day"
              >
                <el-tooltip placement="top" effect="dark">
                  <div slot="content">
                    <template v-for="(v, i) in val.day_summary">
                      {{ v.pressing_key }}
                      (<template v-for="(v1, i1) in v.pressing_key_detail">
                        {{
                          `${v1.pressing_tool}-${v1.pressing_tool_count}${
                            i1 === v.pressing_key_detail.length - 1
                              ? "次"
                              : "次、"
                          }`
                        }}
                      </template>
                      ){{ i === val.day_summary.length - 1 ? "" : "，" }}
                    </template>
                  </div>
                  <div class="pressing_tool-text">
                    <span
                      class="pressing_tool-child-text"
                      @mouseover="onChildMouseOver($event)"
                      ref="pressingToolRef"
                    >
                      <template v-for="(v, i) in val.day_summary">
                        {{ v.pressing_key }}
                        (<template v-for="(v1, i1) in v.pressing_key_detail">
                          {{
                            `${v1.pressing_tool}-${v1.pressing_tool_count}${
                              i1 === v.pressing_key_detail.length - 1
                                ? "次"
                                : "次、"
                            }`
                          }}
                        </template>
                        ){{ i === val.day_summary.length - 1 ? "" : "，" }}
                      </template>
                    </span>
                  </div>
                </el-tooltip>
              </el-timeline-item>
            </el-timeline>
          </el-collapse-item>
        </el-timeline-item>
      </el-timeline>
    </el-collapse>
  </div>
</template>
    
<script lang="ts">
import { Vue, Component, Ref, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { LifecyclePressureModalService } from "~/services/collection-workbench/lifecycle-pressure-modal.service";

interface ItemMonthSummary {
  pressing_key: string;
  pressing_count: number;
}

interface ItemTime {
  [x: string]: any;
  month: string;
  month_summary: ItemMonthSummary[];
}

@Component
export default class TimeTab extends Vue {
  @Dependencies(LifecyclePressureModalService)
  private lifecyclePressureModalService: LifecyclePressureModalService;

  @Prop({ type: String, default: "" }) private uid;

  @Ref("textRef") private textRef: any;
  @Ref("pressingToolRef") private pressingToolRef: any;

  private timeLoading = false;

  private timeActiveNames = [];

  private isShowTooltip = true;

  private isShowChildTooltip = true;

  private timeList: ItemTime[] = [];

  private requestList() {
    this.timeLoading = true;
    this.lifecyclePressureModalService
      .pressingKeyByMonth({
        uid: this.uid,
        type: "TIME_FIRST",
      })
      .subscribe((res) => {
        this.timeLoading = false;
        if (Array.isArray(res.data)) {
          this.timeList = res.data;
        }
      });
  }

  private created() {
    this.requestList();
  }

  private handleChange(val) {
    let curObj: any = {};
    let monthArr = [];

    for (const v of val) {
      curObj = this.timeList.find((item) => item.month === v);
      monthArr = curObj.month.split("-");
    }

    if (monthArr.length === 2 && !curObj.list) {
      this.lifecyclePressureModalService
        .pressingKeyByDay({
          uid: this.uid,
          type: "TIME_FIRST",
          session_year: monthArr[0],
          session_month: monthArr[1],
          pressing_tool: " ",
        })
        .subscribe((res) => {
          if (!curObj.list) this.$set(curObj, "list", res.data);
        });
    }
  }

  private onMouseOver(index) {
    const contentWidth = this.textRef[index].offsetWidth;
    const parentWidth = this.textRef[index].parentElement.offsetWidth;
    this.isShowTooltip = contentWidth <= parentWidth;
  }

  private onChildMouseOver(el) {
    const element = el.target;
    const contentWidth = element.offsetWidth;
    const parentWidth = element.parentElement.offsetWidth;
    this.isShowChildTooltip = contentWidth <= parentWidth;
  }
}
</script>
      
<style lang="less">
.time-tab {
  .el-collapse {
    border-top: none;
    border-bottom: none;
  }

  .el-collapse-item__wrap {
    border-bottom: none;
  }

  .el-collapse-item__header {
    border-bottom: none;
    color: #303133;
  }

  .tag-card {
    border-radius: 5px;
    overflow: hidden;
    h3 {
      margin-left: 10px;
    }
    .title-text {
      margin-left: 30px;
      width: 75%;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
      > span {
        color: #303133;
      }
    }
    .pressing_tool-text {
      width: 75%;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
    }
    .pressing_tool-child-text {
      font-size: 13px;
    }
  }

  .collapse-card-default {
    box-shadow: 0 2px 12px 0 #409eff;
    h3 {
      color: #409eff;
    }
  }

  .el-timeline {
    .el-timeline-item:last-child {
      .el-timeline-item__tail {
        display: block;
      }
    }
  }

  .warp-line.el-timeline {
    margin-top: 20px;
    .el-timeline-item:last-child {
      > .el-timeline-item__tail {
        display: none;
      }
    }
    .el-timeline-item__timestamp.is-top {
      color: #02a7f0;
      font-weight: 600;
    }
  }

  .item-timeline.el-timeline {
    max-height: 300px;
    overflow-y: scroll;
    .el-timeline-item {
      .el-timeline-item__tail {
        border-color: #ccc;
      }
      .el-timeline-item__node {
        background-color: #ccc;
      }
    }
    .el-timeline-item:last-child {
      > .el-timeline-item__tail {
        display: none;
      }
    }
  }

  .el-timeline-item__tail {
    border-color: #02a7f0;
  }

  .el-timeline-item__node {
    background-color: #02a7f0;
  }

  .inlayer-line {
    .el-timeline-item__tail {
      border-color: #e4e7ed;
    }

    .el-timeline-item__node {
      background-color: #e4e7ed;
    }
  }
}
</style>
    