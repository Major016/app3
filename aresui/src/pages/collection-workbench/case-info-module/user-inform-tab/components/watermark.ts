const watermark: any = {};

const setWatermark = (str, styles) => {
  const id = "1.23452384164.123412415";
  if (document.getElementById(id) !== null) {
    document.body.removeChild(document.getElementById(id) as HTMLElement);
  }

  const can = document.createElement("canvas");
  can.width = 360;
  can.height = 260;

  const cans: any = can.getContext("2d");
  cans.rotate((-20 * Math.PI) / 180);
  cans.font = "16px Microsoft JhengHei";
  cans.fillStyle = styles.color;
  cans.textAlign = "left";
  cans.textBaseline = "Middle";
  cans.fillText(str, can.width / 3, can.height / 2);

  const div = document.createElement("div");
  div.id = id;
  div.style.pointerEvents = "none";
  div.style.top = "70px";
  div.style.left = "0px";
  div.style.position = "fixed";
  div.style.zIndex = "100000";
  div.style.width = document.documentElement.clientWidth - 100 + "px";
  div.style.height = document.documentElement.clientHeight - 100 + "px";
  div.style.background =
    "url(" + can.toDataURL("image/png") + ") left top repeat";
  document.body.appendChild(div);
  return id;
};

// 该方法只允许调用一次
watermark.set = (str, styles) => {
  let id = setWatermark(str, styles);

  const interval = setInterval(() => {
    if (document.getElementById(id) === null) {
      id = setWatermark(str, styles);
    }
    const domViewer = document.querySelector(".el-image-viewer__wrapper");
    const domModal = document.querySelector(".pdfViewModal");
    if (!domViewer && !domModal) {
      document.body.removeChild(document.getElementById(id) as HTMLElement);
      clearInterval(interval);
    }
  }, 500);

  window.onresize = () => {
    const domViewer = document.querySelector(".el-image-viewer__wrapper");
    const domModal = document.querySelector(".pdfViewModal");
    if (domViewer || domModal) {
      setWatermark(str, styles);
    }
  };
};

export default watermark;
