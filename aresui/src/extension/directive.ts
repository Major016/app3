import Vue from 'vue'

export default ({ store }): any => ({
  /**
   * 资源认证
   */
  auth: {
    bind(el, binding, vnode) {

      // 获取权限编码
      // const authCode = binding.value.toString()
      const authCode = parseInt(binding.value)
      // 验证权限码
      if (!authCode) {
        console.error('未传入权限');
        return;
      }

      const hasAuth: boolean = (store.state.controlResource || []).findIndex(x => x.id === authCode) > -1

      // 验证权限
      if (!hasAuth) {
        Vue.nextTick(() => {
          // const parent = el.parentNode;
          // if (parent) {
          //   parent.removeChild(el);
          // }
          el.style.display = 'none';
        })
      }
    }
  },
  /**
   * 或形式的资源认证，满足一个即可
   */
  'auth-or': {
    bind(el, binding, vnode) {
      // 获取权限编码
      const value = binding.value;

      // 验证权限码
      if (!value) {
        console.error('未传入权限');
        return;
      }

      let authCode = Array.isArray(value) ? value : [value];
      authCode = authCode?.map(x => parseInt(x));

      const controlResource = store.state.controlResource || [];
      const hasAuth: boolean = authCode.some(x => controlResource.findIndex(y => y.id === x) > -1);

      // 验证权限
      if (!hasAuth) {
        Vue.nextTick(() => {
          // const parent = el.parentNode;
          // if (parent) {
          //   parent.removeChild(el);
          // }
          el.style.display = 'none';
        })
      }
    }
  },
  /**
   * 添加水印
   * text：水印文字
   * font：字体
   * textColor：文字颜色
   * width：宽度
   * height：高度
   * textRotate：偏转度 -90到0， 负数值，不包含-90
   */
  watermark: {
    bind(el, binding, vnode) {
      const text = binding.value.text;
      const font = binding.value.font || "14px Microsoft JhengHei";
      const textColor = binding.value.textColor || "rgba(215, 215, 215, 0.2)";
      const width = binding.value.width || 400;
      const height = binding.value.height || 200;
      const textRotate = binding.value.textRotate || -20;

      function addWaterMarker(parentNode) {
        const can = document.createElement('canvas');
        parentNode.appendChild(can);
        can.width = width;
        can.height = height;
        can.style.display = 'none';
        const cans = can.getContext('2d');
        (cans as CanvasRenderingContext2D).rotate(textRotate * Math.PI / 180);
        (cans as CanvasRenderingContext2D).font = font;
        (cans as CanvasRenderingContext2D).fillStyle = textColor;
        (cans as CanvasRenderingContext2D).textAlign = 'left';
        (cans as any).textBaseline = 'Middle';
        (cans as CanvasRenderingContext2D).fillText(text, 0, can.height);
        parentNode.style.backgroundImage = "url(" + can.toDataURL("image/png") + ")";
      }
      addWaterMarker(el)
    }
  }
})
