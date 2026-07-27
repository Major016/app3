<!-- 排班日期分布表 -->
<template>
  <div class="workforce-date">
    <div class="workforce-date-header">
      <div @click="changeDate(index)" :class="['days', { 'days-bgc': item.week === '六' || item.week === '日', 'highlight-date': selectDateIndex === index }]" v-for="(item, index) in calendarInfo" :key="index">
        <span>{{item.week}}</span>
        <span class="date-day" style="font-weight: bold;">{{item.day}}</span>
        <span>{{item.lunar}}</span>
      </div>
    </div>
    <div class="workforce-date-content">
      <div v-for="(item, index) in row" :key="index" class="date-row">
        <div @dblclick="dblclickCell(curDate, item)" v-for="(curDate, curDateIdx) in calendarInfo" :key="curDateIdx" class="data-col">
          <!-- 无设置 -->
          <div class="date-status" v-if="getIsShowNone(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-f', { 'has-border-left': getHasBorderRight(item, index, curDate, curDateIdx),
              'bg-lineheight': getHasLineHeightCls(item, selectionList) }]"></span>
          </div>

          <!-- 排班参与分案 -->
          <div class="date-status" v-else-if="getIsShowBF(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-g', { 'has-border-left': getHasBorderRightBF(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightBF(item, index, curDate, curDateIdx)" iconName="biaoji" class="icon"></svg-icon>
            </span>
          </div>

          <!-- 排班不参与分案 -->
          <div class="date-status" v-else-if="getIsShowBB(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-g', { 'has-border-left': getHasBorderRightBB(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightBB(item, index, curDate, curDateIdx)" iconName="jinyong" class="icon"></svg-icon>
            </span>
          </div>

          <!-- 排休参与分案 -->
          <div class="date-status" v-else-if="getIsShowXF(item, index, curDate, curDateIdx)">
            <span  :class="['date-status-sub', 'bg-c', { 'has-border-left': getHasBorderRightXF(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightXF(item, index, curDate, curDateIdx)" iconName="biaoji" class="icon"></svg-icon>
            </span>
          </div>

          <!-- 排休不参与分案 -->
          <div class="date-status" v-else-if="getIsShowXB(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-c', { 'has-border-left': getHasBorderRightXB(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightXB(item, index, curDate, curDateIdx)" iconName="jinyong" class="icon"></svg-icon>
            </span>
          </div>

          <!-- 既有排班又有排休且参与分案 -->
          <div class="date-status" v-else-if="getIsShowBXF(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-p', { 'has-border-left': getHasBorderRightBXF(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightBXF(item, index, curDate, curDateIdx)" iconName="biaoji" class="icon"></svg-icon>
            </span>
          </div>

          <!-- 既有排班又有排休切且不参与分案 -->
          <div class="date-status" v-else-if="getIsShowBXB(item, index, curDate, curDateIdx)">
            <span :class="['date-status-sub', 'bg-p', { 'has-border-left': getHasBorderRightBXB(item, index, curDate, curDateIdx) }]">
              <svg-icon v-show="getHasBorderRightBXB(item, index, curDate, curDateIdx)" iconName="jinyong" class="icon"></svg-icon>
            </span>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { Prop, Watch } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { DateTable } from "~/utils/datetable.service";

@Component({
  components: {}
})
export default class WorkforceDate extends Vue {
  @Dependencies(DateTable) private dateTable: DateTable;

  @Prop() private row: any;
  @Prop() private selectionList: any;

  private calendarInfo: any = [];
  private selectDateIndex: number = -1;
  private toDayDateTime: number;
  private year: any = null;
  private month: any = null;
  private day: any = null;

  /**
   * 是否高亮
   */
  private get getHasLineHeightCls() {
    return (item, selectionList) => {
      const idx = selectionList.findIndex(row => row.id === item.id);
      return idx > -1;
    }
  }

  /**
   * 无设置
   */
  private get getIsShowNone() {
    return (item, index, curDate, curDateIdx) => {
      const curIdxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      return curIdxInRow === -1;
    }
  }

  private get getHasBorderRight() {
    return (item, index, curDate, curDateIdx) => {
      // 如果上一列有排班设置就分隔,否则连接起来没分割
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowNone(item, index, prevDate, curDateIdx);
      return !flag;
    }
  }

