import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { ArrowRight, Phone } from 'lucide-react';
import { useTheme } from '../context/ThemeContext';
import { queuePhoneNumberSync } from '../utils/sync';

export default function Login({ onLogin }) {
  const [phone, setPhone] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const { language } = useTheme();
  
  const isHindi = language === 'hindi';

  const handleSubmit = (e) => {
    e.preventDefault();
    if (phone.length < 10) return;
    
    setIsLoading(true);

    // Mock sending to Google Sheets / Backend
    // In a real scenario, this would be a fetch POST to Apps Script URL
    setTimeout(() => {
      localStorage.setItem('sanskriti_user_phone', phone);
      // Queue background sync to Google Sheets
      queuePhoneNumberSync(phone);
      localStorage.setItem('sanskriti_auth', 'true');
      setIsLoading(false);
      onLogin();
    }, 1500);
  };

  return (
    <div className="fixed inset-0 z-[999] bg-white dark:bg-zinc-950 flex flex-col justify-center items-center p-6 overflow-hidden">
       <div className="absolute inset-0 overflow-hidden pointer-events-none">
         <div className="absolute -top-[10%] -right-[10%] w-[50%] h-[50%] bg-saffron-500/20 blur-[100px] rounded-full" />
         <div className="absolute -bottom-[10%] -left-[10%] w-[50%] h-[50%] bg-orange-500/10 blur-[100px] rounded-full" />
       </div>

       <motion.div 
         initial={{ opacity: 0, y: 20 }}
         animate={{ opacity: 1, y: 0 }}
         className="w-full max-w-sm bg-white dark:bg-zinc-900 rounded-[2.5rem] p-8 shadow-2xl shadow-orange-500/10 border border-slate-100 dark:border-zinc-800 relative z-10"
       >
         <div className="text-center space-y-2 mb-10">
           <div className="w-16 h-16 bg-saffron-50 dark:bg-zinc-800 rounded-2xl flex items-center justify-center text-saffron-500 mx-auto mb-6 shadow-inner">
             <span className="text-3xl">🛕</span>
           </div>
           <h2 className="text-3xl font-extrabold text-slate-800 dark:text-slate-100">
             {isHindi ? 'संस्कृति' : 'Sanskriti'}
           </h2>
           <p className="text-slate-500 dark:text-zinc-400 text-sm font-medium">
             {isHindi ? 'अपनी आध्यात्मिक यात्रा शुरू करें' : 'Begin your spiritual journey'}
           </p>
         </div>

         <form onSubmit={handleSubmit} className="space-y-6">
           <div className="space-y-2">
             <label className="text-[10px] font-bold uppercase tracking-widest text-slate-400 dark:text-zinc-500 ml-1">
               {isHindi ? 'फ़ोन नंबर' : 'Phone Number'}
             </label>
             <div className="relative group">
               <div className="absolute inset-y-0 left-4 flex items-center text-slate-400 group-focus-within:text-saffron-500 transition-colors">
                 <Phone size={20} />
               </div>
               <input
                 type="tel"
                 placeholder="Enter 10 digit number"
                 value={phone}
                 onChange={(e) => setPhone(e.target.value.replace(/\D/g, '').slice(0, 10))}
                 className="w-full pl-12 pr-4 py-4 bg-slate-50 dark:bg-zinc-950 border border-slate-200 dark:border-zinc-800 rounded-2xl outline-none focus:ring-4 focus:ring-saffron-500/10 focus:border-saffron-500/50 transition-all font-bold text-slate-800 dark:text-white"
                 required
               />
               <div className="absolute inset-y-0 right-4 flex items-center pointer-events-none">
                 <span className="text-xs font-bold text-slate-300">
                   {phone.length}/10
                 </span>
               </div>
             </div>
           </div>

           <button
             type="submit"
             disabled={phone.length < 10 || isLoading}
             className="w-full bg-gradient-to-r from-orange-400 to-saffron-600 text-white font-bold py-4 rounded-2xl flex items-center justify-center gap-2 shadow-xl shadow-orange-500/20 active:scale-95 transition-all disabled:opacity-50 disabled:cursor-not-allowed group"
           >
             {isLoading ? (
               <div className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin" />
             ) : (
               <>
                 {isHindi ? 'प्रवेश करें' : 'Enter Temple'}
                 <ArrowRight size={20} className="group-hover:translate-x-1 transition-transform" />
               </>
             )}
           </button>
         </form>

         <p className="mt-8 text-center text-[10px] text-slate-400 font-medium max-w-xs mx-auto">
           {isHindi ? 'लॉगिन करके, आप हमारी सेवा की शर्तों से सहमत होते हैं।' : 'By entering, you agree to secure your progress and personalization.'}
         </p>
       </motion.div>
    </div>
  );
}
