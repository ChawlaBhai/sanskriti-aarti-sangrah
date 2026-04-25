import React, { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ThemeProvider } from './context/ThemeContext';
import Layout from './components/Layout';
import Home from './pages/Home';
import Categories from './pages/Categories';
import DeityDetails from './pages/DeityDetails';
import Settings from './pages/Settings';
import Shlokas from './pages/Shlokas';
import Intro from './components/Intro';
import Login from './pages/Login';
import Favorites from './pages/Favorites';
import Search from './pages/Search';
import { PlayerProvider, usePlayer } from './context/PlayerContext';
import { FavoritesProvider } from './context/FavoritesContext';
import { DataProvider, useData } from './context/DataContext';
import { initializeShortcutListener } from './utils/shortcuts';

const ShortcutHandler = () => {
  const { openTrack, setTargetTrackId } = usePlayer();
  useEffect(() => {
    initializeShortcutListener(openTrack);
    // 1. Listen for immediate window events (app in background)
    const handleWidgetOpen = (event) => {
      console.log('Widget event received:', event.detail);
      const trackId = event.detail.id;
      if (trackId) {
        setTargetTrackId(trackId);
      }
    };
    
    window.addEventListener('open-track-from-widget', handleWidgetOpen);

    // 2. Poll for cold-start launch data via the JavascriptInterface bridge
    const checkColdStart = () => {
      console.log('ShortcutHandler: Checking for cold start data...');
      if (window.SanskritiBridge && window.SanskritiBridge.getLaunchData) {
        try {
          const launchId = window.SanskritiBridge.getLaunchData();
          if (launchId) {
            console.log('ShortcutHandler: COLD START ID FOUND:', launchId);
            setTargetTrackId(launchId);
          } else {
            console.log('ShortcutHandler: No cold start data (null)');
          }
        } catch (e) {
          console.error('ShortcutHandler: Bridge call failed:', e);
        }
      } else {
        console.warn('ShortcutHandler: SanskritiBridge not yet available');
      }
    };

    // Immediate check and small delay to ensure all data is loaded
    checkColdStart();
    const timer = setTimeout(checkColdStart, 1000);

    return () => {
      window.removeEventListener('open-track-from-widget', handleWidgetOpen);
      clearTimeout(timer);
    };
  }, [setTargetTrackId]);
  return null;
};

function App() {
  const [showIntro, setShowIntro] = useState(false);
  const [isAuthenticated, setIsAuthenticated] = useState(true);

  useEffect(() => {
    const auth = localStorage.getItem('sanskriti_auth');
    if (!auth) {
      setIsAuthenticated(false);
    }
    const hasSeenIntro = localStorage.getItem('hasSeenIntro_v1');
    if (!hasSeenIntro) {
      setShowIntro(true);
    }
  }, []);

  return (
    <ThemeProvider>
      <DataProvider>
        <FavoritesProvider>
          <PlayerProvider>
            <ShortcutHandler />
            {!isAuthenticated ? (
              <Login onLogin={() => setIsAuthenticated(true)} />
            ) : (
              <>
                {showIntro && <Intro onComplete={() => {
                  localStorage.setItem('hasSeenIntro_v1', 'true');
                  setShowIntro(false);
                }} />}
                <BrowserRouter>
                  <Routes>
                    <Route element={<Layout />}>
                      <Route path="/" element={<Home />} />
                      <Route path="/categories" element={<Categories />} />
                      <Route path="/deity/:id" element={<DeityDetails />} />
                      <Route path="/library" element={<Shlokas />} />
                      <Route path="/shlokas" element={<Shlokas />} />
                      <Route path="/settings" element={<Settings />} />
                      <Route path="/favorites" element={<Favorites />} />
                      <Route path="/search" element={<Search />} />
                    </Route>
                  </Routes>
                </BrowserRouter>
              </>
            )}
          </PlayerProvider>
        </FavoritesProvider>
      </DataProvider>
    </ThemeProvider>
  );
}

export default App;
