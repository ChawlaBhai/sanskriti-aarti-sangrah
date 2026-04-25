import React, { useState } from 'react';
import { usePlayer } from '../context/PlayerContext';
import { useTheme } from '../context/ThemeContext';
import { useFavorites } from '../context/FavoritesContext';
import { useData } from '../context/DataContext';
import { X, ChevronDown, BookOpen, Quote, Info, Tag, Sun, Sparkles, ScrollText, Heart, Share2, Loader2, ArrowLeft, LayoutGrid, Download, Smartphone, CheckCircle } from 'lucide-react';
import { Share } from '@capacitor/share';
import { addContentShortcut } from '../utils/shortcuts';

 export default function AudioPlayer() {
  const { 
    currentTrack, 
    showFullPlayer, 
    setShowFullPlayer,
    setCurrentTrack
  } = usePlayer();
  const { data } = useData();
  const { theme, language, toggleTheme } = useTheme();
  const { isFavorite, toggleFavorite } = useFavorites();
  const [isSharing, setIsSharing] = useState(false);
  const [showWidgetSuccess, setShowWidgetSuccess] = useState(false);
  const [isDownloadingWidget, setIsDownloadingWidget] = useState(false);

  // Recovery logic for shlokas/tracks that might be passed as incomplete objects
  React.useEffect(() => {
    if (data && showFullPlayer && currentTrack && (!currentTrack.text_sanskrit && !currentTrack.lyrics_hindi && !currentTrack.verses && !currentTrack.description)) {
      const allAartis = data.aartis || [];
      const allBhajans = data.bhajans || [];
      const allShlokas = data.shlokas || [];
      const allContent = [...allAartis, ...allBhajans, ...allShlokas];
      
      const fullTrack = allContent.find(t => t.id === currentTrack.id);
      if (fullTrack) {
        setCurrentTrack(fullTrack);
      }
    }
  }, [currentTrack, showFullPlayer, setCurrentTrack, data]);

  // Prevent crashes: ensure currentTrack exists before rendering
  if (!currentTrack || !showFullPlayer) return null;

  const isHindi = language === 'hindi';
  
  // Refined lyrics parsing for mobile
  let rawLyrics = [];
  try {
    if (currentTrack.text_sanskrit) {
      rawLyrics = typeof currentTrack.text_sanskrit === 'string' 
        ? currentTrack.text_sanskrit.split('\n').filter(line => line.trim() !== '')
        : currentTrack.text_sanskrit;
    } else if (currentTrack.lyrics_hindi) {
      rawLyrics = typeof currentTrack.lyrics_hindi === 'string' 
        ? currentTrack.lyrics_hindi.split('\n').filter(line => line.trim() !== '')
        : currentTrack.lyrics_hindi;
    } else if (currentTrack.verses) {
      rawLyrics = currentTrack.verses.map(v => v.text_sanskrit || v.text_hindi).filter(Boolean);
    } else if (currentTrack.lyrics?.hindi) {
      rawLyrics = Array.isArray(currentTrack.lyrics.hindi) 
        ? currentTrack.lyrics.hindi 
        : currentTrack.lyrics.hindi.split('\n').filter(line => line.trim() !== '');
    }
  } catch (e) {
    console.error("Lyrics parse error:", e);
    rawLyrics = ["भक्ति का पाठ लोड हो रहा है..."];
  }

  const isShloka = currentTrack.id.startsWith('shloka');
  const matchedDeity = (data && currentTrack.deity_id) ? data.deities.find(d => d.id === currentTrack.deity_id) : null;

  const handleShare = async () => {
    try {
      setIsSharing(true);
      
      const title = isHindi ? currentTrack.title_hindi : currentTrack.title_english;
      const lyrics = rawLyrics.join('\n');
      
      const shareMessage = `✨ *${title}* ✨\n\n${lyrics}\n\n━━━━━━━━━━━━━━\n🙏 *${title}* & 150+ aartis, 200+ bhajans, and so many shlokas with their meanings and significance can be found at this app *Sanskriti*, download now.`;

      await Share.share({
        title: title,
        text: shareMessage,
        url: 'https://sahajch.vercel.app/sanskriti',
        dialogTitle: isHindi ? 'साझा करें' : 'Share',
      });
    } catch (err) {
      console.error('Share failed', err);
      // Fallback: Copy to clipboard if Share fails
      try {
        const title = isHindi ? currentTrack.title_hindi : currentTrack.title_english;
        const lyrics = rawLyrics.join('\n');
        const shareMessage = `✨ *${title}* ✨\n\n${lyrics}\n\n━━━━━━━━━━━━━━\n🙏 *${title}* & 150+ aartis, 200+ bhajans, and so many shlokas with their meanings and significance can be found at this app *Sanskriti*, download now.\n\nhttps://sahajch.vercel.app/sanskriti`;
        await navigator.clipboard.writeText(shareMessage);
        alert(isHindi ? 'मैसेज कॉपी कर लिया गया है!' : 'Message copied to clipboard!');
      } catch (e) {}
    } finally {
      setIsSharing(false);
    }
  };

  const pinShortcut = async () => {
    console.log('pinShortcut initiated for:', currentTrack.id);
    try {
      setIsDownloadingWidget(true);
      const success = await addContentShortcut(currentTrack, language);
      console.log('addContentShortcut result:', success);
      if (success) {
        setShowWidgetSuccess(true);
        // Auto hide success after 5 seconds
        setTimeout(() => setShowWidgetSuccess(false), 5000);
      }
    } catch (err) {
      console.error('Shortcut failed', err);
      // Show the RAW error from Capacitor/Native code
      const errorMsg = err.message || JSON.stringify(err);
      alert(isHindi ? `विजेट विफल: ${errorMsg}` : `Widget Failed: ${errorMsg}`);
    } finally {
      setIsDownloadingWidget(false);
    }
  };

  return (
    <div className="fixed inset-0 z-[300] bg-white dark:bg-zinc-950 flex flex-col transition-transform duration-500 overflow-y-auto">
      
      {/* Mobile-Friendly Header with Back Button */}
      <div className="flex items-center justify-between p-3.5 border-b border-slate-100 dark:border-zinc-800 bg-white/80 dark:bg-zinc-950/80 backdrop-blur-md sticky top-0 z-[70]">
        <button 
          onClick={() => setShowFullPlayer(false)} 
          className="flex items-center gap-1 p-2 text-slate-600 dark:text-zinc-400 active:scale-90 transition-all bg-slate-50 dark:bg-zinc-900 rounded-xl"
        >
          <ArrowLeft size={24} />
          <span className="text-[10px] font-bold uppercase tracking-widest hidden sm:inline">{isHindi ? 'वापस' : 'Back'}</span>
        </button>
        <div className="text-center overflow-hidden flex-1">
          <h2 className="text-[10px] font-extrabold uppercase tracking-[0.2em] text-saffron-600 truncate px-4">
            {isShloka ? (isHindi ? 'पवित्र श्लोक' : 'Sacred Shloka') : (isHindi ? 'भक्ति पाठ' : 'Devotional Text')}
          </h2>
        </div>
        <button onClick={() => setShowFullPlayer(false)} className="p-2 text-slate-400 active:scale-90 transition-transform">
          <X size={20} />
        </button>
      </div>

      <div className="flex-1 overflow-y-auto px-5 py-6 sm:py-10 hide-scrollbar" id="sanskriti-share-card">
        <div className="text-center mb-8">
          <h1 className="text-3xl sm:text-5xl font-extrabold text-slate-900 dark:text-white mb-3 px-4 leading-tight">
            {isHindi ? currentTrack.title_hindi : currentTrack.title_english}
          </h1>
          {!isHindi && currentTrack.title_hindi && (
            <p className="text-xl font-bold text-saffron-600/80 mb-6">{currentTrack.title_hindi}</p>
          )}
          
          <div className="flex items-center justify-center gap-4 mt-6">
            <button 
              onClick={() => toggleFavorite(currentTrack.id)}
              className={`flex flex-col items-center gap-1 p-3 rounded-2xl shadow-sm active:scale-95 transition-all ${isFavorite(currentTrack.id) ? 'text-rose-500 bg-rose-50 dark:bg-rose-950/30' : 'text-slate-400 bg-slate-50 dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800'}`}
              title={isHindi ? "पसंदीदा" : "Favorite"}
            >
              <Heart size={22} fill={isFavorite(currentTrack.id) ? "currentColor" : "none"} />
              <span className="text-[9px] font-bold uppercase tracking-widest">{isHindi ? 'पसंदीदा' : 'Save'}</span>
            </button>

            <button 
              onClick={handleShare}
              disabled={isSharing}
              className="flex flex-col items-center gap-1 p-3 text-saffron-600 bg-saffron-50 dark:bg-saffron-950/30 border border-saffron-100 dark:border-saffron-900/30 rounded-2xl shadow-sm active:scale-95 transition-all"
              title={isHindi ? "साझा करें" : "Share"}
            >
              {isSharing ? <Loader2 size={22} className="animate-spin" /> : <Share2 size={22} />}
              <span className="text-[9px] font-bold uppercase tracking-widest">{isHindi ? 'साझा करें' : 'Share'}</span>
            </button>

            <button 
              onClick={pinShortcut}
              disabled={isDownloadingWidget}
              className={`flex flex-col items-center gap-1 p-3 rounded-2xl shadow-sm active:scale-95 transition-all ${isDownloadingWidget ? 'opacity-50 cursor-not-allowed' : 'text-amber-600 bg-amber-50 dark:bg-amber-950/30 border border-amber-100 dark:border-amber-900/30'}`}
              title={isHindi ? "विजेट" : "Widget"}
            >
              {isDownloadingWidget ? <Loader2 size={22} className="animate-spin" /> : <LayoutGrid size={22} />}
              <span className="text-[9px] font-bold uppercase tracking-widest">{isHindi ? 'विजेट' : 'Widget'}</span>
            </button>
          </div>
        </div>

        <div className="max-w-2xl mx-auto space-y-10">
          {/* Main Content - Improved Leading and Spacing */}
          <section className="space-y-6">
            <div className="flex items-center gap-2 text-slate-300 dark:text-zinc-600 mb-2 justify-center">
              <span className="h-px bg-slate-100 dark:bg-zinc-800 flex-1"></span>
              <Quote size={18} className="shrink-0" />
              <span className="h-px bg-slate-100 dark:bg-zinc-800 flex-1"></span>
            </div>
            
            <div className="space-y-6 sm:space-y-8">
              {rawLyrics.length > 0 ? (
                rawLyrics.map((line, idx) => (
                  <p key={idx} className="text-xl sm:text-2xl font-bold text-center text-slate-800 dark:text-slate-200 leading-relaxed px-2">
                    {line}
                  </p>
                ))
              ) : (
                <div className="py-12 text-center text-slate-400">
                   <p className="text-base italic">Content Details Briefly Unavailable</p>
                </div>
              )}
              
              {/* Added Transliteration for Shlokas */}
              {isShloka && currentTrack.text_transliteration && (
                <div className="mt-4 p-4 bg-slate-50 dark:bg-zinc-900 rounded-2xl border border-slate-100 dark:border-zinc-800 text-center">
                  <p className="text-sm font-medium text-slate-500 dark:text-zinc-400 italic leading-relaxed">
                    {currentTrack.text_transliteration}
                  </p>
                </div>
              )}
            </div>

            <div className="flex items-center gap-2 text-slate-300 dark:text-zinc-600 mt-2 justify-center">
              <span className="h-px bg-slate-100 dark:bg-zinc-800 flex-1"></span>
              <BookOpen size={16} className="shrink-0" />
              <span className="h-px bg-slate-100 dark:bg-zinc-800 flex-1"></span>
            </div>
          </section>

          {/* Meaning Section - Modern Padded Block */}
          <section className="bg-gradient-to-br from-orange-50 to-white dark:from-zinc-900 dark:to-zinc-950 rounded-[2rem] p-6 sm:p-8 border border-orange-100 dark:border-zinc-800/50 shadow-inner">
            <div className="flex items-center gap-2.5 text-saffron-600 font-bold text-[10px] uppercase tracking-widest mb-5">
              <Info size={16} />
              <span>{isHindi ? 'अर्थ और महत्व' : 'Meaning & Insights'}</span>
            </div>
            
            <div className="space-y-5">
              {/* Primary Translation */}
              <p className="text-lg text-slate-700 dark:text-zinc-300 leading-relaxed font-semibold antialiased">
                {isHindi ? 
                  (currentTrack.translation_hindi || currentTrack.meaning_summary || currentTrack.meaning_deep || 'भक्ति का मार्ग शांति और शक्ति प्रदान करता है।') : 
                  (currentTrack.translation_english || currentTrack.meaning_summary || currentTrack.meaning_deep || 'This sacred content is a path to spiritual inner strength and clarity.')
                }
              </p>
              
              {/* Word by Word for Shlokas */}
              {isShloka && currentTrack.word_by_word && (
                <div className="pt-4 mt-2 border-t border-orange-200/40 dark:border-zinc-800 space-y-3">
                  <div className="text-xs font-bold text-saffron-600 uppercase tracking-widest">{isHindi ? 'शब्दार्थ' : 'Word by Word'}</div>
                  <div className="flex flex-wrap gap-2">
                    {Array.isArray(currentTrack.word_by_word) ? (
                      currentTrack.word_by_word.map((item, i) => (
                        <div key={i} className="bg-white dark:bg-zinc-900 px-3 py-2 rounded-xl border border-orange-100 dark:border-zinc-800 shadow-sm">
                          <p className="text-sm font-bold text-slate-800 dark:text-slate-200">{item.word}</p>
                          <p className="text-[10px] text-slate-500 italic mt-0.5">{item.meaning || item.translation}</p>
                        </div>
                      ))
                    ) : (
                      <p className="text-sm font-medium text-slate-600 dark:text-zinc-400 leading-relaxed">
                        {currentTrack.word_by_word}
                      </p>
                    )}
                  </div>
                </div>
              )}
              
              {/* Deep Meaning for Shlokas */}
              {isShloka && currentTrack.meaning_deep && (
                <div className="pt-4 mt-2 border-t border-orange-200/40 dark:border-zinc-800 space-y-2">
                  <div className="text-xs font-bold text-saffron-600 uppercase tracking-widest">{isHindi ? 'गहरा अर्थ' : 'Deep Meaning'}</div>
                  <p className="text-sm text-slate-600 dark:text-zinc-400 leading-relaxed italic">
                    {currentTrack.meaning_deep}
                  </p>
                </div>
              )}

              {/* Source/Recitation Guide */}
              {isShloka && currentTrack.source && (
                 <div className="flex items-center gap-2 mt-4 pt-4 border-t border-orange-200/40 dark:border-zinc-800">
                    <BookOpen size={14} className="text-orange-400" />
                    <span className="text-xs font-bold text-slate-500">
                      Source: <span className="text-slate-700 dark:text-zinc-300">
                        {typeof currentTrack.source === 'object' ? 
                          `${currentTrack.source.text}${currentTrack.source.chapter ? ` (Ch ${currentTrack.source.chapter})` : ''}` : 
                          currentTrack.source}
                      </span>
                    </span>
                 </div>
              )}
              
              {(currentTrack.mythology_context || currentTrack.mythology?.significance) && (
                <div className="pt-5 border-t border-orange-200/40 dark:border-zinc-800">
                  <p className="text-xs text-slate-500 dark:text-zinc-400 font-medium italic leading-relaxed opacity-80">
                    {isHindi ? 
                       (currentTrack.mythology_context || currentTrack.mythology?.significance_hindi || currentTrack.mythology?.significance) : 
                       (currentTrack.mythology_context || currentTrack.mythology?.significance)
                    }
                  </p>
                </div>
              )}
            </div>
          </section>

          {/* Deep Deity Knowledge Base */}
          {matchedDeity && (
            <section className="bg-white dark:bg-zinc-900 rounded-[2rem] p-6 sm:p-8 border border-slate-100 dark:border-zinc-800 shadow-sm space-y-6">
              <div className="flex items-center gap-2.5 text-slate-400 dark:text-zinc-500 font-bold text-[10px] uppercase tracking-widest mb-2 border-b border-slate-100 dark:border-zinc-800 pb-4">
                <Sparkles size={16} className="text-saffron-500" />
                <span>{isHindi ? 'दिव्य ज्ञान' : 'Divine Knowledge'}</span>
              </div>

              {matchedDeity.mythology?.origin_story && (
                <div className="space-y-2">
                  <div className="flex items-center gap-2 text-slate-800 dark:text-zinc-200 font-bold text-sm">
                    <ScrollText size={14} className="text-orange-400" />
                    {isHindi ? 'उत्पत्ति और कथा' : 'Origin Story'}
                  </div>
                  <p className="text-xs sm:text-sm text-slate-500 dark:text-zinc-400 leading-relaxed">
                    {matchedDeity.mythology.origin_story}
                  </p>
                </div>
              )}

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-4 border-t border-slate-50 dark:border-zinc-800/50">
                {matchedDeity.worship?.best_time && (
                  <div className="bg-orange-50/50 dark:bg-zinc-950/50 p-4 rounded-2xl">
                    <div className="flex items-center gap-2 text-slate-700 dark:text-zinc-300 font-bold text-xs mb-1">
                      <Sun size={14} className="text-saffron-500" />
                      {isHindi ? 'प्रार्थना का समय' : 'Best Time to Pray'}
                    </div>
                    <p className="text-[10px] sm:text-xs text-slate-500 dark:text-zinc-500 font-medium">
                      {matchedDeity.worship.best_time}
                    </p>
                  </div>
                )}
                
                {matchedDeity.worship?.festivals && matchedDeity.worship.festivals.length > 0 && (
                  <div className="bg-orange-50/50 dark:bg-zinc-950/50 p-4 rounded-2xl">
                    <div className="flex items-center gap-2 text-slate-700 dark:text-zinc-300 font-bold text-xs mb-1">
                      <Heart size={14} className="text-rose-400" />
                      {isHindi ? 'प्रमुख त्योहार' : 'Sacred Festivals'}
                    </div>
                    <p className="text-[10px] sm:text-xs text-slate-500 dark:text-zinc-500 font-medium">
                      {matchedDeity.worship.festivals.join(' • ')}
                    </p>
                  </div>
                )}
              </div>
            </section>
          )}

          {/* Quick Info Labels */}
          <div className="flex flex-wrap justify-center gap-2.5 pb-12">
             {currentTrack.deity_name && (
               <div className="flex items-center gap-2 px-4 py-2 bg-slate-50 dark:bg-zinc-800/50 rounded-2xl text-[10px] sm:text-xs font-bold text-slate-500 dark:text-zinc-400 border border-slate-100 dark:border-zinc-800 transition-colors">
                 <div className="w-1.5 h-1.5 rounded-full bg-saffron-500" />
                 {currentTrack.deity_name}
               </div>
             )}
             <div className="flex items-center gap-2 px-4 py-2 bg-slate-50 dark:bg-zinc-800/50 rounded-2xl text-[10px] sm:text-xs font-bold text-slate-500 dark:text-zinc-400 border border-slate-100 dark:border-zinc-800 uppercase tracking-[0.1em]">
               <Tag size={12} className="text-orange-400" />
               {currentTrack.category?.replace('_', ' ') || 'Divine'}
             </div>
          </div>
        </div>
      </div>

      {/* Widget Success Popup */}
      {showWidgetSuccess && (
        <div className="fixed bottom-24 left-4 right-4 z-[400] bg-zinc-900 dark:bg-white text-white dark:text-zinc-900 px-5 py-4 rounded-[1.5rem] shadow-2xl flex items-center justify-between gap-4 animate-in slide-in-from-bottom-5 duration-300">
          <div className="flex items-center gap-3">
             <div className="w-8 h-8 bg-saffron-500 rounded-full flex items-center justify-center text-white shrink-0">
                <CheckCircle size={18} />
             </div>
             <p className="text-xs font-bold leading-tight">
               {isHindi ? 'विजेट बन गया है, अब इसे अपनी होमस्क्रीन पर जोड़ें!' : 'Widget is created, add it on your homescreen!'}
             </p>
          </div>
          <button onClick={() => setShowWidgetSuccess(false)} className="p-1 opacity-50 hover:opacity-100 transition-opacity">
            <X size={16} />
          </button>
        </div>
      )}
    </div>
  );
}
