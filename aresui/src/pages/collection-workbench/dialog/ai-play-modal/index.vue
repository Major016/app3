<template>
  <div class="ai-play-modal">
    <el-dialog
      title=""
      :visible.sync="aiPlayModalVisible"
      class="ai-play-dialog-wrapper"
      custom-class="ai-play-dialog"
      width="700px"
      v-dialogDragPayment="{ left: 0.3 ,top: 0.16 }"
      :modal="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      data-area-id="625"
      :data-area-attach-value="caseNumber"
      :before-close="onBeforeClose"
      v-loading="loading"
    >
      <el-row class="row-spacing">
        <el-col :span="3" class="row-label">
          <span class="title-blue-bold">拨打目标：</span>
        </el-col>
        <el-col :span="6">
          <span class="content-bold">{{
            scriptListObj && scriptListObj.target
          }}</span>
        </el-col>
        <el-col :span="3" class="row-label">
          <span class="title-blue-bold">沟通身份：</span>
        </el-col>
        <el-col :span="12">
          <span class="content-bold">{{
            scriptListObj && scriptListObj.character
          }}</span>
        </el-col>
      </el-row>
      <div class="dashed-divider"></div>
      <div class="ai-play-dialog-content">
        <!-- 动态思路和话术内容 -->
        <div
          v-for="(item, index) in scriptListObj.pressurePoints"
          :key="index"
          class="script-item"
        >
          <el-row class="row-spacing">
            <el-col :span="3" class="row-label">
              <span class="title-blue-bold">思路{{ index + 1 }}：</span>
            </el-col>
            <el-col :span="20">
              <span class="content-bold">{{ item && item.point }}</span>
            </el-col>
          </el-row>

          <el-row
            v-for="(script, idx) in item.scriptSummary"
            :key="idx"
            class="row-spacing"
          >
            <el-col :span="3" class="row-label">
              <span class="title-blue-bold">话术：</span>
            </el-col>
            <el-col :span="20">
              <span>{{
                expandedItems.includes(index)
                  ? script.allDesc
                  : script.shortDesc
              }}</span>
            </el-col>
          </el-row>

          <el-row
            class="row-spacing"
            v-if="hasEllipsis(item && item.scriptSummary)"
          >
            <el-col :span="10"> &nbsp;</el-col>
            <el-col :span="12">
              <a class="expand-link" @click="toggleExpand(index, item.point)">
                {{
                  expandedItems.includes(index)
                    ? "收起所有话术内容"
                    : "展开所有话术内容"
                }}
                <i
                  :class="
                    expandedItems.includes(index)
                      ? 'el-icon-arrow-up'
                      : 'el-icon-arrow-down'
                  "
                ></i>
              </a>
            </el-col>
          </el-row>
          <el-row v-else></el-row>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { Dependencies } from "~/core/decorator";

@Component({})
export default class AiPlayModal extends Vue {
  @Prop({ type: String, default: "" }) private uid;
  @Prop({ type: String, default: "" }) private caseNumber;
  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;

  private aiPlayModalVisible = false;
  private expandedItems: number[] = []; // 记录展开项的索引
  private scriptListObj: any = {};
  private loading = false; // loading 状态

  @Watch("aiPlayModalVisible", { immediate: true })
  private aiPlayModalVisibleChange(val) {
    if (val) {
      this.getList();
    } else {
      // 关闭弹窗时清空所有状态
      this.expandedItems = [];
      this.scriptListObj = {};
      this.loading = false; // 重置 loading
    }
  }

  // 监听 uid 变化，切换案件时重新获取数据
  @Watch("uid")
  private uidChange(newVal, oldVal) {
    if (newVal && newVal !== oldVal && this.aiPlayModalVisible) {
      this.getList();
    }
  }

  private getList() {
    this.loading = true; // 开始加载
    // 清空展开状态，准备加载新数据
    this.expandedItems = [];
    this.caseInfoSpaceService.queryAiPlayList({ uid: this.uid }).subscribe(
      (data) => {
        this.loading = false; // 加载完成
        if (data && typeof data === "object") {
          const pressurePoints = data?.pressurePoints?.map((item) => {
            const scriptSummary = item?.scriptSummary?.map((item) => {
              return { shortDesc: item, allDesc: "" };
            });
            return { ...item, scriptSummary };
          });
          this.scriptListObj = { ...data, pressurePoints };
        }
      },
      (error) => {
        this.loading = false; // 出错时也要关闭 loading
      }
    );
  }

