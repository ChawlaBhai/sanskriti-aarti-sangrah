import React, { useState } from 'react';
import { usePlayer } from '../context/PlayerContext';
import { useTheme } from '../context/ThemeContext';
import { useData } from '../context/DataContext';
import { Search, BookOpen, ChevronRight, Quote, Filter } from 'lucide-react';

export default function Shlokas() {
  const [search, setSearch] = useState('');
  const { data, loading } = useData();
  const { openTrack } = usePlayer();
  const { language } = useTheme();
  
  const isHindi = language === 'hindi';

  if (loading || !data) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <div className="w-12 h-12 border-4 border-saffron-500/20 border-t-saffron-500 rounded-full animate-spin"></div>
        <p className="text-sm font-bold text-slate-400 animate-pulse uppercase tracking-widest">{isHindi ? 'श्लोक लोड हो रहे हैं...' : 'Loading Sacred Shlokas...'}</p>
      </div>
    );
  }
  const { shlokas } = data;
  
  const filteredShlokas = shlokas.filter(shloka => 
    shloka.title_hindi.toLowerCase().includes(search.toLowerCase()) ||
    (shloka.title_english && shloka.title_english.toLowerCase().includes(search.toLowerCase()))
  );

  return (
    <div className="p-5 sm:p-8 space-y-8 animate-in fade-in duration-500 max-w-2xl mx-auto pb-24">
      <section className="space-y-1">
        <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{isHindi ? 'पवित्र श्लोक' : 'Sacred Shlokas'}</h2>
        <p className="text-slate-500 dark:text-zinc-400 font-bold uppercase tracking-widest text-[10px] sm:text-xs">
          {isHindi ? 'अमर संस्कृत ज्ञान' : 'TIMELESS SANSKRIT WISDOM'}
        </p>
      </section>

      {/* Modern Search Bar - Mobile Friendly */}
      <div className="relative group">
        <div className="absolute inset-y-0 left-5 flex items-center text-slate-400 dark:text-zinc-500 group-focus-within:text-saffron-500 transition-colors">
          <Search size={20} />
        </div>
        <input 
          type="text"
          placeholder={isHindi ? "श्लोक खोजें..." : "Search Shlokas..."}
          className="w-full pl-14 pr-6 py-4.5 bg-white dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800 rounded-[1.5rem] sm:rounded-3xl shadow-sm outline-none focus:ring-4 focus:ring-saffron-500/10 focus:border-saffron-500/50 transition-all font-semibold text-slate-800 dark:text-white dark:placeholder:text-zinc-600 text-sm sm:text-base"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <div className="absolute inset-y-0 right-5 flex items-center text-slate-300 pointer-events-none">
          <Filter size={18} />
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:gap-6">
        {filteredShlokas.length > 0 ? filteredShlokas.map((shloka) => (
          <div 
            key={shloka.id} 
            onClick={() => openTrack(shloka)}
            className="group cursor-pointer flex items-center gap-4 bg-white dark:bg-zinc-900 rounded-[1.5rem] sm:rounded-[2.5rem] p-5 sm:p-6 shadow-sm border border-slate-100 dark:border-zinc-800 active:scale-[0.98] transition-all hover:shadow-xl hover:shadow-orange-500/5"
          >
            <div className="w-12 h-12 sm:w-14 sm:h-14 shrink-0 rounded-2xl bg-orange-50/80 dark:bg-zinc-800 flex items-center justify-center text-orange-500 shadow-inner group-hover:scale-110 transition-transform">
              <BookOpen size={24} />
            </div>
            <div className="flex-1 min-w-0 pr-2">
              <h4 className="font-extrabold text-sm sm:text-lg text-slate-800 dark:text-slate-100 leading-tight">
                {isHindi ? shloka.title_hindi : (shloka.title_english || shloka.title_hindi)}
              </h4>
              <p className="text-[10px] sm:text-xs text-slate-400 font-bold uppercase tracking-widest mt-1">
                 {shloka.category?.replace('_', ' ')}
              </p>
            </div>
            <div className="text-slate-200 group-hover:text-amber-400 transition-colors">
              <Quote size={20} />
            </div>
          </div>
        )) : (
          <div className="py-20 text-center space-y-4">
             <div className="text-5xl opacity-40">📜</div>
             <p className="text-slate-400 font-bold uppercase tracking-widest text-xs">
               {isHindi ? 'कोई श्लोक नहीं मिला' : 'NO SHLOKAS FOUND'}
             </p>
          </div>
        )}
      </div>

      <div className="mt-8 p-4 bg-orange-50 dark:bg-zinc-800/50 rounded-2xl border border-orange-100 dark:border-zinc-800 text-center">
        <p className="text-xs sm:text-sm font-bold text-saffron-600 dark:text-saffron-500">
          {isHindi ? 'अधिक दिव्य श्लोक जल्द ही जोड़े जाएंगे। जुड़े रहें!' : 'More divine shlokas will be added soon. Stay tuned!'}
        </p>
      </div>
    </div>
  );
}
