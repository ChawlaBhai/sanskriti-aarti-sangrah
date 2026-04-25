import React, { useState } from 'react';
import { useData } from '../context/DataContext';
import { useTheme } from '../context/ThemeContext';
import { Search, X, Smartphone, CheckCircle, Info, ChevronRight, LayoutGrid, Quote, Heart } from 'lucide-react';
import { addContentShortcut, updateNativeWidget } from '../utils/shortcuts';
import { useFavorites } from '../context/FavoritesContext';

export default function ShortcutHub({ onClose }) {
  const { allContent, loading } = useData();
  const { favorites } = useFavorites();
  const { language } = useTheme();
  const [searchQuery, setSearchQuery] = useState('');
  const [showOnlyFavorites, setShowOnlyFavorites] = useState(false);
  const [isPinning, setIsPinning] = useState(null);
  
  const isHindi = language === 'hindi';

  const filteredContent = allContent.filter(item => {
    const matchesSearch = (item.title_english || item.title_hindi || '').toLowerCase().includes(searchQuery.toLowerCase()) || 
                          (item.deity_name || '').toLowerCase().includes(searchQuery.toLowerCase());
    const matchesFavorite = showOnlyFavorites ? favorites.includes(item.id) : true;
    return matchesSearch && matchesFavorite;
  }).slice(0, 15);

  const handlePin = async (item) => {
    try {
      setIsPinning(item.id);
      
      // 1. Update the actual Home Screen Widget (the 2x2 block)
      await updateNativeWidget(item, isHindi);
      
      // 2. Request OS-level icon shortcut
      const success = await addContentShortcut(item);
      
      if (success) {
        alert(isHindi ? 'विजेट जोड़ने का अनुरोध भेजा गया है! अपने होम स्क्रीन पर देखें।' : 'Widget addition request sent! Check your home screen.');
      }
    } catch (e) {
      console.error(e);
    } finally {
      setIsPinning(null);
    }
  };

  return (
    <div className="fixed inset-0 z-[500] bg-black/60 backdrop-blur-md flex items-end sm:items-center justify-center p-0 sm:p-5 animate-in fade-in duration-300">
      <div className="bg-white dark:bg-zinc-900 w-full max-w-lg rounded-t-[2.5rem] sm:rounded-[2.5rem] p-6 shadow-2xl flex flex-col max-h-[90vh] sm:max-h-[80vh] overflow-hidden">
        
        <header className="flex justify-between items-center mb-6 px-2">
          <div className="flex items-center gap-3">
             <div className="w-10 h-10 bg-saffron-500 rounded-2xl flex items-center justify-center text-white shadow-lg">
                <LayoutGrid size={22} />
             </div>
             <div>
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-white leading-tight">
                  {isHindi ? 'शॉर्टकट हब' : 'Shortcut Hub'}
                </h3>
                <p className="text-[10px] font-bold text-saffron-600 uppercase tracking-widest leading-none mt-1">
                  {isHindi ? 'यूनिवर्सल विजेट' : 'Universal Widget'}
                </p>
             </div>
          </div>
          <button onClick={onClose} className="p-2.5 bg-slate-100 dark:bg-zinc-800 rounded-2xl text-slate-500 active:scale-90 transition-all">
            <X size={20} />
          </button>
        </header>

        {/* Search & Filter */}
        <div className="space-y-4 mb-6">
          <div className="relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
            <input 
              type="text" 
              placeholder={isHindi ? "खोजें (आरती, भजन, श्लोक)..." : "Search (Aarti, Bhajan, Shloka)..."}
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full bg-slate-50 dark:bg-zinc-950/50 border border-slate-100 dark:border-zinc-800 rounded-2xl py-4 pl-12 pr-4 text-sm font-medium outline-none focus:border-saffron-500 dark:focus:border-saffron-500 transition-colors shadow-inner text-slate-800 dark:text-white"
            />
          </div>
          
          <button 
            onClick={() => setShowOnlyFavorites(!showOnlyFavorites)}
            className={`flex items-center gap-2 px-4 py-2 rounded-xl text-[10px] font-bold uppercase tracking-widest transition-all border ${
              showOnlyFavorites 
                ? 'bg-rose-500 text-white border-rose-500' 
                : 'bg-white dark:bg-zinc-900 text-slate-500 border-slate-100 dark:border-zinc-800'
            }`}
          >
            <Heart size={14} className={showOnlyFavorites ? 'fill-white' : ''} />
            {isHindi ? 'केवल पसंदीदा' : 'Only Favorites'}
          </button>
        </div>

        {/* Results List */}
        <div className="flex-1 overflow-y-auto space-y-3 px-1 mb-6 hide-scrollbar">
          {loading ? (
             <div className="py-20 text-center text-slate-400 italic text-sm">Loading divine knowledge...</div>
          ) : filteredContent.length > 0 ? (
            filteredContent.map((item) => (
              <div 
                key={item.id}
                className="flex items-center justify-between p-3.5 bg-white dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800 rounded-2xl active:bg-slate-50 dark:active:bg-zinc-800 transition-all group"
              >
                <div className="flex items-center gap-3 overflow-hidden">
                  <div className="w-11 h-11 bg-gradient-to-br from-orange-50 to-white dark:from-zinc-800 dark:to-zinc-900 rounded-xl flex items-center justify-center text-saffron-600 border border-orange-100 dark:border-zinc-700 shadow-sm shrink-0">
                    <Quote size={18} />
                  </div>
                  <div className="overflow-hidden">
                    <h4 className="font-bold text-sm text-slate-800 dark:text-slate-100 truncate">
                      {isHindi ? item.title_hindi : item.title_english}
                    </h4>
                    <p className="text-[10px] text-slate-400 font-medium uppercase tracking-wider">{item.deity_name}</p>
                  </div>
                </div>
                <button 
                  onClick={() => handlePin(item)}
                  disabled={isPinning === item.id}
                  className="flex items-center gap-2 px-4 py-2 bg-rose-500 hover:bg-rose-600 text-white font-bold text-xs rounded-xl shadow-md active:scale-95 transition-all shrink-0"
                >
                  {isPinning === item.id ? '...' : (isHindi ? 'होम पर जोड़ें' : 'Add to Home')}
                  <ChevronRight size={14} />
                </button>
              </div>
            ))
          ) : (
            <div className="py-20 text-center">
              <p className="text-slate-400 text-sm font-medium">{isHindi ? 'कोई परिणाम नहीं मिला' : 'No results found'}</p>
            </div>
          )}
        </div>

        {/* Footer Guide */}
        <footer className="bg-slate-50 dark:bg-zinc-950/50 rounded-3xl p-5 border border-slate-100 dark:border-zinc-800">
          <div className="flex items-center gap-2 text-saffron-600 font-bold text-[10px] uppercase tracking-widest mb-3">
            <Info size={14} />
            <span>{isHindi ? 'गाइड: होम स्क्रीन पर कैसे जोड़ें' : 'Guide: How to add to home screen'}</span>
          </div>
          <p className="text-[10px] sm:text-xs text-slate-500 dark:text-zinc-400 leading-relaxed font-medium">
            {isHindi 
              ? '१. अपनी पसंद का पाठ चुनें और "पिन करें" पर क्लिक करें।\n२. यदि फोन अनुमति मांगे, तो "Add Automatically" चुनें।\n३. अब आप होम स्क्रीन से इसे सीधे एक्सेस कर सकेंगे।'
              : '1. Select your favorite text and click "Pin".\n2. If your phone asks, select "Add Automatically".\n3. You can now access it directly from your home screen!'}
          </p>
        </footer>
      </div>
    </div>
  );
}
