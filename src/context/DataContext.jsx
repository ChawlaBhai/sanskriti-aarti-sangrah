import React, { createContext, useContext, useState, useEffect } from 'react';
import { fetchData } from '../utils/dataService';

const DataContext = createContext();

export const useData = () => {
  const context = useContext(DataContext);
  if (!context) throw new Error('useData must be used within DataProvider');
  return context;
};

export const DataProvider = ({ children }) => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData()
      .then(d => {
        setData(d);
        setLoading(false);
      })
      .catch(err => {
        console.error('Failed to load data', err);
        setError(err);
        setLoading(false);
      });
  }, []);

  const allContent = React.useMemo(() => {
    if (!data) return [];
    return [...(data.aartis || []), ...(data.bhajans || []), ...(data.shlokas || [])];
  }, [data]);

  return (
    <DataContext.Provider value={{ data, loading, error, allContent }}>
      {children}
    </DataContext.Provider>
  );
};
