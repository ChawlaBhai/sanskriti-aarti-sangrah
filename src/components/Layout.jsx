import React from 'react';
import { Outlet, Link, useLocation } from 'react-router-dom';
import { useTheme } from '../context/ThemeContext';
import { Home, Library, Settings, Moon, Sun, Search } from 'lucide-react';
import AudioPlayer from './AudioPlayer';

export default function Layout() {
  const { theme, toggleTheme, language } = useTheme();
  const location = useLocation();

  const isHindi = language === 'hindi';

  const navItems = [
    { name: isHindi ? 'खोज' : 'Discover', path: '/', icon: Home },
    { name: isHindi ? 'श्लोक' : 'Shlokas', path: '/shlokas', icon: Library },
    { name: isHindi ? 'तलाश' : 'Search', path: '/search', icon: Search },
    { name: isHindi ? 'सेटिंग्स' : 'Settings', path: '/settings', icon: Settings },
  ];

  return (
    <div className="flex flex-col h-screen overflow-hidden bg-slate-50 dark:bg-zinc-950 text-slate-900 dark:text-slate-50 relative">
      <header className="flex justify-between items-center p-4 bg-white/80 dark:bg-zinc-900/80 backdrop-blur-md absolute top-0 w-full z-[100]">
        <h1 className="text-xl font-bold bg-gradient-to-r from-saffron-500 to-orange-400 bg-clip-text text-transparent tracking-wide">
          {isHindi ? 'संस्कृति' : 'Sanskriti'}
        </h1>
        <div className="flex items-center gap-3">
          <button 
            onClick={toggleTheme} 
            className="p-2 rounded-full hover:bg-slate-100 dark:hover:bg-zinc-800 transition-colors"
            aria-label="Toggle Theme"
          >
            {theme === 'dark' ? <Sun size={20} className="text-orange-400" /> : <Moon size={20} className="text-indigo-600" />}
          </button>
        </div>
      </header>

      <main className="flex-1 overflow-y-auto pb-24 pt-16 hide-scrollbar">
        <Outlet />
      </main>

      <AudioPlayer />

      {/* Bottom Navigation for Mobile / Fixed sidebar for Desktop */}
      <nav className="fixed bottom-0 w-full bg-white dark:bg-zinc-900 border-t border-slate-200 dark:border-zinc-800 flex justify-around p-3 pb-safe z-[100] shadow-2xl">
        {navItems.map((item) => {
          const isActive = location.pathname === item.path || (item.path !== '/' && location.pathname.startsWith(item.path));
          const Icon = item.icon;
          return (
            <Link 
              key={item.path} 
              to={item.path}
              className={`flex flex-col items-center gap-1 p-2 transition-all duration-300 ${
                isActive 
                  ? 'text-saffron-500 scale-110' 
                  : 'text-slate-400 dark:text-zinc-500 hover:text-slate-900 dark:hover:text-slate-100'
              }`}
            >
              <Icon size={24} strokeWidth={isActive ? 2.5 : 1.5} />
              <span className="text-[10px] font-bold uppercase tracking-widest">{item.name}</span>
            </Link>
          );
        })}
      </nav>
    </div>
  );
}