  private getDetail(point, index) {
    this.caseInfoSpaceService
      .queryAiPlayDetail({
        uid: this.uid,
        serialId: this.scriptListObj?.serialId,
        point,
      })
      .subscribe((data) => {
        if (typeof data === "number") return;
        // 检查 scripts 是否不存在或为空数组
        if (!data?.scripts || data?.scripts?.length === 0) {
          // 如果无的话，重新更新list
          this.$message.info("剧本已更新，自动刷新剧本内容中...");
          this.getList();
        } else if (data && typeof data === "object") {
          // 根据 data.point 找到对应的 pressurePoints 项并替换 scripts
          const pressurePoints = this.scriptListObj?.pressurePoints?.map(
            (item) => {
              if (item?.point === data?.point) {
                // 找到对应的项，更新 scriptSummary，保留原来的 shortDesc，只更新 allDesc
                const scriptSummary =
                  item?.scriptSummary?.map((summaryItem, idx) => {
                    return {
                      shortDesc: summaryItem?.shortDesc,
                      allDesc: data?.scripts?.[idx] || summaryItem?.shortDesc,
                    };
                  }) || item.scriptSummary;
                return { ...item, scriptSummary };
              }
              return item;
            }
          );

          // 更新 scriptListObj
          this.scriptListObj = { ...this.scriptListObj, pressurePoints };

          // 切换展开状态
          const indexOf = this.expandedItems?.indexOf(index);
          if (indexOf === -1) {
            this.expandedItems?.push(index);
          } else {
            this.expandedItems?.splice(indexOf, 1);
          }
        }
      });
  }

  // 切换展开/收起状态
  private toggleExpand(index: number, point) {
    const indexOf = this.expandedItems?.indexOf(index);
    // 如果是收起状态，则调用接口展开
    if (indexOf === -1) {
      this.getDetail(point, index);
    } else {
      // 如果是展开状态，则直接收起，不调用接口
      this.expandedItems?.splice(indexOf, 1);
    }
  }

  // 检查scriptSummary数组中是否有包含"..."的字符串
  private hasEllipsis(scriptSummary: string[]): boolean {
    if (!scriptSummary || !Array.isArray(scriptSummary)) {
      return false;
    }
    return scriptSummary?.some(
      (script: any) => script && script?.shortDesc?.includes("...")
    );
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 625,
      xBtnId: 626,
      xAreaAttachValue: this.caseNumber,
    });
  }
}
</script>


<style lang="less">
.ai-play-dialog-wrapper {
  pointer-events: none;
}
.ai-play-dialog {
  pointer-events: auto; // 让整个弹窗内容都可以点击

  .el-dialog {
    pointer-events: auto;
  }
  .el-dialog__header {
    padding: 10px 20px;
    cursor: pointer;
  }
  .el-dialog__body {
    padding: 0 20px 20px 20px;
  }
  .el-dialog__headerbtn {
    width: 20px;
    height: 20px;
    border: 1px solid #909399;
    border-radius: 50%;
    right: 15px;
    top: 15px;
  }

  // 确保内部元素可以点击
  a,
  button,
  input,
  .expand-link {
    pointer-events: auto;
    cursor: pointer;
  }
}
.ai-play-dialog-content {
  max-height: 500px;
  overflow-y: auto;
}
.ai-play-content {
  padding-right: 30px;
  max-height: 520px;
  overflow-y: scroll;
}

.title-blue-bold {
  color: #409eff;
  font-weight: bold;
  font-size: 14px;
  white-space: nowrap;
}

.content-bold {
  font-weight: bold;
  font-size: 14px;
  color: #000000;
}
.row-label {
  text-align: right;
}

.expand-link {
  color: #409eff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  font-weight: bold;
  font-size: 12px;

  i {
    margin-left: 4px;
    font-size: 12px;
  }
}

.row-spacing {
  margin: 10px 0;
}

.dashed-divider {
  border-top: 1px dashed #ccc;
  margin: 10px 0;
}
</style>
