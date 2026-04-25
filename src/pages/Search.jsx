import React, { useState, useMemo } from 'react';
import { useTheme } from '../context/ThemeContext';
import { usePlayer } from '../context/PlayerContext';
import { useData } from '../context/DataContext';
import { useNavigate } from 'react-router-dom';
import { Search as SearchIcon, PlayCircle, BookOpen, Music } from 'lucide-react';

export default function Search() {
  const { language } = useTheme();
  const { setCurrentTrack, setShowFullPlayer } = usePlayer();
  const { data, loading } = useData();
  const navigate = useNavigate();
  const [query, setQuery] = useState('');

  const isHindi = language === 'hindi';

  if (loading || !data) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <div className="w-12 h-12 border-4 border-saffron-500/20 border-t-saffron-500 rounded-full animate-spin"></div>
        <p className="text-sm font-bold text-slate-400 animate-pulse uppercase tracking-widest">{isHindi ? 'ज्ञान लोड हो रहा है...' : 'Sacred Knowledge Loading...'}</p>
      </div>
    );
  }

  // Combine all searchable items
  const allItems = useMemo(() => {
    if (loading || !data) return [];
    const items = [];
    
    // Add Aartis
    if (data.aartis) {
      data.aartis.forEach(aarti => items.push({ ...aarti, type: 'aarti' }));
    }
    
    // Add Bhajans
    if (data.bhajans) {
      data.bhajans.forEach(bhajan => items.push({ ...bhajan, type: 'bhajan' }));
    }
    
    // Add Shlokas
    if (data.shlokas) {
      data.shlokas.forEach(shloka => items.push({ ...shloka, type: 'shloka' }));
    }
    
    return items;
  }, [data, loading]);

  const filteredItems = useMemo(() => {
    if (!query.trim()) return [];
    
    const lowerQuery = query.toLowerCase();
    return allItems.filter(item => {
      const titleEng = (item.title_english || '').toLowerCase();
      const titleHin = (item.title_hindi || '').toLowerCase();
      // Only search by title for performance/simplicity
      return titleEng.includes(lowerQuery) || titleHin.includes(lowerQuery);
    }).slice(0, 20); // Limit results
  }, [query, allItems]);

  const handlePlay = (track) => {
    setCurrentTrack(track);
    setShowFullPlayer(true);
  };

  const getIcon = (type) => {
    switch(type) {
      case 'shloka': return <BookOpen size={20} className="text-saffron-500" />;
      case 'bhajan': return <Music size={20} className="text-amber-500" />;
      default: return <PlayCircle size={20} className="text-orange-500" />;
    }
  };

  const getTypeName = (type) => {
    if (isHindi) {
      return type === 'shloka' ? 'श्लोक' : (type === 'bhajan' ? 'भजन' : 'आरती');
    }
    return type === 'shloka' ? 'Shloka' : (type === 'bhajan' ? 'Bhajan' : 'Aarti');
  };

  return (
    <div className="px-4 pb-8 max-w-lg mx-auto animate-in fade-in slide-in-from-bottom-4 duration-500">
      <div className="sticky top-0 pt-2 pb-4 bg-slate-50 dark:bg-zinc-950 z-10">
        <div className="relative">
          <input 
            type="text"
            autoFocus
            placeholder={isHindi ? "आरती, भजन या श्लोक खोजें..." : "Search aarti, bhajan or shlokas..."}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="w-full pl-12 pr-4 py-4 rounded-2xl bg-white dark:bg-zinc-900 border border-slate-200 dark:border-zinc-800 shadow-sm focus:outline-none focus:ring-2 focus:ring-saffron-500 dark:text-white placeholder-slate-400 dark:placeholder-zinc-500 transition-all font-medium"
          />
          <SearchIcon size={20} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" />
        </div>
      </div>

      <div className="mt-4 space-y-3">
        {query.trim() && filteredItems.length === 0 ? (
          <div className="text-center py-10 text-slate-500 dark:text-zinc-400">
            <SearchIcon size={48} className="mx-auto mb-4 opacity-20" />
            <p>{isHindi ? "कुछ नहीं मिला" : "No results found"}</p>
          </div>
        ) : (
          filteredItems.map(item => (
            <div 
              key={item.id}
              onClick={() => handlePlay(item)}
              className="group flex gap-4 p-4 rounded-2xl bg-white dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800 shadow-sm hover:shadow-md cursor-pointer active:scale-95 transition-all"
            >
              <div className="w-12 h-12 shrink-0 bg-orange-50 dark:bg-zinc-800 rounded-xl flex items-center justify-center relative overflow-hidden">
                {getIcon(item.type)}
              </div>
              
              <div className="flex-1 min-w-0 flex flex-col justify-center">
                <h3 className="font-bold text-slate-900 dark:text-slate-100 truncate group-hover:text-saffron-600 dark:group-hover:text-saffron-400 transition-colors">
                  {isHindi ? item.title_hindi : item.title_english}
                </h3>
                <p className="text-xs text-slate-500 dark:text-zinc-400 truncate mt-0.5">
                  {getTypeName(item.type)} • {isHindi ? item.title_english : item.title_hindi}
                </p>
              </div>
            </div>
          ))
        )}

        {!query.trim() && (
          <div className="text-center py-12 px-6">
            <div className="inline-flex items-center justify-center p-4 rounded-full bg-saffron-50 dark:bg-zinc-900 mb-4">
              <BookOpen size={32} className="text-saffron-500 opacity-60" />
            </div>
            <h3 className="text-lg font-bold text-slate-700 dark:text-zinc-300 mb-2">
              {isHindi ? 'पवित्र संग्रह में खोजें' : 'Search the Sacred Collection'}
            </h3>
            <p className="text-sm text-slate-500 dark:text-zinc-500 leading-relaxed">
              {isHindi 
                ? 'हमारे 150+ आरती, 200+ भजन और सभी श्लोकों में से तुरंत खोजने के लिए ऊपर टाइप करें।' 
                : 'Type above to instantly search through our 150+ Aartis, 200+ Bhajans, and all Shlokas.'}
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