  /**
   * 排班分案
   */
  // private get getIsShowBF() {
  //   return (item, index, curDate, curDateIdx) => {
  //     const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
  //     if (idxInRow > -1) {
  //       const curCol = item.userSchedulingSet[idxInRow];
  //       return curCol.scheduling === "Y" || curCol.partScheduling === "Y" && curCol.schedulingRest !== "Y" &&
  //             curCol.annualLeave !== "Y" && curCol.compassionateLeave !== "Y" && curCol.sickLeave !== "Y" &&
  //             curCol.schedulingOther !== "Y";
  //     } else {
  //       return false;
  //     }
  //   }
  // }

  private get getIsShowBF() {
    return (item, index, curDate, curDateIdx) => {
      const target = item.userSchedulingSet.find(i => i.schedulingDate === curDate.date);
      return target && target.scheduling === 'Y';
    }
  }

  // private get getIsShowBF2() {
  //   return (item, index, curDate, curDateIdx) => {
  //     const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
  //     if (idxInRow > -1) {
  //       const curCol = item.userSchedulingSet[idxInRow];
  //       return curCol.scheduling === "Y" && curCol.partScheduling === "Y" && curCol.schedulingRest !== "Y" &&
  //             curCol.annualLeave !== "Y" && curCol.compassionateLeave !== "Y" && curCol.sickLeave !== "Y" &&
  //             curCol.schedulingOther !== "Y";
  //     } else {
  //       return false;
  //     }
  //   }
  // }

  private get getHasBorderRightBF() {
    return (item, index, curDate, curDateIdx) => {
      const target = item.userSchedulingSet.find(i => i.schedulingDate === curDate.date);
      return target && target.partScheduling === "Y";
      // const prevDate = this.calendarInfo[curDateIdx - 1]; // 上一列数据的日期对象
      // if (!prevDate) {
      //   return true;
      // }
      // const flag = this.getIsShowBF(item, index, prevDate, curDateIdx - 1);
      // return !flag;
    }
  }

  /**
   * 排班不分案
   */
  private get getIsShowBB() {
    return (item, index, curDate, curDateIdx) => {
      const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      if (idxInRow > -1) {
        const curCol = item.userSchedulingSet[idxInRow];
        return curCol.scheduling === "Y" && curCol.partScheduling === "N" && curCol.schedulingRest !== "Y" &&
              curCol.annualLeave !== "Y" && curCol.compassionateLeave !== "Y" && curCol.sickLeave !== "Y" &&
              curCol.schedulingOther !== "Y";
      } else {
        return false;
      }
    }
  }

  private get getHasBorderRightBB() {
    return (item, index, curDate, curDateIdx) => {
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowBB(item, index, prevDate, curDateIdx - 1);
      return !flag;
    }
  }

  /**
   * 排休分案
   */
  private get getIsShowXF() {
    return (item, index, curDate, curDateIdx) => {
      const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      if (idxInRow > -1) {
        const curCol = item.userSchedulingSet[idxInRow];
        return (curCol.schedulingRest === "Y" || curCol.annualLeave === "Y" || curCol.compassionateLeave === "Y" ||
                curCol.sickLeave === "Y" || curCol.schedulingOther === "Y") && curCol.partScheduling === "Y" &&
                curCol.scheduling !== "Y";
      } else {
        return false;
      }
    }
  }

  private get getHasBorderRightXF() {
    return (item, index, curDate, curDateIdx) => {
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowXF(item, index, prevDate, curDateIdx - 1);
      return !flag;
    }
  }

  /**
   * 排休不分案
   */
  private get getIsShowXB() {
    return (item, index, curDate, curDateIdx) => {
      const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      if (idxInRow > -1) {
        const curCol = item.userSchedulingSet[idxInRow];
        return (curCol.schedulingRest === "Y" || curCol.annualLeave === "Y" || curCol.compassionateLeave === "Y" ||
                curCol.sickLeave === "Y" || curCol.schedulingOther === "Y") && curCol.partScheduling === "N" &&
                curCol.scheduling !== "Y";
      } else {
        return false;
      }
    }
  }

  private get getHasBorderRightXB() {
    return (item, index, curDate, curDateIdx) => {
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowXB(item, index, prevDate, curDateIdx - 1);
      return !flag;
    }
  }

  /**
   * 排班排休分案
   */
  private get getIsShowBXF() {
    return (item, index, curDate, curDateIdx) => {
      const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      if (idxInRow > -1) {
        const curCol = item.userSchedulingSet[idxInRow];
        return curCol.scheduling === "Y" && (curCol.schedulingRest === "Y" || curCol.annualLeave === "Y" ||
                curCol.compassionateLeave === "Y" || curCol.sickLeave === "Y" || curCol.schedulingOther === "Y") &&
                curCol.partScheduling === "Y";
      } else {
        return false;
      }
    }
  }

