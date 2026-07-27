import store from '~/store'

export class DuyanService {
  private duyanAgentInfo: any;

  constructor(duyanAgentInfo) {
    this.duyanAgentInfo = duyanAgentInfo;
  }

  /**
   * 初始化
   * @param
   */
  public init() {
    const { config = {}, accountId, token } = this.duyanAgentInfo;
    const {
      nomsb = true,
      nopo = true,
      noOpBtn = true,
      noNumberInput = true,
      noCtrlCenter = true,
      noAgentCenter = true,
      noMissedCall = true,
      noRecentCall = false,
      noNumberSelect = false
    } = config;
    const se = document.createElement('script')
    const dySdkToolParamsStr = `&nomsb=${nomsb}&nopo=${nopo}&noOpBtn=${noOpBtn}&noNumberInput=${noNumberInput}&noCtrlCenter=${noCtrlCenter}&noAgentCenter=${noAgentCenter}&noMissedCall=${noMissedCall}&noRecentCall=${noRecentCall}&noNumberSelect=${noNumberSelect}`
    se.id = 'dySdkScript'
    //需要先获取account_id和token
    se.setAttribute('url', `https://cti.duyansoft.com/ctibar.html?account_id=${accountId}&token=${token}${dySdkToolParamsStr}`)
    se.setAttribute('ctype', 'mini')
    se.src = 'https://cti.duyansoft.com/syui/dysdk/dysdk2.min.js'

    // js 加载后执行
    se.onload = () => {
      DYSDK.init({stopBeforeunload: true}) // 需要写在所有SDK接口之前，初始化之后才能调用其他接口
      window.$logReport(`DYSDK init初始化`)

      // SDK初始话ready
      DYSDK.ready(() => {
        console.log('DYSDK ready')
        window.$logReport(`DYSDK ready回调`)
      })

      // 此接口表明CTI登录成功
      DYSDK.ctiLogined((data) => {
        console.log('DYSDK ctiLogined', data)
        window.$logReport(`DYSDK ctiLogined回调`)
      })

      // 该接口可以监听CTI的加载状态，回调成功表示加载完成可立即拨打电话
      DYSDK.callReady(() => {
        // 控制可拨打电话状态
        console.log('DYSDK callReady')
        window.$logReport(`DYSDK callReady回调`)
        this.setIsCallReady(true);
        this.setIsAllowCall(true);
        this.setAgentIsCalling(false);
        window.addEventListener('beforeunload', beforeunloadHandler);
      })

      // 振铃事件
      DYSDK.callConnecting((data) => {
        console.log('callConnecting', data)
        if (data.uuid) {
          // 成功
          window.$logReport(`DYSDK callConnecting回调成功，data => ${JSON.stringify(data)}`)
          const userData = JSON.parse(data.U_TAG);
          console.log('振铃事件userData', userData, data)
          this.setMessage({ eventType: 'EVENT_DIALING', messageType: 'VoiceCallStateChangeMessage', connId: data.uuid, userData })
        } else {
          // 失败，有对应的失败码表
          this.setIsAllowCall(true);
          this.setAgentIsCalling(false);
          window.$logReport(`DYSDK callConnecting回调失败，缺少uuid，data => ${JSON.stringify(data)}`)
        }
      })

      // 此接口当电话在成功接通之后被触发
      DYSDK.callConfirm((data) => {
        console.log('接通事件callConfirm data', data)
        if (data.uuid) {
          window.$logReport(`DYSDK callConfirm回调成功，data => ${JSON.stringify(data)}`)
          const userData = JSON.parse(data.U_TAG);
          this.setMessage({ eventType: 'EVENT_ESTABLISHED', messageType: 'VoiceCallStateChangeMessage', connId: data.uuid, userData })
        } else {
          window.$logReport(`DYSDK callConfirm回调失败，缺少uuid，data => ${JSON.stringify(data)}`)
        }
      })

      // 此接口当电话拨打失败之后被触发
      DYSDK.callFail((data) => {
        console.log('callFail', data)
        window.$logReport(`DYSDK callFail失败回调，data => ${JSON.stringify(data)}`)
        this.setIsAllowCall(true);
        this.setAgentIsCalling(false);
        this.setIsHangup(true); // FIXED: 挂断触发 @Watch("isHangup") 逻辑，刷新联系人列表
      })

      // 此接口当电话接通并挂断之后被触发
      DYSDK.callEnd((data) => {
        console.log('接通并挂断事情 callEnd', data)
        window.$logReport(`DYSDK callEnd回调成功，data => ${JSON.stringify(data)}`)
        const userData = JSON.parse(data.U_TAG);
        this.setMessage({ eventType: 'EVENT_RELEASED', messageType: 'VoiceCallStateChangeMessage', connId: data.uuid, userData })
        this.setIsAllowCall(true);
        this.setAgentIsCalling(false);
      })

      DYSDK.ctiLogout(() => {
        console.log('被动触发ctiLogout')
        window.$logReport('[DYSDK]被动触发手动登出操作')
      })
    }
    document.getElementById('ctiIframeContent')?.appendChild(se);
  }

  private setMessage(message) {
    store.commit('softphone/setMessage', message);
  }

  private setIsAllowCall(val) {
    store.commit('softphone/setIsAllowCall', val);
  }

  private setAgentIsCalling(val) {
    store.commit('softphone/setAgentIsCalling', val);
  }

  private setIsCallReady(val) {
    store.commit('softphone/setIsCallReady', val);
  }

  private setIsHangup(val) {
    store.commit('softphone/setIsHangup', val);
  }
}

export function beforeunloadHandler(event) {
  event.preventDefault();
  return (event.returnValue = "");
}
