import { LocalNotifications } from '@capacitor/local-notifications';

/**
 * Schedules or updates local notifications based on current settings
 * Call this whenever notification settings are updated in Settings.jsx
 */
export async function scheduleReminders() {
  const isEnabled = localStorage.getItem('sanskriti_notifications') === 'true';
  const config = JSON.parse(localStorage.getItem('sanskriti_notif_config') || '[]');
  const languageSetting = localStorage.getItem('language') || 'english';
  const isHindi = languageSetting === 'hindi';

  // Always clear existing notifications first to avoid duplicates
  try {
    const pending = await LocalNotifications.getPending();
    if (pending.notifications.length > 0) {
      await LocalNotifications.cancel(pending);
    }
  } catch (e) {
    console.warn('LocalNotifications plugin might not be initialized yet', e);
    return;
  }

  if (!isEnabled || config.length === 0) return;

  const scheduledNotifs = [];

  config.forEach((rem, index) => {
    if (!rem.enabled || !rem.time) return;

    const [hours, minutes] = rem.time.split(':').map(Number);
    
    // Determine the message based on language
    const title = rem.label || (isHindi ? 'भक्ति का समय' : 'Devotional Time');
    const body = isHindi 
      ? 'आपका भक्ति का समय हो गया है। आरती या श्लोक पढ़ने के लिए संस्कृति ऐप खोलें।' 
      : `Aapka ${rem.label || 'bhakti'} ka samay ho gaya hai. Aarti ya shloka padhne ke liye Sanskriti app open karein.`;

    scheduledNotifs.push({
      title: title,
      body: body,
      id: index + 100,
      schedule: {
        on: {
          hour: hours,
          minute: minutes
        },
        repeats: true,
        allowWhileIdle: true,
      },
      sound: 'shubh_morning.wav',
      smallIcon: 'ic_stat_name',
    });
  });

  if (scheduledNotifs.length > 0) {
    await LocalNotifications.schedule({
      notifications: scheduledNotifs
    });
    console.log(`Scheduled ${scheduledNotifs.length} reminders in ${language}`);
  }
}

/**
 * Requests notification permissions from the user
 */
export async function requestNotificationPermission() {
  const perm = await LocalNotifications.requestPermissions();
  return perm.display === 'granted';
}