  private get getHasBorderRightBXF() {
    return (item, index, curDate, curDateIdx) => {
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowBXF(item, index, prevDate, curDateIdx - 1);
      return !flag;
    }
  }

  /**
   * 排班排休不分案
   */
  private get getIsShowBXB() {
    return (item, index, curDate, curDateIdx) => {
      const idxInRow = item.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
      if (idxInRow > -1) {
        const curCol = item.userSchedulingSet[idxInRow];
        return curCol.scheduling === "Y" && (curCol.schedulingRest === "Y" || curCol.annualLeave === "Y" ||
                curCol.compassionateLeave === "Y" || curCol.sickLeave === "Y" || curCol.schedulingOther === "Y") &&
                curCol.partScheduling === "N";
      } else {
        return false;
      }
    }
  }

  private get getHasBorderRightBXB() {
    return (item, index, curDate, curDateIdx) => {
      const prevDate = this.calendarInfo[curDateIdx - 1];
      if (!prevDate) {
        return true;
      }
      const flag = this.getIsShowBXB(item, index, prevDate, curDateIdx - 1);
      return !flag;
    }
  }

  private created() {
    this.getTodayDate();
  }

  /**
   * 获取选中月份的日期
   */
  private getMonthDate(date: string) {
    this.calendarInfo = this.dateTable.getDateInfo(date);
    this.selectDateIndex = this.calendarInfo.findIndex(item => item.year === this.year && item.month === this.month && item.day === this.day);
  }

  /**
   * 获取当天日期
   */
  private getTodayDate() {
    const date = new Date();
    this.year = date.getFullYear();
    this.month = date.getMonth() + 1;
    this.day = date.getDate();
    this.toDayDateTime = new Date(`${this.year}-${this.month}-${this.day}`).getTime();
  }

  /**
   * 点击日期单元格
   */
  private changeDate(index) {
    this.selectDateIndex = index;
  }

  /**
   * 双击单元格
   */
  private dblclickCell(curDate, row) {
    const rowIdx = row.userSchedulingSet.findIndex(i => i.schedulingDate === curDate.date);
    const targetDateTime = new Date(curDate.date).getTime();
    if (targetDateTime >= this.toDayDateTime && rowIdx > -1) {
      // 显示排班设置
      this.$emit('dblclickCell', row.userSchedulingSet[rowIdx]);
    }
  }
}
</script>

<style lang='less' scoped>
.workforce-date {
  padding: 10px;
  user-select: none;
}
.workforce-date-header {
  display: flex;
  .days {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 5px 0;
    border: 1px solid #ccc;
    border-right: none !important;
    box-sizing: border-box;
    cursor: pointer;
    width: 25px;
    .date-day {
      color: #000;
    }
    &:last-child {
      border-right: 1px solid #ccc !important;
    }
  }
  .days-bgc {
    background: #E8E8E8;
  }
  .highlight-date {
    background: #E8FFF2 !important;
    color: #4487ED !important;
    .date-day {
      color: #4487ED !important;
    }
  }
}
.workforce-date-content {
  // border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}
.data-col {
  display: flex;
  flex-grow: 1;
  align-items: center;
  height: 28px;
  width: 25px;
  .date-status {
    display: flex;
    width: 100%;
    height: 100%;
    align-items: center;
    justify-content: center;
    position: relative;
    .date-status-sub {
      position: absolute;
      top: 0;
      right: 0;
      bottom: 0;
      left: 0;
      // width: 100%;
      // height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
  .has-border-left {
    border-left: 1px solid #ccc !important;
  }
  // &:first-child {
  //   border-left: 1px solid #ccc !important;
  // }
  // &:last-child {
  //   border-right: 1px solid #ccc !important;
  // }
  // &:first-child .date-status {
  //   border-left: 1px solid #ccc !important;
  // }
  // &:last-child .date-status {
  //   border-right: 1px solid #ccc !important;
  // }
}
.bg-f {
  background: #fff;
}
.bg-g {
  background: #CFF2D5 !important;
}
.bg-c {
  background: #E8E8E8 !important;
}
.bg-p {
  background: #E5D1F6 !important;
}
.bg-lineheight {
  background: #E6F7FF;
}
.date-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 29px;
  border-bottom: 1px solid #ccc;
}
</style>
