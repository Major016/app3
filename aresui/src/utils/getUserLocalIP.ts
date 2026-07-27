/**
 * Finds all local IP addresses of the machine and calls the callback with each one.
 * @param onNewIP callback function that is called for each found local IP address.
 *                  The callback is passed a single parameter of type string,
 *                  which is the IP address.
 * @returns a function that can be called to stop looking for IP addresses.
 */
const getUserLocalIP = (onNewIP: (ip: string) => void): (() => void) => {
  const MyPeerConnection = window.RTCPeerConnection;
  const pc = new MyPeerConnection({
    iceServers: []
  });
  const noop = () => { /* no operation */ };
  const localIPs: { [key: string]: boolean } = {};
  const ipRegex = /((192|172|10)(\.[0-9]{1,3}){3})/g;
  const iterateIP = (ip: string) => {
    if (!localIPs[ip]) onNewIP(ip);
    localIPs[ip] = true;
  };
  pc.createDataChannel('');
  pc.createOffer().then((sdp: RTCSessionDescriptionInit) => {
    sdp.sdp?.split('\n').forEach(line => {
      if (line.indexOf('candidate') < 0) return;
      console.log('line:', line)
      line.match(ipRegex)?.forEach(iterateIP);
    });
    pc.setLocalDescription(sdp);
  }).catch(noop);
  pc.onicecandidate = (ice: RTCPeerConnectionIceEvent) => {
    if (!ice?.candidate || !ice.candidate.candidate || !ice.candidate.candidate.match(ipRegex)) return;
    console.log('ice.candidate.candidate:', ice.candidate.candidate)
    ice.candidate.candidate.match(ipRegex)?.forEach(iterateIP);
  };
  return () => pc.close();
}

export default getUserLocalIP;
