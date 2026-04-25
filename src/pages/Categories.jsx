import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Link } from 'react-router-dom';
import { useTheme } from '../context/ThemeContext';
import { useData } from '../context/DataContext';
import { Hexagon, ChevronRight, Search } from 'lucide-react';
import { getDeityIcon } from '../components/Icons';

export default function Categories() {
  const [searchQuery, setSearchQuery] = useState('');
  const { data, loading } = useData();
  const navigate = useNavigate();
  const { language } = useTheme();
  
  const isHindi = language === 'hindi';
  
  if (loading || !data) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <div className="w-12 h-12 border-4 border-saffron-500/20 border-t-saffron-500 rounded-full animate-spin"></div>
        <p className="text-sm font-bold text-slate-400 animate-pulse uppercase tracking-widest">{isHindi ? 'संग्रह लोड हो रहा है...' : 'Loading Collection...'}</p>
      </div>
    );
  }
  const { deities } = data;

  const filteredDeities = deities.filter(deity => 
    deity.name_hindi.toLowerCase().includes(searchQuery.toLowerCase()) || 
    deity.name_english.toLowerCase().includes(searchQuery.toLowerCase())
  );

  return (
    <div className="p-5 sm:p-8 space-y-8 animate-in fade-in duration-500 max-w-2xl mx-auto pb-24">
      <section className="space-y-1">
        <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{isHindi ? 'पवित्र श्रेणियाँ' : 'Divine Categories'}</h2>
        <p className="text-slate-500 dark:text-zinc-400 font-bold uppercase tracking-widest text-[10px] sm:text-xs">
          {isHindi ? 'देवताओं के आधार पर खोजें' : 'EXPLORE BY DEITY'}
        </p>
      </section>

      {/* Modern Search Bar */}
      <div className="relative group">
        <div className="absolute inset-y-0 left-5 flex items-center text-slate-400 dark:text-zinc-500 group-focus-within:text-saffron-500 transition-colors">
          <Search size={20} />
        </div>
        <input 
          type="text"
          placeholder={isHindi ? "देवता खोजें..." : "Search Deities..."}
          className="w-full pl-14 pr-6 py-4.5 bg-white dark:bg-zinc-900 border border-slate-100 dark:border-zinc-800 rounded-[1.5rem] sm:rounded-3xl shadow-sm outline-none focus:ring-4 focus:ring-saffron-500/10 focus:border-saffron-500/50 transition-all font-semibold text-slate-800 dark:text-white dark:placeholder:text-zinc-600 text-sm sm:text-base"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />
      </div>

      <div className="grid grid-cols-1 gap-4 sm:gap-6">
        {filteredDeities.length > 0 ? filteredDeities.map((deity) => {
          const aartiCount = data.aartis.filter(a => a.deity_id === deity.id).length;
          const bhajanCount = data.bhajans.filter(b => b.deity_id === deity.id).length;
          const totalCount = aartiCount + bhajanCount;

          return (
            <div 
              key={deity.id} 
              onClick={() => navigate(`/deity/${deity.id}`)}
              className="group cursor-pointer flex items-center justify-between bg-white dark:bg-zinc-900 rounded-[1.5rem] sm:rounded-[2.5rem] p-5 sm:p-6 shadow-sm border border-slate-100 dark:border-zinc-800 active:scale-[0.98] transition-all hover:shadow-xl hover:shadow-orange-500/5"
            >
              <div className="flex items-center gap-5 sm:gap-6">
                <div className="relative w-14 h-14 sm:w-16 sm:h-16 flex items-center justify-center text-saffron-500 rounded-2xl group-active:scale-90 transition-transform shadow-inner bg-slate-50 dark:bg-zinc-800">
                  <Hexagon size={48} className="absolute inset-0 w-full h-full opacity-5 sm:opacity-10 scale-125 transition-transform group-hover:rotate-45" />
                  <span className="relative z-10 transition-transform group-hover:scale-110 drop-shadow-sm flex items-center justify-center">
                    {getDeityIcon(deity.id, { size: 32 })}
                  </span>
                </div>
                <div>
                  <h4 className="font-extrabold text-base sm:text-lg text-slate-800 dark:text-slate-100">
                    {isHindi ? deity.name_hindi : deity.name_english}
                  </h4>
                  <div className="flex items-center gap-1.5 mt-0.5">
                    <span className="w-1.5 h-1.5 rounded-full bg-saffron-500"></span>
                    <p className="text-[10px] sm:text-xs text-slate-400 font-bold uppercase tracking-widest">
                       {isHindi ? `${totalCount} संग्रह` : `${totalCount} Devotions`}
                    </p>
                  </div>
                </div>
              </div>
              <div className="w-10 h-10 rounded-full bg-slate-50 dark:bg-zinc-800 flex items-center justify-center text-slate-300 transform group-active:translate-x-1 transition-transform group-hover:text-saffron-500 shadow-inner">
                <ChevronRight size={20} />
              </div>
            </div>
          );
        }) : (
          <div className="py-12 text-center text-slate-400 bg-white dark:bg-zinc-900 rounded-[2rem] border border-slate-100 dark:border-zinc-800 border-dashed">
            <p className="text-sm font-bold">{isHindi ? 'कोई देवता नहीं मिला' : 'No deities found'}</p>
          </div>
        )}
      </div>
    </div>
  );
}
