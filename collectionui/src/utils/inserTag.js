/**
 * 获取插入tag的html
 * @param {*} val
 * @param {*} disabled
 * @returns
 */
export const getInsertHtml = (val, disabled) =>
  !disabled
    ? `<div contenteditable=false class="antd-ResultBox-value customTag"><span class="antd-ResultBox-valueLabel">${val}</span><a onclick="if(this.closest('.customTag')) {this.closest('.customTag').remove()}"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16" fill="none" class="icon icon-close"><path opacity="0.01" fill="#000" d="M0 0h16v16H0z"></path><path fill-rule="evenodd" clip-rule="evenodd" d="m8.81 8 4.101-4.89a.124.124 0 0 0-.095-.204h-1.247a.254.254 0 0 0-.192.09L7.994 7.027 4.61 2.995a.25.25 0 0 0-.192-.089H3.172a.124.124 0 0 0-.095.205L7.178 8l-4.101 4.89a.124.124 0 0 0 .095.204h1.247a.255.255 0 0 0 .192-.09l3.383-4.032 3.383 4.033a.25.25 0 0 0 .192.089h1.247a.124.124 0 0 0 .095-.205L8.81 8Z"></path></svg></a></div>`
    : `<div contenteditable=false class="antd-ResultBox-value customTag"><span class="antd-ResultBox-valueLabel">${val}</span></div>`;

/**
 * 判断某字符串是否以''开头结尾
 * @param {*} str
 * @returns
 */
export const isSurroundedBySingleQuotes = (str) => {
  return str.startsWith("'") && str.endsWith("'");
};

/**
 * 通过separators中的字符串，分隔字符串str，输出新的字符串数组
 * @param {*} str
 * @param {*} separators
 * @returns
 */
export const splitByStrings = (str, separators) => {
  /**
     * 临时数组用于存放当前级别的分隔结果
     */
  let result = [];
  let currentIndex = 0;

  /**
   * 若当前 str 是separators的其中一个子级，则直接返回[str]，
   */
  if (separators.join('').replace(/\s*/g, '') === str.replace(/\s*/g, '')) {
    return separators;
  }

  /**
   * 用于递归查找和分割字符串
   */
  function findAndSplit() {
      /**
       * 遍历分隔符数组
       */
      for (let separator of separators) {
          /**
           * 查找分隔符在当前位置之后的位置
           */
          let index = str.indexOf(separator, currentIndex);

          // 如果找到了分隔符
          if (index !== -1) {
              /**
               * 如果起始位置到分隔符之间的部分不是空字符串，则添加到结果中
               */
              if (index > currentIndex) {
                result.push(str.substring(currentIndex, index));
              }

              /**
               * 添加分隔符到结果中
               */
              result.push(separator);

              currentIndex = index + separator.length;
          }
      }

      // 如果没有找到任何分隔符，则将剩余的部分添加到结果中
      if (currentIndex < str.length) {
        result.push(str.substring(currentIndex));
      }
  }

  /**
   * 从字符串的开头开始查找和分割
   */
  findAndSplit(currentIndex);

  return result;
};

export const splitBySingleQuotedStrings = (str, disabled) => {
  const regex = /'([^']|\\')*'/g;

  const newMatches = str.match(regex);
  const resultArr = splitByStrings(str, newMatches);
  resultArr.forEach((match, idx) => {
    /**
     * 识别指标，将指标渲染为tag节点展示
     */
    const isTag = isSurroundedBySingleQuotes(match);
    insertNode(
      document.querySelector('.inputEquation'),
      match,
      isTag,
      disabled,
      idx === resultArr.length - 1
    );
  });
};

export const insertNode = (targetNode, value, isTag, disabled, islast) => {
  const el = document.createElement('div');
  if (isTag) {
    el.innerHTML = getInsertHtml(value, disabled);
  } else {
    el.innerHTML = value;
  }
  el.firstChild && targetNode.appendChild(el.firstChild);
  if (islast) {
    const emptyEle = document.createElement('div');
    emptyEle.innerHTML = '&nbsp;';
    targetNode.appendChild(emptyEle.firstChild);
  }
};

export const removeNonBreakingSpaces = (node) => {
  if (node.nodeType === Node.TEXT_NODE) {
      /**
       * 删除非断行空格字符
       */
      if (node.textContent ) {
        node.textContent = node.textContent.replace(/\u00A0/g, '');
      }
  } else {
      node = node.firstChild;
      while (node) {
        removeNonBreakingSpaces(node);
        node = node.nextSibling;
      }
  }
}
