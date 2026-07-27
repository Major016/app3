<template>
    <section class="intro-title">
        <span>
            <slot></slot>
        </span>
        <hr class="intro-title-hr">
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";

@Component({
  components: {
  }
})

export default class IntroTitle extends Vue {

}

</script>
<style lang="less" scoped>
.intro-title {
    display: flex;
    align-items: center;
    span {
        font-size: 16px;
        font-weight: bold;
        margin-right: 20px;
    }
    .intro-title-hr {
        flex: 1;
    }
}
</style>