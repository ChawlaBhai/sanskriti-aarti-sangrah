import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { ChevronRight } from 'lucide-react';
import { TempleIcon } from './Icons';

const slides = [
  {
    title: "Sanskriti",
    subtitle: "संस्कृति: आरती संग्रह",
    description: "Your modern digital companion for Hindu devotional Aartis, Bhajans, and Shlokas.",
    image: "/assets/mandir_placeholder.png", 
    accent: "from-orange-400 to-saffron-600"
  },
  {
    title: "Musical Devotion",
    subtitle: "Sacred Texts",
    description: "Read lyrics with deep meanings and spiritual insights as you chant along privately.",
    image: "/assets/sacred_books.png", 
    accent: "from-indigo-500 to-purple-600"
  },
  {
    title: "Sacred Library",
    subtitle: "Organized by Deities",
    description: "Effortlessly find content by God, purpose, or festivals with a clean, curated directory.",
    image: "/assets/shiva_placeholder.png", 
    accent: "from-saffron-500 to-red-500"
  }
];

export default function Intro({ onComplete }) {
  const [current, setCurrent] = useState(0);

  const next = () => {
    if (current === slides.length - 1) {
      onComplete();
    } else {
      setCurrent(current + 1);
    }
  };

  return (
    <div className="fixed inset-0 z-[888] bg-white dark:bg-zinc-950 flex flex-col transition-transform duration-500 overflow-y-auto">
      <AnimatePresence mode="wait">
        <motion.div
          key={current}
          initial={{ opacity: 0, x: 20 }}
          animate={{ opacity: 1, x: 0 }}
          exit={{ opacity: 0, x: -20 }}
          className="flex-1 flex flex-col"
        >
          {/* Image Part */}
          <div className="flex-1 relative overflow-hidden">
             <img 
               src={slides[current].image} 
               alt={slides[current].title} 
               className="w-full h-full object-cover"
             />
             <div className="absolute inset-0 bg-gradient-to-t from-white via-white/40 to-transparent dark:from-zinc-950 dark:via-zinc-950/40" />
          </div>

          {/* Content Part - Mobile Adjusted */}
          <div className="p-6 sm:p-12 pb-10 space-y-3">
             <div className="space-y-1">
               <span className="text-saffron-600 font-bold tracking-[0.2em] text-[10px] sm:text-xs uppercase">{slides[current].subtitle}</span>
               <h2 className="text-2xl sm:text-5xl font-extrabold text-slate-900 dark:text-white leading-tight">
                 {slides[current].title}
               </h2>
             </div>
             <p className="text-xs sm:text-lg text-slate-500 dark:text-zinc-400 leading-relaxed max-w-xs sm:max-w-md">
               {slides[current].description}
             </p>
          </div>
        </motion.div>
      </AnimatePresence>

      <div className="p-6 sm:p-12 pt-0 flex items-center justify-between">
        <div className="flex gap-2">
          {slides.map((_, i) => (
            <div 
              key={i} 
              className={`h-1.5 rounded-full transition-all duration-300 ${i === current ? 'w-8 bg-saffron-500' : 'w-2 bg-slate-200 dark:bg-zinc-800'}`} 
            />
          ))}
        </div>
        
        <button 
          onClick={next}
          className={`px-6 py-3 sm:px-12 sm:py-5 rounded-2xl bg-gradient-to-tr ${slides[current].accent} text-white flex items-center gap-2 font-bold shadow-xl shadow-orange-500/20 active:scale-95 transition-all group text-sm sm:text-base`}
        >
          {current === slides.length - 1 ? 'Get Started' : 'Next'}
          <ChevronRight size={18} className="group-hover:translate-x-1 transition-transform" />
        </button>
      </div>
    </div>
  );
}
