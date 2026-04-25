import React, { createContext, useContext, useState, useEffect } from 'react';

const PlayerContext = createContext();

export const usePlayer = () => {
  const context = useContext(PlayerContext);
  if (!context) throw new Error('usePlayer must be used within PlayerProvider');
  return context;
};

export const PlayerProvider = ({ children }) => {
  const [currentTrack, setCurrentTrack] = useState(null);
  const [showFullPlayer, setShowFullPlayer] = useState(false);
  const [recentTracks, setRecentTracks] = useState([]);

  useEffect(() => {
    if (typeof window !== 'undefined') {
      const saved = localStorage.getItem('recentTracksIds');
      if (saved) {
        const ids = JSON.parse(saved);
        // We need to fetch data to hydrate these IDs
        import('../utils/dataService').then(({ fetchData }) => {
          fetchData().then(data => {
            const allContent = [...data.aartis, ...data.bhajans, ...data.shlokas];
            const hydrated = ids.map(id => allContent.find(i => i.id === id)).filter(Boolean);
            setRecentTracks(hydrated);
          });
        });
      }
    }
  }, []);

  const openTrack = (track) => {
    if (!track) return;
    setCurrentTrack(track);
    setShowFullPlayer(true);
    
    setRecentTracks(prev => {
      const filtered = prev.filter(t => t.id !== track.id);
      const newRecent = [track, ...filtered].slice(0, 10);
      localStorage.setItem('recentTracksIds', JSON.stringify(newRecent.map(t => t.id)));
      return newRecent;
    });
  };

  const [targetTrackId, setTargetTrackId] = useState(null);

  // Handle automatic navigation when a target track ID is set (from widget/shortcut)
  useEffect(() => {
    if (targetTrackId) {
      console.log('PlayerContext: targetTrackId changed to:', targetTrackId);
      // Fetch data and find the track
      import('../utils/dataService').then(({ fetchData }) => {
        console.log('PlayerContext: dataService loaded');
        fetchData().then(data => {
          const allContent = [
            ...(data.aartis || []), 
            ...(data.bhajans || []), 
            ...(data.shlokas || [])
          ];
          console.log('PlayerContext: Searching through', allContent.length, 'tracks');
          const track = allContent.find(t => t.id === targetTrackId);
          if (track) {
            console.log('PlayerContext: Found track, opening:', track.title_english);
            openTrack(track);
            setTargetTrackId(null); // Clear after opening
          } else {
            console.error('PlayerContext: Could not find track with ID:', targetTrackId);
          }
        });
      });
    }
  }, [targetTrackId]);

  return (
    <PlayerContext.Provider
      value={{
        currentTrack,
        showFullPlayer,
        recentTracks,
        openTrack,
        setCurrentTrack,
        setShowFullPlayer,
        setTargetTrackId
      }}
    >
      {children}
    </PlayerContext.Provider>
  );
};
