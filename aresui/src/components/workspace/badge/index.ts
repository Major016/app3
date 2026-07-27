import Vue from "vue";
import MyBadgeList from './my-badge-list.vue'
import TeamBadgeList from './team-badge-list.vue'
import NoHasBadgeList from './no-has-badge-list.vue'
import OthersBadgeList from './others-badge-list.vue'

export const components = {
  MyBadgeList,
  TeamBadgeList,
  NoHasBadgeList,
  OthersBadgeList,
}

export const authTabs = [
  {
    label: '我的徽章墙', // 我的荣誉墙(一线)
    name: "my-badge-list",
    traceName: '我的徽章墙(一线)',
    traceBtnId: 612,
    type: 'MY',
    id: 251560012259,
  },
  {
    label: '我的徽章墙', // 我的荣誉墙(管理)
    name: "team-badge-list",
    traceName: '我的徽章墙(管理)',
    traceBtnId: 613,
    type: 'TEAM',
    id: 251560012260,
  },
  {
    label: '未获得徽章',
    name: "no-has-badge-list",
    traceName: '未获得徽章',
    traceBtnId: 616,
    type: 'NO_HAS',
    id: 251560012261,
  },
  {
    label: '他人徽章墙',
    name: "others-badge-list",
    traceName: '未获得徽章',
    traceBtnId: 617,
    type: 'OTHERS',
    id: 251560012262,
  },
];


