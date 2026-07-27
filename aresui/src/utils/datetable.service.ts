/**
 * 排班日期表
 */
export class DateTable {
  public list: object[];

  constructor () {
    this.list = [];
  }

  /**
   * 获取当前日期星期几
   */
  public getWeek(currentDate: string) {
    const week = ['日', '一', '二', '三', '四', '五', '六']
    const num = new Date(currentDate).getDay();
    return week[num];
  }

  public getDateInfo(currentDate: string) {
    // 获取当前月份的天数
    const arr: any = [];
    const date = new Date(currentDate);
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    const d = new Date(year, month, 0);
    const daysNumber: number = new Date(year, month, 0).getDate();

    for (let i = 0; i < daysNumber; i++) {
      const item: any = { year, month, day: i + 1, week: '', lunar: '', date: '' };

      item.week = this.getWeek(`${year}-${month}-${i + 1}`);

      item.date = `${year}-${month}-${i + 1}`;

      // item.lunar = this.lunarCalendar(`${year}-${month}-${i + 1}`);
      
      arr.push(item);
    }
    return arr
  }
}