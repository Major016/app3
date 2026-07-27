
export function observeNetworkChange(): void {
  window.addEventListener('beforeunload', () => {
    window.removeEventListener('online', onNetworkChange);
    window.removeEventListener('offline', onNetworkChange);
  });
  window.addEventListener('load', () => {
    const oTraceOfflineDataLocal = localStorage.getItem('o_trace_offline_data');
    if (navigator.onLine && oTraceOfflineDataLocal) {
      const oTraceOfflineData = JSON.parse(oTraceOfflineDataLocal || '{}');
      window.$logReport(JSON.stringify({ eventType: '$exception', type: 'networkChange', ...oTraceOfflineData }));
      localStorage.removeItem('o_trace_offline_data')
    }
    window.addEventListener('online', onNetworkChange);
    window.addEventListener('offline', onNetworkChange);
  });
}

function onNetworkChange(): void {
  if (navigator.onLine) {
    const oTraceOfflineDataLocal = localStorage.getItem('o_trace_offline_data');
    if (!oTraceOfflineDataLocal) return;
    const oTraceOfflineData = JSON.parse(oTraceOfflineDataLocal || '{}');
    const oTraceOnlineData = { timestamp: Date.now(), networkStatus: 'online' };

    const traceData = [
      { eventType: '$exception', type: 'networkChange', ...oTraceOfflineData },
      { eventType: '$exception', type: 'networkChange', ...oTraceOnlineData }
    ];
    // 上报埋点
    window.$logReport(JSON.stringify(traceData));
    localStorage.removeItem('o_trace_offline_data')
  } else {
    // 将断网状态、时间存到本地
    localStorage.setItem('o_trace_offline_data', JSON.stringify({ timestamp: Date.now(), networkStatus: 'offline', }));
  }
}
