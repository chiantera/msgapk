import { Capacitor } from '@capacitor/core'
import type { Session } from '@supabase/supabase-js'
import { createClient } from '@/lib/supabase'

// Salva i token di sessione in Preferences (SharedPreferences "CapacitorStorage"),
// così il ReplyReceiver nativo può inviare la risposta rapida a Supabase.
// No-op nel browser.
let started = false

export async function startSessionBridge(): Promise<void> {
  if (started || !Capacitor.isNativePlatform()) return
  started = true

  const { Preferences } = await import('@capacitor/preferences')
  const supabase = createClient()

  const save = async (session: Session | null) => {
    if (!session) return
    await Preferences.set({ key: 'msg_access_token', value: session.access_token })
    await Preferences.set({ key: 'msg_refresh_token', value: session.refresh_token })
    await Preferences.set({ key: 'msg_user_id', value: session.user.id })
  }

  const { data: { session } } = await supabase.auth.getSession()
  await save(session)

  supabase.auth.onAuthStateChange((_event, s) => { save(s) })
}
