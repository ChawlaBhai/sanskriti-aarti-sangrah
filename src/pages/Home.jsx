import React, { useState } from 'react';
import { getDeityIcon, TempleIcon } from '../components/Icons';
import { Link } from 'react-router-dom';
import { usePlayer } from '../context/PlayerContext';
import { useTheme } from '../context/ThemeContext';
import { useData } from '../context/DataContext';
import { ArrowRight, Quote, BookOpen, ChevronRight, Search } from 'lucide-react';

export default function Home() {
  const [searchQuery, setSearchQuery] = useState('');
  const { data, loading } = useData();
  const { recentTracks, openTrack } = usePlayer();
  const { language } = useTheme();
  
  if (loading || !data) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <div className="w-12 h-12 border-4 border-saffron-500/20 border-t-saffron-500 rounded-full animate-spin"></div>
        <p className="text-sm font-bold text-slate-400 animate-pulse uppercase tracking-widest">Divine Knowledge Loading...</p>
      </div>
    );
  }

  const { metadata, deities, aartis, bhajans, shlokas } = data;
  
  const isHindi = language === 'hindi';
  const topDeities = deities.slice(0, 4);

  // Day-wise God logic
  const daysMap = {
    0: 'deity_surya',     // Sunday
    1: 'deity_shiva',     // Monday
    2: 'deity_hanuman',   // Tuesday
    3: 'deity_ganesha',   // Wednesday
    4: 'deity_vishnu',    // Thursday
    5: 'deity_durga',     // Friday
    6: 'deity_shani'      // Saturday
  };
  const todayGodId = `deity_${new Date().toLocaleDateString('en-US', { weekday: 'long' }).toLowerCase()}`; // Not reliable for translations, using index is better
  const currentDayIndex = new Date().getDay();
  const dailyDeityId = daysMap[currentDayIndex];
  const dailyDeity = deities.find(d => d.id === dailyDeityId) || deities[0];
  const dailyAarti = aartis.find(a => a.deity_id === dailyDeityId) || aartis[0];

  const searchResults = searchQuery.trim() === '' ? [] : [...aartis, ...bhajans].filter(track => 
    track.title_hindi.toLowerCase().includes(searchQuery.toLowerCase()) || 
    (track.title_english && track.title_english.toLowerCase().includes(searchQuery.toLowerCase()))
  );

  return (
    <div className="p-4 sm:p-6 space-y-8 animate-in fade-in duration-500 max-w-2xl mx-auto pb-24">
      <section className="space-y-0.5 pt-2">
        <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{isHindi ? 'नमस्ते' : 'Namaste'}</h2>
        <p className="text-slate-500 dark:text-zinc-400 font-medium text-xs sm:text-sm">
          {isHindi ? `शांति की तलाश में ${metadata?.statistics?.total_aartis || 0}+ आरतियों के साथ` : `Find peace with ${metadata?.statistics?.total_aartis || 0}+ Aartis`}
        </p>
      </section>

      {/* Modern Search Bar */}
      <div className="relative group">
        <div className="absolute inset-y-0 left-5 flex items-center text-slate-400 dark:text-zinc-500 group-focus-within:text-saffron-500 transition-colors">
          <Search size={20} />
        </div>
        <input 
          type="text"
          placeholder={isHindi ? "आरती या भजन खोजें..." : "Search Aartis & Bhajans..."}
          className="w-full pl-14 pr-6 py-4.5 bg-white dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800 rounded-[1.5rem] sm:rounded-3xl shadow-sm outline-none focus:ring-4 focus:ring-saffron-500/10 focus:border-saffron-500/50 transition-all font-semibold text-slate-800 dark:text-white dark:placeholder:text-zinc-600 text-sm sm:text-base"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />
        {searchQuery && (
          <div className="absolute right-4 top-1/2 -translate-y-1/2 bg-slate-100 dark:bg-zinc-800 text-[10px] sm:text-xs font-bold px-2 py-1 rounded text-slate-500">
            {searchResults.length}
          </div>
        )}
      </div>

      {searchQuery.trim() !== '' ? (
        /* Search Results View */
        <section className="space-y-4 animate-in fade-in slide-in-from-bottom-4 duration-300">
          <h3 className="text-lg font-extrabold flex items-center gap-2 px-1">
             <span className="w-1.5 h-6 bg-saffron-500 rounded-full"></span>
             {isHindi ? 'खोज परिणाम' : 'Search Results'}
          </h3>
          <div className="grid grid-cols-1 gap-3 sm:gap-4">
             {searchResults.length > 0 ? searchResults.map(track => (
                <div 
                  key={track.id} 
                  onClick={() => { openTrack(track); setSearchQuery(''); }}
                  className="cursor-pointer group flex items-center gap-4 bg-white dark:bg-zinc-900 rounded-[1.5rem] sm:rounded-[2rem] p-4 sm:p-5 shadow-sm border border-slate-100 dark:border-zinc-800 active:scale-[0.98] transition-all"
                >
                  <div className={`w-10 h-10 sm:w-12 sm:h-12 shrink-0 rounded-xl flex items-center justify-center shadow-inner ${track.id.startsWith('aarti') ? 'bg-orange-50 dark:bg-zinc-800 text-orange-500' : 'bg-amber-50 dark:bg-zinc-800 text-amber-500'}`}>
                    <BookOpen size={20} />
                  </div>
                  <div className="flex-1 min-w-0 pr-2">
                    <h4 className="font-extrabold text-sm sm:text-base text-slate-800 dark:text-slate-100 truncate">
                      {isHindi ? track.title_hindi : (track.title_english || track.title_hindi)}
                    </h4>
                    <p className="text-[9px] sm:text-[10px] text-slate-400 font-bold uppercase tracking-widest mt-0.5">
                       {track.id.startsWith('aarti') ? (isHindi ? 'आरती' : 'AARTI') : (isHindi ? 'भजन' : 'BHAJAN')} • {track.deity_name}
                    </p>
                  </div>
                  <ChevronRight size={18} className="text-slate-300 group-hover:text-saffron-500 transition-colors" />
                </div>
             )) : (
                <div className="py-12 text-center text-slate-400 bg-white dark:bg-zinc-900 rounded-[2rem] border border-slate-100 dark:border-zinc-800 border-dashed">
                   <p className="text-sm font-bold">{isHindi ? 'कोई परिणाम नहीं मिला' : 'No results found'}</p>
                </div>
             )}
          </div>
        </section>
      ) : (
        /* Regular Home View */
        <>
          {/* Featured Hero Banner - Dynamic Daily Deity */}
          <section className="relative h-40 sm:h-56 rounded-[1.5rem] sm:rounded-[2.5rem] overflow-hidden shadow-2xl shadow-orange-500/10 group">
            <img 
              src="/assets/mandir_placeholder.png" 
              alt="Temple" 
              className="absolute inset-0 w-full h-full object-cover transition-transform duration-[2s] group-hover:scale-105"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/90 via-black/30 to-transparent flex flex-col justify-end p-5 sm:p-8 text-white">
              <span className="text-[8px] sm:text-[10px] font-bold uppercase tracking-[0.2em] bg-saffron-500/90 text-white px-3 py-1 rounded-full w-fit mb-2">
                {isHindi ? 'आज की आरती' : 'Daily Ritual'}
              </span>
              <h3 className="text-lg sm:text-3xl font-extrabold mb-0.5">
                {isHindi ? dailyAarti.title_hindi : (dailyAarti.title_english || dailyAarti.title_hindi)}
              </h3>
              <p className="text-xs text-white/70 mb-2 font-medium">
                {isHindi ? `${new Date().toLocaleDateString('hi-IN', { weekday: 'long' })} विशेष` : `${new Date().toLocaleDateString('en-US', { weekday: 'long' })} Special`}
              </p>
              <button onClick={() => openTrack(dailyAarti)} className="bg-white/10 backdrop-blur-md border border-white/20 text-white px-6 sm:px-8 py-2 sm:py-3 rounded-xl sm:rounded-2xl font-extrabold text-[10px] sm:text-xs w-fit active:scale-95 transition-all mt-1 group-hover:bg-white group-hover:text-orange-600">
                <span className="flex items-center gap-2">
                  {isHindi ? 'पढ़ें' : 'READ NOW'} 
                  <ArrowRight size={12} className="sm:size-14" />
                </span>
              </button>
            </div>
          </section>

          {/* Sacred Deities Scroll */}
          <section className="space-y-4">
            <div className="flex items-center justify-between px-1">
              <h3 className="text-lg sm:text-xl font-extrabold flex items-center gap-2">
                <span className="w-1.5 h-6 bg-saffron-500 rounded-full"></span>
                {isHindi ? 'पवित्र देव' : 'Divine Deities'}
              </h3>
              <Link to="/categories" className="text-saffron-600 text-[10px] sm:text-xs font-bold uppercase tracking-widest bg-saffron-50 dark:bg-zinc-800 px-3 py-1.5 rounded-full">All</Link>
            </div>
            <div className="flex gap-4 sm:gap-6 overflow-x-auto pb-2 snap-x hide-scrollbar -mx-4 px-4 sm:mx-0 sm:px-0">
              {topDeities.map((deity) => (
                <Link 
                  key={deity.id} 
                  to={`/deity/${deity.id}`}
                  className="snap-start flex-shrink-0 flex flex-col items-center gap-2 w-16 sm:w-20"
                >
                  <div className="w-14 h-14 sm:w-20 sm:h-20 rounded-2xl sm:rounded-[2rem] bg-white dark:bg-zinc-900 shadow-sm flex items-center justify-center text-saffron-500 border border-slate-100 dark:border-zinc-800 active:scale-95 transition-all shadow-inner">
                    {getDeityIcon(deity.id, { size: 28 })}
                  </div>
                  <span className="text-[9px] sm:text-[11px] font-extrabold text-center line-clamp-1 uppercase tracking-widest text-slate-500 dark:text-zinc-400">{isHindi ? deity.name_hindi : deity.name_english}</span>
                </Link>
              ))}
            </div>
          </section>

          {/* Shloka Library - Compact List */}
          <section className="space-y-4">
            <div className="flex items-center justify-between px-1">
              <h3 className="text-lg sm:text-xl font-extrabold flex items-center gap-2">
                <span className="w-1.5 h-6 bg-orange-500 rounded-full"></span>
                {isHindi ? 'पवित्र श्लोक' : 'Sacred Shlokas'}
              </h3>
              <Link to="/shlokas" className="text-orange-600 text-[10px] sm:text-xs font-bold uppercase tracking-widest px-1">Explore</Link>
            </div>
            <div className="grid grid-cols-1 gap-3 sm:gap-4">
              {shlokas.slice(0, 3).map(shloka => (
                <div 
                  key={shloka.id} 
                  onClick={() => openTrack(shloka)} 
                  className="cursor-pointer group flex items-center gap-4 bg-white dark:bg-zinc-900 rounded-2xl sm:rounded-[2rem] p-4 sm:p-5 shadow-sm border border-slate-100 dark:border-zinc-800 active:scale-[0.98] transition-all shadow-inner"
                >
                  <div className="w-10 h-10 sm:w-12 sm:h-12 shrink-0 rounded-xl bg-slate-50 dark:bg-zinc-800 flex items-center justify-center text-slate-400 shadow-inner">
                    <BookOpen size={20} />
                  </div>
                  <div className="flex-1 min-w-0 pr-4">
                    <h4 className="font-extrabold text-sm text-slate-800 dark:text-slate-100 truncate">
                      {isHindi ? shloka.title_hindi : (shloka.title_english || shloka.title_hindi)}
                    </h4>
                    <p className="text-[9px] text-slate-400 font-bold uppercase tracking-widest">{shloka.category?.replace('_', ' ')}</p>
                  </div>
                  <div className="text-slate-300">
                    <Quote size={14} />
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* Recents */}
          {recentTracks.length > 0 && (
            <section className="space-y-4 pb-4">
              <h3 className="text-lg font-extrabold flex items-center gap-2">
                <span className="w-1.5 h-6 bg-amber-500 rounded-full"></span>
                {isHindi ? 'हाल ही में' : 'Recently Read'}
              </h3>
              <div className="flex gap-4 overflow-x-auto pb-4 snap-x hide-scrollbar -mx-4 px-4">
                {recentTracks.map(track => (
                  <div 
                    key={track.id} 
                    onClick={() => openTrack(track)} 
                    className="snap-start flex-shrink-0 w-36 sm:w-44 bg-white dark:bg-zinc-900 rounded-[1.5rem] sm:rounded-[2.5rem] p-4 sm:p-5 border border-slate-100 dark:border-zinc-800 shadow-sm active:scale-95 transition-transform cursor-pointer"
                  >
                    <div className="w-10 h-10 rounded-xl bg-orange-50 dark:bg-zinc-800 flex items-center justify-center text-orange-500 mb-3 shadow-inner">
                      <TempleIcon size={20} />
                    </div>
                    <h4 className="font-extrabold text-[11px] sm:text-xs text-slate-800 dark:text-slate-100 line-clamp-2 h-8 leading-tight">{isHindi ? track.title_hindi : (track.title_english || track.title_hindi)}</h4>
                  </div>
                ))}
              </div>
            </section>
          )}
        </>
      )}
    </div>
  );
}
