<template>
  <section class="component work-menu col">
    <div class="head-title-box row middle-span center-span">
      <img
        class="login-logo-img"
        :src="userData.tenantAppLogo"
        style="width: 40px"
        alt=""
        v-if="!userData.isMediationTenant"
      />
      <img
        class="login-logo-img"
        :src="userData.tenantAppLogo"
        style="width: 30px; margin-right: 8px"
        alt=""
        v-if="userData.isMediationTenant"
      />
      <span v-if="!menuCollapse">阿瑞斯作业管理系统</span>
    </div>

    <el-menu
      :collapse="menuCollapse"
      :default-active="$route.fullPath"
      @select="selectMenuItem"
      class="el-menu-vertical-demo"
      unique-opened
    >
      <el-submenu :index="subItem.url" :key="subItem.id" class="submenu" v-for="subItem of menuList">
        <template slot="title">
          <svg-icon :iconName="subItem.icon"></svg-icon>
          <span class="submenu-title" slot="title" style="margin-left:10px">
            {{ (userData.isMediationTenant && subItem.name.includes("停催")) ? subItem.name.replace("停催", "停调") : subItem.name }}
          </span>
        </template>
        <el-menu-item :index="item.url" :key="item.id" class="menu-item" v-for="item of subItem.children">{{ (userData.isMediationTenant && item.name.includes("停催")) ? item.name.replace("停催", "停调") : item.name }}</el-menu-item>
      </el-submenu>
    </el-menu>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import WorkMenuItem from "~/components/workspace/work-menu-item.vue";
import { State, namespace } from "vuex-class";
const workspaceModule = namespace("workspace");
const systemModule = namespace("system-manage");

export const ARES_ROOT_ID = 2;

@Component({
  components: {
    WorkMenuItem
  }
})
export default class WorkMenu extends Vue {
  @State private userData;
  @State private menuResource;
  @State private menuCollapse!: boolean;
  @systemModule.State private filterMenuIds: any[];

  private menuList: any[] = [];

  private mounted() {
    const menuResource = this.menuResource;
    if (Array.isArray(menuResource)) {
      const filterCondition = x => ["DIRECTORY", "MENU"].includes(x.type) && x.url && this.filterMenuIds.every(f => x.id !== f);
      const rescource = menuResource.filter(filterCondition);
      const menus = rescource
        .filter(x => x.type === "DIRECTORY")
        .map(item => {
          const children = rescource
            .filter(x => x.parent === item.id && x.type === "MENU" && x.url)
            .sort((x: any, y: any) => x.resoSort - y.resoSort);

          if (children && children.length) {
            return { ...item, children };
          } else {
            return item;
          }
        })
        .filter(x => x.children && x.children.length && x.parent === ARES_ROOT_ID)
        .sort((x: any, y: any) => x.resoSort - y.resoSort);

      // 递归 剔除 荣誉体系 菜单 id 251560012258
      this.menuList = this.getVisibleChildren(menus, 251560012258);
    }
  }

  /**
   * 选择菜单项
   * 生成缓存项
   */
  private selectMenuItem(path, pathArray) {

    // 防止重复点击
    if (this.$route.path === path) {
      return;
    }

    // 路径长度验证
    if (pathArray.length !== 2) {
      return;
    }

    this.$nextTick(() => {
      this.$router.push(path);
    });
  }
  /**
   * 递归 剔除 不应显示的菜单
   */
  private getVisibleChildren(menuList: any[], id: number): any[] {
    return menuList.filter(item => {     
       if (item.id === id) {
        return false;
      }
      if (item.children && item.children.length) {
        item.children = this.getVisibleChildren(item.children, id); // 递归
      }

      return true;
    });
  }
}
</script>

<style lang="less" scoped>
// submenu-title
.el-menu-vertical-demo:not(.el-menu--collapse) {
  width: 200px;
  min-height: 400px;
}

.component.work-menu {
  background-color: #2a69c9;
  height: 100vh;
  overflow-y: hidden;
  .el-menu {
    overflow-y: scroll;
    overflow-x: hidden;
    &::-webkit-scrollbar {
      width: 0 !important;
    }
    border-right: 0; // 消除菜单左侧突出边距
  }
  .head-title-box {
    flex-basis: 60px;
    color: #fff;
    background: #2a69c9;
    max-width: 200px;
    line-height: 60px;
    text-align: left;

    span {
      background: 50% 100%/50% 50% no-repeat radial-gradient(ellipse at bottom, #dca6a6, transparent, transparent);
      -webkit-background-clip: text;
      background-clip: text;
      -webkit-animation: glow 2000ms linear infinite 1000ms;
      animation: glow 2000ms linear infinite 1000ms;
    }
  }
  .menu {
    flex: 1;
    overflow-y: auto;
    &::-webkit-scrollbar {
      width: 0 !important;
    }
  }
}

@-webkit-keyframes glow {
  50% {
    text-shadow: 0 0 10px #fff;
  }
}
@keyframes glow {
  50% {
    text-shadow: 0 0 10px #fff;
  }
}
</style>
