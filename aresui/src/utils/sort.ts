// 涉及组合排序的页面
const mutiPage = [
  '/telephone-collection-manage/tel-person-case-manage',
  '/telephone-collection-manage/tel-team-case-manage',
  '/outsource-collection-manage/out-person-case-manage',
  '/outsource-collection-manage/out-team-case-manage',
  '/mediation-business-manage/mediation-person-case-manage',
  '/mediation-business-manage/mediation-team-case-manage',
  '/mediation-business-manage/mediation-all-case-manage',
]

const sortType = {
  'descending': 'desc',
  'ascending': 'asc'
}

/**
 * 更新排序规则
 * @param prop 排序字段
 * @param order 升降序
 * @param path 排序页面路径
 * @param oldSort vuex 里对应页面旧的排序
 * @returns 新排序对象数组
 */
function getSort(
  prop: string,
  order: string,
  path: string,
  oldSort: object[]
): object[] {
  if (!order) {
    return delReapeatFiled(prop, oldSort)
  }
  const single = {}
  single[prop] = sortType[order]
  if (!mutiPage.includes(path) || !oldSort) {
    // console.log([single], '单字段')
    return [single]
  } else {
    let multi = oldSort.slice(0)
    multi = delReapeatFiled(prop, oldSort)
    multi.push(single)
    // console.log(multi, '多字段')
    return multi
  }
}

/**
 * 组合排序去重
 * @param prop 排序字段
 * @param oldSort vuex 里对应页面旧的排序
 * @returns 去重后的数组
 */
function delReapeatFiled(prop: string, oldSort: object[]): object[] {
  if (!oldSort) return []
  return oldSort.filter(el => {
    const key = Object.keys(el)[0]
    return prop !== key
  })
}

/**
 * 排序树组拼接到url上
 * @param sort
 */
const sortUrlMatch = (sort: object[], init: string): string => {
  return sort.reduce((init, item, index) => {
    const key = Object.keys(item)[0]
    if (init && index === 0) {
      return `${init}sort=${key},${item[key]}`
    } else {
      return `${init}&sort=${key},${item[key]}`
    }
  }, init)
}

export {
  mutiPage,
  getSort,
  delReapeatFiled,
  sortUrlMatch
}
