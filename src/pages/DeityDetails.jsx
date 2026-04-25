import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { usePlayer } from '../context/PlayerContext';
import { useTheme } from '../context/ThemeContext';
import { useData } from '../context/DataContext';
import { getDeityIcon } from '../components/Icons';
import { ArrowLeft, ChevronRight, BookOpen } from 'lucide-react';

export default function DeityDetails() {
  const { id: deityId } = useParams();
  const navigate = useNavigate();
  const { data, loading } = useData();
  const { openTrack } = usePlayer();
  const { language } = useTheme();
  
  if (loading || !data) return null;

  const isHindi = language === 'hindi';
  const deity = data.deities?.find(d => d.id === deityId);
  const aartis = data.aartis?.filter(a => a.deity_id === deityId) || [];
  const bhajans = data.bhajans?.filter(b => b.deity_id === deityId) || [];

  if (!deity) return (
    <div className="flex flex-col items-center justify-center h-[70vh] p-8 space-y-4">
      <div className="text-6xl">🕉️</div>
      <p className="text-slate-500 font-bold uppercase tracking-widest">{isHindi ? 'देवता नहीं मिले' : 'Deity not found'}</p>
      <button onClick={() => navigate(-1)} className="text-saffron-600 font-extrabold flex items-center gap-2">
        <ArrowLeft size={18} /> {isHindi ? 'वापस जाएं' : 'GO BACK'}
      </button>
    </div>
  );

  return (
    <div className="animate-in fade-in duration-500 max-w-2xl mx-auto">
      {/* Hero Header - Immersive & Premium */}
      <div className="relative h-64 sm:h-80 w-full overflow-hidden">
        <div className="absolute inset-0 bg-gradient-to-b from-saffron-500/20 to-orange-50 dark:to-zinc-950 z-0"></div>
        <button 
          onClick={() => navigate(-1)}
          className="absolute top-6 left-6 z-20 w-10 h-10 rounded-full bg-white/80 dark:bg-zinc-900/80 shadow-lg flex items-center justify-center backdrop-blur-md text-slate-800 dark:text-white active:scale-90 transition-transform"
        >
          <ArrowLeft size={20} />
        </button>
        
        <div className="absolute inset-0 flex flex-col items-center justify-center z-10 p-6 pt-12">
          <div className="w-16 h-16 sm:w-28 sm:h-28 rounded-[1.5rem] sm:rounded-[2rem] bg-white dark:bg-zinc-900 shadow-xl flex items-center justify-center text-saffron-500 mb-3 border border-slate-100 dark:border-zinc-800 animate-in zoom-in-50 duration-700">
            {getDeityIcon(deity.id, { size: 36 })}
          </div>
          <h1 className="text-2xl sm:text-4xl font-extrabold tracking-tight text-center text-slate-900 dark:text-white">
            {isHindi ? deity.name_hindi : deity.name_english}
          </h1>
          <p className="text-saffron-600 font-extrabold text-[10px] sm:text-xs uppercase tracking-[0.3em] mt-2">
            {isHindi ? 'पवित्र संग्रह' : 'Divine Collection'}
          </p>
        </div>
      </div>

      <div className="px-5 sm:px-8 -mt-6 relative z-20 space-y-8 pb-20">
        {/* Content Lists */}
        <section className="space-y-4">
          <div className="flex items-center justify-between border-b border-slate-100 dark:border-zinc-900 pb-2">
            <h3 className="text-lg font-extrabold">{isHindi ? 'आरती' : 'Aartis'}</h3>
            <span className="text-[10px] font-bold text-slate-400 bg-slate-50 dark:bg-zinc-900 px-3 py-1 rounded-full">{aartis.length}</span>
          </div>
          
          <div className="space-y-3">
            {aartis.length > 0 ? aartis.map(aarti => (
              <div 
                key={aarti.id} 
                onClick={() => openTrack(aarti)}
                className="group w-full bg-white dark:bg-zinc-900 p-4 sm:p-5 rounded-[1.5rem] flex items-center gap-4 transition-all active:scale-[0.98] border border-slate-100 dark:border-zinc-800 shadow-sm"
              >
                <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-orange-50 dark:bg-zinc-800 flex items-center justify-center text-orange-500 shrink-0 shadow-inner">
                  <BookOpen size={20} />
                </div>
                <div className="flex-1 text-left min-w-0">
                  <h4 className="font-extrabold text-sm sm:text-base text-slate-800 dark:text-slate-100 truncate">{isHindi ? aarti.title_hindi : aarti.title_english}</h4>
                  <p className="text-[10px] text-slate-400 font-bold uppercase tracking-widest">{aarti.category}</p>
                </div>
                <ChevronRight size={18} className="text-slate-300 transform group-active:translate-x-1 transition-transform" />
              </div>
            )) : (
              <div className="py-10 text-center">
                <p className="text-xs text-slate-400 font-bold uppercase tracking-widest">{isHindi ? 'कोई आरती नहीं मिली' : 'No Aartis found'}</p>
              </div>
            )}
          </div>
        </section>

        {bhajans.length > 0 && (
          <section className="space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 dark:border-zinc-900 pb-2">
              <h3 className="text-lg font-extrabold">{isHindi ? 'भजन' : 'Bhajans'}</h3>
              <span className="text-[10px] font-bold text-slate-400 bg-slate-50 dark:bg-zinc-900 px-3 py-1 rounded-full">{bhajans.length}</span>
            </div>
            
            <div className="space-y-3">
              {bhajans.map(bhajan => (
                <div 
                  key={bhajan.id} 
                  onClick={() => openTrack(bhajan)}
                  className="group w-full bg-white dark:bg-zinc-900 p-4 sm:p-5 rounded-[1.5rem] flex items-center gap-4 transition-all active:scale-[0.98] border border-slate-100 dark:border-zinc-800 shadow-sm"
                >
                  <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-amber-50 dark:bg-zinc-800 flex items-center justify-center text-amber-500 shrink-0 shadow-inner">
                    <BookOpen size={20} />
                  </div>
                  <div className="flex-1 text-left min-w-0">
                    <h4 className="font-extrabold text-sm sm:text-base text-slate-800 dark:text-slate-100 truncate">{isHindi ? bhajan.title_hindi : bhajan.title_english}</h4>
                    <p className="text-[10px] text-slate-400 font-bold uppercase tracking-widest">{bhajan.singer_versions?.[0]?.artist || 'Traditional'}</p>
                  </div>
                  <ChevronRight size={18} className="text-slate-300 transform group-active:translate-x-1 transition-transform" />
                </div>
              ))}
            </div>
          </section>
        )}

        <div className="mt-8 p-4 bg-orange-50 dark:bg-zinc-800/50 rounded-2xl border border-orange-100 dark:border-zinc-800 text-center">
          <p className="text-xs sm:text-sm font-bold text-saffron-600 dark:text-saffron-500">
            {isHindi ? `हम ${deity.name_hindi} के लिए और भी आरती, भजन और श्लोक जल्द ही जोड़ेंगे। जुड़े रहें!` : `More aartis, bhajans, and shlokas for ${deity.name_english} will be added soon. Stay tuned!`}
          </p>
        </div>
      </div>
    </div>
  );
}
