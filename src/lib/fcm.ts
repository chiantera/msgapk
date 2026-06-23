import { Capacitor } from '@capacitor/core'
import { createClient } from '@/lib/supabase'

let registered = false

// Registra il dispositivo per le push FCM (solo app nativa Capacitor) e salva
// il token in profiles.fcm_token. No-op nel browser.
export async function registerFcm(): Promise<void> {
  if (registered || !Capacitor.isNativePlatform()) return
  registered = true

  const { PushNotifications } = await import('@capacitor/push-notifications')

  let perm = await PushNotifications.checkPermissions()
  if (perm.receive === 'prompt') {
    perm = await PushNotifications.requestPermissions()
  }
  if (perm.receive !== 'granted') {
    registered = false
    return
  }

  PushNotifications.addListener('registration', async (token) => {
    const supabase = createClient()
    const { data: { user } } = await supabase.auth.getUser()
    if (user) {
      await supabase.from('profiles').update({ fcm_token: token.value }).eq('id', user.id)
    }
  })

  PushNotifications.addListener('registrationError', (err) => {
    console.error('FCM registration error:', err)
  })

  await PushNotifications.register()
}
