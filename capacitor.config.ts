import type { CapacitorConfig } from '@capacitor/cli'

const config: CapacitorConfig = {
  appId: 'app.afmsg.msg',
  appName: 'msg',
  webDir: 'out',
  android: {
    allowMixedContent: false,
  },
}

export default config
