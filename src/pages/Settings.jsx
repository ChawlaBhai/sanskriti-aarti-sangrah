import React, { useState } from 'react';
import { useTheme } from '../context/ThemeContext';
import { Moon, Sun, Bell, Heart, Info, ChevronLeft, ChevronRight, Languages, RefreshCcw, ArrowLeft, X, Check, Share2 } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { scheduleReminders, requestNotificationPermission } from '../utils/notifications';
import { Share } from '@capacitor/share';

export default function Settings() {
  const { theme, toggleTheme, language, toggleLanguage } = useTheme();
  const navigate = useNavigate();
  const [notificationsEnabled, setNotificationsEnabled] = useState(
    () => localStorage.getItem('sanskriti_notifications') === 'true'
  );
  
  const [showAbout, setShowAbout] = useState(false);
  const [showNotifModal, setShowNotifModal] = useState(false);
  const [notifTimes, setNotifTimes] = useState(() => {
    try {
      const saved = localStorage.getItem('sanskriti_notif_config');
      return saved ? JSON.parse(saved) : [
        { id: 'rem_1', label: isHindi ? 'ब्रह्ममुहूर्त' : 'Brahmamuhurta', time: '04:30', enabled: true },
        { id: 'rem_2', label: isHindi ? 'प्रातः आरती' : 'Morning Aarti', time: '08:00', enabled: true },
        { id: 'rem_3', label: isHindi ? 'संध्या दीप' : 'Evening Prayer', time: '18:30', enabled: true },
        { id: 'rem_4', label: isHindi ? 'रात्रि विश्राम' : 'Night Devotion', time: '21:00', enabled: false }
      ];
    } catch {
      return [
        { id: 'rem_1', label: 'Brahmamuhurta', time: '04:30', enabled: true },
        { id: 'rem_2', label: 'Morning Aarti', time: '08:00', enabled: true },
        { id: 'rem_3', label: 'Evening Prayer', time: '18:30', enabled: true },
        { id: 'rem_4', label: 'Night Devotion', time: '21:00', enabled: false }
      ];
    }
  });

  const isHindi = language === 'hindi';

  const updateNotifSetting = async (id, updates) => {
    // Check permission if turning it on
    if (updates.enabled === true) {
      try {
        const granted = await requestNotificationPermission();
        if (!granted) {
          alert(isHindi ? 'सूचनाएं दिखाने की अनुमति नहीं दी गई है।' : 'Notification permissions were not granted.');
          return;
        }
      } catch (e) {
        console.warn('Notification permission failed', e);
      }
    }

    setNotifTimes(prev => {
      const next = prev.map(t => t.id === id ? { ...t, ...updates } : t);
      localStorage.setItem('sanskriti_notif_config', JSON.stringify(next));
      
      const anyEnabled = next.some(t => t.enabled);
      setNotificationsEnabled(anyEnabled);
      localStorage.setItem('sanskriti_notifications', anyEnabled ? 'true' : 'false');
      
      // Schedule the alerts
      scheduleReminders();
      
      return next;
    });
  };

  const handleShareApp = async () => {
    const shareMessage = `🙏 *Sanskriti App* 🙏\n\nListen to 150+ aartis, 200+ bhajans, and so many shlokas with their meanings and significance completely free!`;
    try {
      await Share.share({
        title: isHindi ? 'संस्कृति ऐप' : 'Sanskriti App',
        text: shareMessage,
        url: 'https://sahajch.vercel.app/sanskriti',
        dialogTitle: isHindi ? 'ऐप साझा करें' : 'Share the App',
      });
    } catch(e) { 
      console.error('Share failed', e);
      // Fallback
      try {
        await navigator.clipboard.writeText(shareMessage);
        alert(isHindi ? 'लिंक कॉपी कर लिया गया है!' : 'Link copied to clipboard!');
      } catch (err) {}
    }
  };

  const settingGroups = [
    {
      title: isHindi ? "वरीयताएँ" : "Preferences",
      items: [
        {
          id: 'language',
          icon: Languages,
          label: isHindi ? 'भाषा' : 'Language',
          subLabel: isHindi ? 'हिंदी' : 'English',
          type: 'action',
          onClick: toggleLanguage
        },
        {
          id: 'theme',
          icon: theme === 'dark' ? Moon : Sun,
          label: isHindi ? (theme === 'dark' ? 'डार्क मोड' : 'लाइट मोड') : (theme === 'dark' ? 'Dark Mode' : 'Light Mode'),
          type: 'toggle',
          value: theme === 'dark',
          onChange: toggleTheme,
          onClick: toggleTheme
        },
        {
          id: 'favorites',
          icon: Heart,
          label: isHindi ? 'मेरी पसंदीदा' : 'My Favorites',
          type: 'link',
          onClick: () => navigate('/favorites')
        },
        {
          id: 'notifications',
          icon: Bell,
          label: isHindi ? 'दैनिक सूचनाएं' : 'Daily Notifications',
          subLabel: notificationsEnabled ? (isHindi ? 'सक्रिय' : 'Active') : (isHindi ? 'बंद' : 'Off'),
          type: 'toggle',
          value: notificationsEnabled,
          onChange: () => setShowNotifModal(true),
          onClick: () => setShowNotifModal(true)
        }
      ]
    },
    {
      title: isHindi ? "ऐप के बारे में" : "About Sanskriti",
      items: [
        {
          id: 'share_app',
          icon: Share2,
          label: isHindi ? 'ऐप साझा करें' : 'Share the App',
          type: 'link',
          onClick: handleShareApp
        },
        {
          id: 'about',
          icon: Info,
          label: isHindi ? 'हमारे बारे में' : 'About Us',
          type: 'link',
          onClick: () => setShowAbout(true)
        },
        {
          id: 'reset',
          icon: RefreshCcw,
          label: isHindi ? 'ऐप डेटा रीसेट करें' : 'Reset App Data',
          type: 'button',
          onClick: () => {
            if (window.confirm(isHindi ? 'क्या आप वाकई ऐप डेटा रीसेट करना चाहते हैं?' : 'Are you sure you want to reset all data? This will re-show the welcome screen.')) {
              localStorage.clear();
              window.location.reload();
            }
          }
        }
      ]
    }
  ];

  return (
    <div className="p-5 space-y-8 animate-in fade-in duration-500 max-w-2xl mx-auto pb-24">
      <section className="flex items-center gap-4">
        <button 
          onClick={() => navigate(-1)}
          className="p-2 bg-white dark:bg-zinc-900 rounded-xl shadow-sm border border-slate-100 dark:border-zinc-800 text-slate-600 dark:text-zinc-400 active:scale-95 transition-all"
        >
          <ArrowLeft size={20} />
        </button>
        <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{isHindi ? 'सेटिंग्स' : 'Settings'}</h2>
      </section>

      <div className="space-y-8">
        {settingGroups.map((group, idx) => (
          <div key={idx} className="space-y-4">
            <h3 className="text-[10px] font-bold uppercase tracking-[0.2em] text-slate-400 dark:text-zinc-500 ml-2">
              {group.title}
            </h3>
            <div className="bg-white dark:bg-zinc-900 rounded-[2rem] shadow-sm border border-slate-100 dark:border-zinc-800 overflow-hidden divide-y divide-slate-50 dark:divide-zinc-800/50">
              {group.items.map((item) => {
                const Icon = item.icon;
                return (
                  <div 
                    key={item.id} 
                    onClick={item.onClick || null}
                    className="flex items-center justify-between p-5 bg-white dark:bg-zinc-900 active:bg-slate-50 dark:active:bg-zinc-800 transition-colors cursor-pointer group"
                  >
                    <div className="flex items-center gap-4">
                      <div className="w-10 h-10 bg-slate-50 dark:bg-zinc-800 rounded-xl flex items-center justify-center text-saffron-500 group-hover:scale-110 transition-transform shadow-inner">
                        <Icon size={20} />
                      </div>
                      <div className="flex flex-col">
                        <span className="font-bold text-sm text-slate-800 dark:text-slate-100">{item.label}</span>
                        {item.subLabel && <span className="text-[10px] text-saffron-600 font-bold uppercase tracking-widest">{item.subLabel}</span>}
                      </div>
                    </div>
                    
                    {item.type === 'toggle' ? (
                      <button 
                        onClick={(e) => { e.stopPropagation(); item.onChange(); }}
                        className={`w-12 h-6.5 rounded-full transition-all relative ${item.value ? 'bg-saffron-500' : 'bg-slate-200 dark:bg-zinc-700'}`}
                      >
                        <div className={`absolute top-1 w-4.5 h-4.5 rounded-full bg-white transition-all shadow-md ${item.value ? 'left-6.5' : 'left-1'}`} />
                      </button>
                    ) : item.type === 'button' ? (
                      <div className="px-3 py-1 bg-red-50 dark:bg-red-900/20 text-[9px] font-bold text-red-500 uppercase tracking-wider rounded-lg border border-red-100 dark:border-red-900/40">Reset</div>
                    ) : item.type === 'action' ? (
                      <div className="px-3 py-1 bg-saffron-50 dark:bg-saffron-900/20 text-[9px] font-bold text-saffron-600 uppercase tracking-widest rounded-lg border border-saffron-100 dark:border-saffron-900/40">Switch</div>
                    ) : (
                      <ChevronRight size={18} className="text-slate-300" />
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        ))}
      </div>
      
      <div className="pt-10 pb-6 text-center">
        <div className="text-[10px] font-bold text-slate-400 dark:text-zinc-600 uppercase tracking-[0.3em]">Sanskriti version 1.1</div>
        <p className="text-xs text-saffron-600/60 font-medium mt-2">संस्कृति: आरती संग्रह</p>
      </div>

      {/* Notifications Modal */}
      {showNotifModal && (
        <div className="fixed inset-0 z-[400] bg-black/50 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="bg-white dark:bg-zinc-900 w-full max-w-sm rounded-[2rem] p-6 shadow-2xl animate-in zoom-in-95 duration-200">
            <div className="flex justify-between items-center mb-6">
              <div className="flex items-center gap-3 text-saffron-500">
                <Bell size={24} />
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-white">
                  {isHindi ? 'स्मरण समय' : 'Reminder Times'}
                </h3>
              </div>
              <button onClick={() => setShowNotifModal(false)} className="p-2 bg-slate-100 dark:bg-zinc-800 rounded-full text-slate-500">
                <X size={18} />
              </button>
            </div>
            
            <p className="text-sm text-slate-500 dark:text-zinc-400 mb-6 font-medium">
              {isHindi ? 'अपनी दैनिक भक्ति के लिए ४ स्मरण समय तक सेट करें।' : 'Set up to 4 reminder times for your daily devotion.'}
            </p>

            <div className="space-y-4">
              {notifTimes.map((rem) => {
                return (
                  <div 
                    key={rem.id}
                    className={`flex items-center justify-between p-4 rounded-2xl border transition-all ${
                      rem.enabled 
                        ? 'bg-saffron-50 dark:bg-saffron-900/20 border-saffron-200 dark:border-saffron-900/50' 
                        : 'bg-slate-50 dark:bg-zinc-800/50 border-slate-200 dark:border-zinc-800 opacity-60'
                    }`}
                  >
                    <div className="flex flex-col gap-1">
                      <span className="text-[10px] font-extrabold uppercase tracking-widest text-slate-400 dark:text-zinc-500">
                        {rem.label}
                      </span>
                      <input 
                        type="time" 
                        value={rem.time}
                        onChange={(e) => updateNotifSetting(rem.id, { time: e.target.value })}
                        className="bg-transparent text-lg font-bold text-slate-800 dark:text-white outline-none focus:text-saffron-600"
                        disabled={!rem.enabled}
                      />
                    </div>
                    
                    <button 
                      onClick={() => updateNotifSetting(rem.id, { enabled: !rem.enabled })}
                      className={`w-11 h-6 rounded-full transition-all relative ${rem.enabled ? 'bg-saffron-500' : 'bg-slate-300 dark:bg-zinc-700'}`}
                    >
                      <div className={`absolute top-1 w-4 h-4 rounded-full bg-white transition-all shadow-sm ${rem.enabled ? 'left-6' : 'left-1'}`} />
                    </button>
                  </div>
                );
              })}
            </div>
            
            <button 
              onClick={() => setShowNotifModal(false)}
              className="w-full mt-6 py-4 bg-slate-900 dark:bg-white text-white dark:text-slate-900 font-extrabold rounded-2xl active:scale-95 transition-all shadow-lg"
            >
              {isHindi ? 'सेटिंग्स सहेजें' : 'Save Settings'}
            </button>
          </div>
        </div>
      )}

      {/* About Us Modal */}
      {showAbout && (
        <div className="fixed inset-0 z-[400] bg-black/50 backdrop-blur-sm flex items-center justify-center p-5">
          <div className="bg-white dark:bg-zinc-900 w-full max-w-md rounded-[2rem] p-6 shadow-2xl animate-in fade-in zoom-in-95 duration-200">
            <div className="flex justify-between items-start mb-4">
              <h3 className="font-extrabold text-2xl text-slate-800 dark:text-white bg-gradient-to-r from-saffron-500 to-orange-400 bg-clip-text text-transparent">
                {isHindi ? 'संस्कृति के बारे में' : 'About Sanskriti'}
              </h3>
              <button onClick={() => setShowAbout(false)} className="p-2 bg-slate-100 dark:bg-zinc-800 rounded-full text-slate-500 hover:text-slate-800 transition-colors">
                <X size={18} />
              </button>
            </div>
            
            <div className="space-y-4 text-slate-600 dark:text-zinc-400 text-sm leading-relaxed max-h-[60vh] overflow-y-auto pr-2">
              <p>
                {isHindi 
                  ? 'संस्कृति एक आधुनिक देवनागरी भक्ति ऐप है जिसे भारतीय आध्यात्मिक ज्ञान को आपकी उंगलियों तक लाने के लिए डिज़ाइन किया गया है।'
                  : 'Sanskriti is a modern devotional app designed to bring ancient Indian spiritual wisdom to your fingertips.'}
              </p>

              <div className="bg-rose-50 dark:bg-rose-950/20 p-4 rounded-2xl border border-rose-100 dark:border-rose-900/40">
                <p className="font-bold text-rose-600 dark:text-rose-400 mb-1 flex items-center gap-2">
                  <Heart size={14} fill="currentColor" />
                  {isHindi ? 'एक विशेष समर्पण' : 'A Special Dedication'}
                </p>
                <p className="text-xs leading-relaxed text-slate-600 dark:text-zinc-400">
                  {isHindi 
                    ? 'यह ऐप विशेष रूप से मेरी दादी के लिए बनाया गया था, ताकि उनकी दैनिक प्रार्थना बिना किसी बाधा के और आसानी से हो सके। आज, यह सभी के लिए एक उपहार है।'
                    : 'This app was personally crafted for my Dadi (Grandmother), to make her daily prayers effortless and peaceful. Today, it is a gift for everyone.'}
                </p>
              </div>
              
              <div className="bg-orange-50 dark:bg-zinc-800/50 p-4 rounded-2xl border border-orange-100 dark:border-zinc-800">
                <p className="font-bold text-saffron-600 dark:text-saffron-500 mb-2">
                  {isHindi ? 'जल्द ही और आ रहा है! ✨' : 'More Coming Soon! ✨'}
                </p>
                <p className="text-xs">
                  {isHindi
                    ? 'हम ऐप को लगातार अपडेट कर रहे हैं। कई नई सुविधाएँ, अनगिनत नई आरती, और अतिरिक्त भजन बहुत जल्द जोड़े जाएंगे। हमारी यात्रा अभी शुरू हुई है, और हम हर देवता के लिए विशाल शास्त्र ज्ञान लाने के लिए प्रतिबद्ध हैं।'
                    : 'We are constantly updating the app. Many more features, countless new aartis, and additional bhajans will be added very soon. Our journey has just begun, and we are committed to bringing vast scriptural knowledge for every deity.'}
                </p>
              </div>

              <p>
                {isHindi
                  ? 'इस भक्ति यात्रा में हमारा साथ देने के लिए धन्यवाद। हर श्लोक और आरती को ध्यान से चुना गया है ताकि आपके दैनिक जीवन में शांति और दिव्यता आए।'
                  : 'Thank you for joining us on this devotional journey. Every shloka and aarti has been carefully curated to bring peace and divinity into your daily life.'}
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
