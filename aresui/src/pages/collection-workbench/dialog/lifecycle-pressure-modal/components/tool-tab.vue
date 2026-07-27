<template>
  <div class="tool-tab" v-loading="toolLoading">
    <el-empty v-show="toolList.length === 0" description="暂无数据" />
    <el-collapse v-model="toolActiveNames">
      <el-timeline class="warp-line">
        <el-timeline-item
          v-for="(item, index) in toolList"
          :key="index"
          placement="top"
          :timestamp="item.month"
        >
          <el-collapse-item
            :name="index"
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
                      `${i === item.month_summary.length - 1 ? "次" : "次，"}`
                    }}
                  </template>
                </div>
                <div class="title-text">
                  <span @mouseover="onMouseOver($event)">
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
            <el-empty
              v-show="!item.tool_summary || item.tool_summary.length === 0"
              description="暂无数据"
            />
            <el-collapse
              class="child-tool-wrap"
              v-for="(childItem, childIndex) in item.tool_summary"
              @change="handleChildChange(item.month, childItem.pressing_tool)"
              :key="childIndex"
            >
              <el-collapse-item
                :name="childItem.pressing_tool"
                :class="`child-tool-card-${mapType(
                  childItem.pressing_tool
                )} tag-card`"
              >
                <template slot="title">
                  <h4>{{ childItem.pressing_tool }}</h4>
                  <el-tooltip placement="top" effect="dark">
                    <div slot="content">
                      <template v-for="(v, i) in childItem.pressing_key_detail">
                        {{
                          v.pressing_key +
                          "-" +
                          v.pressing_count +
                          `${
                            i === childItem.pressing_key_detail.length - 1
                              ? "次"
                              : "次，"
                          }`
                        }}
                      </template>
                    </div>
                    <div class="title-text">
                      <span @mouseover="onToolMouseOver($event)">
                        <template
                          v-for="(v, i) in childItem.pressing_key_detail"
                        >
                          {{
                            v.pressing_key +
                            "-" +
                            v.pressing_count +
                            `${
                              i === childItem.pressing_key_detail.length - 1
                                ? "次"
                                : "次，"
                            }`
                          }}
                        </template>
                      </span>
                    </div>
                  </el-tooltip>
                </template>
                <el-empty
                  v-show="!childItem.list || childItem.list.length === 0"
                  description="暂无数据"
                />
                <el-timeline class="item-timeline">
                  <el-timeline-item
                    v-for="(val, idx) in childItem.list"
                    :key="idx"
                    :timestamp="val.day"
                  >
                    <el-tooltip placement="top" effect="dark">
                      <div slot="content">
                        <template v-for="(v, i) in val.day_summary">
                          {{
                            v.pressing_key +
                            "-" +
                            v.pressing_count +
                            `${
                              i === val.day_summary.length - 1 ? "次" : "次，"
                            }`
                          }}
                        </template>
                      </div>
                      <div class="pressing_tool-text">
                        <span
                          class="pressing_tool-child-text"
                          @mouseover="onChildMouseOver($event)"
                        >
                          <template v-for="(v, i) in val.day_summary">
                            {{
                              v.pressing_key +
                              "-" +
                              v.pressing_count +
                              `${
                                i === val.day_summary.length - 1 ? "次" : "次，"
                              }`
                            }}
                          </template>
                        </span>
                      </div>
                    </el-tooltip>
                  </el-timeline-item>
                </el-timeline>
              </el-collapse-item>
            </el-collapse>
          </el-collapse-item>
        </el-timeline-item>
      </el-timeline>
    </el-collapse>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { LifecyclePressureModalService } from "~/services/collection-workbench/lifecycle-pressure-modal.service";

interface ItemMonthSummary {
  pressing_key: string;
  pressing_count: number;
}

interface KeyDetail {
  pressing_key: string;
  pressing_count: number;
}

interface ItemToolSummary {
  pressing_tool: string;
  pressing_key_detail: KeyDetail[];
}

interface ItemTool {
  month: string;
  month_summary: ItemMonthSummary[];
  tool_summary: ItemToolSummary[];
}

@Component
export default class ToolTab extends Vue {
  @Dependencies(LifecyclePressureModalService)
  private lifecyclePressureModalService: LifecyclePressureModalService;

  @Prop({ type: String, default: "" }) private uid;

  private isShowTooltip = true;

  private isShowItemTooltip = true;

  private isShowChildTooltip = true;

  private toolActiveNames = [];

  private toolLoading = false;

  private toolList: ItemTool[] = [];

  private mapType(type) {
    switch (type) {
      case "人工电话":
        return "manual_tel";
      case "AI":
        return "AI";
      case "短信":
        return "note";
      case "微信":
        return "WeChat";
      default:
        return "default";
    }
  }

  private requestList() {
    this.toolLoading = true;
    this.lifecyclePressureModalService
      .pressingKeyByMonth({
        uid: this.uid,
        type: "TOOL_FIRST",
      })
      .subscribe((res) => {
        this.toolLoading = false;
        if (Array.isArray(res.data)) {
          this.toolList = res.data;
        }
      });
  }

  private created() {
    this.requestList();
  }

  private handleChildChange(month, pressingTool) {
    const curMonth = month.split("-");
    const curMonthObj = this.toolList.find((item) => item.month === month);
    const chlist: any = curMonthObj?.tool_summary.find(
      (item) => item.pressing_tool === pressingTool
    );

    if (curMonth.length === 2 && !chlist.list) {
      this.lifecyclePressureModalService
        .pressingKeyByDay({
          uid: this.uid,
          type: "TOOL_FIRST",
          session_year: curMonth[0],
          session_month: curMonth[1],
          pressing_tool: pressingTool,
        })
        .subscribe((res) => {
          if (!chlist.list) this.$set(chlist, "list", res.data);
        });
    }
  }

  private onMouseOver(el) {
    const element = el.target;
    const contentWidth = element.offsetWidth;
    const parentWidth = element.parentElement.offsetWidth;
    this.isShowTooltip = contentWidth <= parentWidth;
  }

  private onToolMouseOver(el) {
    const element = el.target;
    const contentWidth = element.offsetWidth;
    const parentWidth = element.parentElement.offsetWidth;
    this.isShowItemTooltip = contentWidth <= parentWidth;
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
.tool-tab {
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

  .el-collapse-item__content {
    max-height: 330px;
    overflow-y: scroll;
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

  .child-tool-wrap {
    margin: 0 30px;
    .el-collapse-item {
      margin: 20px 0;
    }
    h4 {
      margin-left: 10px;
      width: 52px;
    }

    .child-tool-card-note {
      box-shadow: 0 2px 12px 0 #d7bcf6;
      h4 {
        color: #d7bcf6;
      }
    }

    .child-tool-card-manual_tel {
      box-shadow: 0 2px 12px 0 #f56c6c;
      h4 {
        color: #f56c6c;
      }
    }

    .child-tool-card-AI {
      box-shadow: 0 2px 12px 0 #e6a23c;
      h4 {
        color: #e6a23c;
      }
    }

    .child-tool-card-WeChat {
      box-shadow: 0 2px 12px 0 #67c23a;
      h4 {
        color: #67c23a;
      }
    }

    .child-tool-card-default {
      box-shadow: 0 2px 12px 0 #409eff;
      h4 {
        color: #409eff;
      }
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
