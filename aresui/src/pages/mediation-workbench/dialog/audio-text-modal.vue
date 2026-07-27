<template>
  <div class="text-modal">
    <div v-if="!audioTextList.length" class="textNull">暂无数据</div>
    <ul class="infinite-list" style="overflow: auto">
      <li
        v-for="item in audioTextList"
        :key="item.statementId"
        :class="
          item.role === 'R' || item.role === 'S'
            ? 'man-machine-info'
            : 'client-avatar-info'
        "
      >
        <el-avatar v-if="item.role === 'C'" size="large" class="client-avatar">
          客
        </el-avatar>
        <div class="text-content">
          <span>{{ item.statementBegin }}</span>
          <div class="text">{{ item.content }}</div>
        </div>
        <el-avatar
          v-if="item.role === 'R'"
          size="large"
          class="man-machine-avatar"
        >
          机
        </el-avatar>
        <el-avatar v-if="item.role === 'S'" size="large" class="phone-avatar">
          座
        </el-avatar>
      </li>
    </ul>
  </div>
</template>

<script lang="ts">
import { Vue, Prop, Component } from "vue-property-decorator";

interface ItemText {
  content: string;
  role: string;
  statementBegin: string;
  statementId: string;
}

@Component
export default class TextModal extends Vue {
  @Prop({ default: () => [] }) private audioTextList: ItemText[];
}
</script>

<style lang='less' scoped>
.infinite-list {
  max-height: 600px;
  padding-left: 0;

  li {
    margin-bottom: 20px;
  }

  li:last-child {
    margin-bottom: 0;
  }
}

ul,
li {
  list-style: none;
  margin: 0;
}

.text {
  margin: 10px;
  padding: 10px;
  border-radius: 5px;
  max-width: 550px;
  word-break: break-word;
}

.man-machine-info {
  display: flex;
  justify-content: flex-end;

  .text-content {
    text-align: right;

    & > span {
      margin-right: 10px;
    }
  }

  .text {
    background: #bdf286;
    text-align: left;
  }
}

.client-avatar-info {
  display: flex;
  justify-content: flex-start;

  .text-content {
    text-align: left;

    & > span {
      margin-left: 10px;
    }
  }

  .text {
    background: #f2f2f2;
  }
}

.man-machine-avatar {
  color: #1bbd9b;
  background: #bdf286;
}

.client-avatar {
  color: #65cdff;
  background: #c9edff;
}

.phone-avatar {
  color: #fff;
  background: #783887;
}

.textNull {
  display: flex;
  justify-content: center;
  align-content: center;
}
</style>