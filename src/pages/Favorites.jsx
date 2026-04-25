import React from 'react';
import { usePlayer } from '../context/PlayerContext';
import { useFavorites } from '../context/FavoritesContext';
import { useTheme } from '../context/ThemeContext';
import { useData } from '../context/DataContext';
import { ArrowLeft, BookOpen, Quote, HeartCrack } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

export default function Favorites() {
  const { data, loading } = useData();
  const { favorites } = useFavorites();
  const { openTrack } = usePlayer();
  const { language } = useTheme();
  const navigate = useNavigate();
  
  const isHindi = language === 'hindi';

  if (loading || !data) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <div className="w-12 h-12 border-4 border-rose-500/20 border-t-rose-500 rounded-full animate-spin"></div>
        <p className="text-sm font-bold text-slate-400 animate-pulse uppercase tracking-widest">{isHindi ? 'पसंदीदा लोड हो रहे हैं...' : 'Loading Favorites...'}</p>
      </div>
    );
  }

  // Extract all tracks to search against
  const allTracks = [...data.aartis, ...data.bhajans, ...data.shlokas];
  
  const favoriteTracks = allTracks.filter(track => favorites.includes(track.id));

  return (
    <div className="p-5 sm:p-8 space-y-8 animate-in fade-in duration-500 max-w-2xl mx-auto pb-24">
      <section className="flex items-center gap-4">
        <button 
          onClick={() => navigate(-1)}
          className="p-2 bg-white dark:bg-zinc-900 rounded-xl shadow-sm border border-slate-100 dark:border-zinc-800 text-slate-600 dark:text-zinc-400 active:scale-95 transition-all"
        >
          <ArrowLeft size={20} />
        </button>
        <div className="space-y-1">
          <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{isHindi ? 'पसंदीदा' : 'Favorites'}</h2>
          <p className="text-slate-500 dark:text-zinc-400 font-bold uppercase tracking-widest text-[10px] sm:text-xs">
            {isHindi ? 'आपका सहेजा गया संग्रह' : 'YOUR SAVED COLLECTION'}
          </p>
        </div>
      </section>

      <div className="grid grid-cols-1 gap-4 sm:gap-6">
        {favoriteTracks.length > 0 ? favoriteTracks.map((track) => {
          const isShloka = track.id.startsWith('shloka');
          return (
            <div 
              key={track.id} 
              onClick={() => openTrack(track)}
              className="group cursor-pointer flex items-center gap-4 bg-white dark:bg-zinc-900 rounded-[1.5rem] p-4 sm:p-5 shadow-sm border border-slate-100 dark:border-zinc-800 active:scale-[0.98] transition-all hover:shadow-xl hover:shadow-saffron-500/5 relative overflow-hidden"
            >
              <div className="absolute top-0 right-0 w-24 h-24 bg-gradient-to-bl from-saffron-100/50 dark:from-zinc-800/50 to-transparent rounded-bl-[4rem] -z-10 group-hover:scale-110 transition-transform"></div>
              
              <div className={`w-12 h-12 rounded-xl flex items-center justify-center shadow-inner shrink-0 ${
                isShloka ? 'bg-orange-50 dark:bg-zinc-800 text-orange-500' : 
                track.id.startsWith('bhajan') ? 'bg-amber-50 dark:bg-zinc-800 text-amber-500' :
                'bg-rose-50 dark:bg-zinc-800 text-rose-500'
              }`}>
                <BookOpen size={20} />
              </div>
              
              <div className="flex-1 min-w-0 pr-2">
                <h4 className="font-extrabold text-sm sm:text-base text-slate-800 dark:text-slate-100 truncate leading-tight">
                  {isHindi ? (track.title_hindi || track.title_english) : (track.title_english || track.title_hindi)}
                </h4>
                <div className="flex items-center gap-2 mt-1">
                  <p className="text-[10px] text-slate-400 font-bold uppercase tracking-widest truncate max-w-[120px]">
                    {track.category?.replace('_', ' ')}
                  </p>
                  {track.deity_name && (
                    <>
                      <span className="w-1 h-1 rounded-full bg-slate-200 dark:bg-zinc-700"></span>
                      <p className="text-[10px] text-saffron-600 font-bold uppercase tracking-widest truncate">
                        {track.deity_name}
                      </p>
                    </>
                  )}
                </div>
              </div>
              <div className="text-slate-200 group-hover:text-amber-400 transition-colors">
                {isShloka ? <Quote size={18} /> : <BookOpen size={18} />}
              </div>
            </div>
          );
        }) : (
          <div className="py-20 text-center space-y-4">
            <div className="w-16 h-16 mx-auto bg-slate-50 dark:bg-zinc-900 rounded-full flex items-center justify-center text-slate-300 dark:text-zinc-700">
              <HeartCrack size={32} />
            </div>
            <div className="space-y-1">
              <h3 className="text-slate-700 dark:text-zinc-300 font-bold">{isHindi ? 'कोई पसंदीदा नहीं' : 'No Favorites Yet'}</h3>
              <p className="text-slate-400 text-xs font-medium">
                {isHindi ? 'आरती या भजन सुनते समय हार्ट आइकॉन पर क्लिक करें' : 'Click the heart icon while playing an aarti or bhajan'}
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
